package dz.ba.portail.service;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;

import dz.ba.portail.util.EmailParameterCache;

/**
 * Statistiques publiques de la page de connexion.
 *
 * ═══ RÈGLES DE CONCEPTION ═══════════════════════════════════════════════
 *  1. L'AFFICHAGE DE LA PAGE NE TOUCHE JAMAIS LA BASE.
 *     Tous les getters lisent un Snapshot IMMUABLE en mémoire (une seule référence volatile).
 *  2. L'ÉTAT DE SANTÉ DE LA BASE est un simple booléen volatile mis à jour par une sonde
 *     en tâche de fond (pool dédié à 1 connexion, timeout 3 s). Avant : isSystemHealthy()
 *     faisait un SELECT dans le thread HTTP, 9 fois par rendu → 9 × 30 s de blocage
 *     quand la base était injoignable.
 *  3. LE RAFRAÎCHISSEMENT est toujours exécuté hors thread HTTP, sur un thread dédié, en
 *     "single-flight" (jamais deux refresh en parallèle) avec back-off en cas d'échec.
 *     Déclencheurs : cron (toutes les 2 h entre 07h et 18h), visite de la page si le cache est
 *     plus vieux que le TTL (stale-while-revalidate : la page sert toujours l'ancien cache),
 *     changement de jour, retour de la base après une panne, appel manuel refreshStats().
 *  4. UNE SEULE PASSE SQL par table : toutes les périodes (global, mois, mois-1, jour, hier)
 *     sont calculées par agrégation conditionnelle dans UNE requête sur TABLE_UPLOADS.
 *     Total : 3 requêtes sur TABLE_UPLOADS (KPI, 14 jours, types) + 2 sur organisme.
 *
 * ═══ INDEX CONSEILLÉS (Oracle) ═══════════════════════════════════════════
 *   CREATE INDEX IDX_UPLOADS_DATE_ETAT ON TABLE_UPLOADS (DATE_UPLOAD, ETAT_UPLOAD);
 *   CREATE INDEX IDX_UPLOADS_FILETYPE  ON TABLE_UPLOADS (FILETYPE);
 *
 * ═══ VOCABULAIRE ═════════════════════════════════════════════════════════
 *   ETAT_UPLOAD : blue = téléversé (en cours) · green = TRAITÉ (le code dit "validated" mais
 *   côté métier on affiche "traité" : la Banque d'Algérie peut encore modifier l'état)
 *   · orange = attente de complément · red = rejeté.
 *
 * Compatible Java 8 / Spring Boot 2.x / HikariCP 2.7+.
 */
@Service
public class PublicStatsCacheService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PublicStatsCacheService.class);

    private static final String[][] STATES = { { "G", "green" }, { "R", "red" }, { "O", "orange" }, { "B", "blue" } };
    private static final int TOP_TYPES = 4;
    private static final LocalDate EPOCH = LocalDate.of(1970, 1, 1);

    // ── Configuration (valeurs par défaut sûres : rien à ajouter dans application.yml) ──
    @Value("${stats.refresh.ttl-minutes:10}")       private int ttlMinutes;
    @Value("${stats.refresh.window-start-hour:7}")  private int windowStartHour;
    @Value("${stats.refresh.window-end-hour:18}")   private int windowEndHour;
    @Value("${stats.health.probe-interval-sec:15}") private int probeIntervalSec;
    @Value("${stats.health.probe-timeout-ms:3000}") private int probeTimeoutMs;
    @Value("${stats.query-timeout-sec:20}")         private int queryTimeoutSec;
    @Value("${spring.datasource.hikari.schema:}")   private String dbSchema;

    @Autowired private DataSource dataSource;
    @Autowired private EmailParameterCache paramCache;
    /** Optionnel : sert à construire le mini-pool de sonde. Sans lui, la sonde utilise le pool principal. */
    @Autowired(required = false) private DataSourceProperties dsProps;

    // ── Infrastructure ──────────────────────────────────────────────────
    private NamedParameterJdbcTemplate npjt;          // JdbcTemplate PRIVÉ (queryTimeout) : n'affecte pas le bean partagé
    private HikariDataSource probeDs;                 // pool de sonde (1 connexion, timeout court) — peut être null
    private ScheduledExecutorService healthExec;
    private ExecutorService statsExec;

    // ── État partagé (lecture sans verrou) ──────────────────────────────
    private volatile Snapshot snapshot = Snapshot.EMPTY;
    private volatile boolean dbHealthy = true;        // optimiste tant que la 1ère sonde n'a pas répondu
    private volatile String lastProbeError = "";
    private volatile long nextAttemptMs = 0L;         // back-off après échec
    private volatile int failures = 0;
    private volatile boolean stopping = false;
    private final AtomicBoolean queued = new AtomicBoolean(false);
    private final ReentrantLock refreshLock = new ReentrantLock();
    private int saturatedStreak = 0;                  // touché uniquement par le thread de sonde

    // ═════════════════════════════════════════════════════════════════════
    //  CYCLE DE VIE
    // ═════════════════════════════════════════════════════════════════════

    @PostConstruct
    public void init() {
        JdbcTemplate jt = new JdbcTemplate(dataSource);
        jt.setQueryTimeout(Math.max(5, queryTimeoutSec));
        this.npjt = new NamedParameterJdbcTemplate(jt);
        this.probeDs = buildProbeDataSource();

        this.healthExec = Executors.newSingleThreadScheduledExecutor(daemon("stats-health"));
        this.statsExec = Executors.newSingleThreadExecutor(daemon("stats-refresh"));

        // Aucun accès DB dans le thread de démarrage : tout se passe en tâche de fond.
        healthExec.schedule(new Runnable() { public void run() { probeAndReschedule(); } }, 0, TimeUnit.SECONDS);
        submit(true, "startup");
    }

    @PreDestroy
    public void shutdown() {
        stopping = true;
        if (healthExec != null) healthExec.shutdownNow();
        if (statsExec != null) statsExec.shutdownNow();
        if (probeDs != null) {
            try { probeDs.close(); } catch (Exception ignore) { /* arrêt */ }
        }
    }

    private static ThreadFactory daemon(final String name) {
        return new ThreadFactory() {
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, name);
                t.setDaemon(true);
                return t;
            }
        };
    }

    // ═════════════════════════════════════════════════════════════════════
    //  API PUBLIQUE (O(1), ne bloque jamais, ne touche jamais la base)
    // ═════════════════════════════════════════════════════════════════════

    /** Santé de la base : lecture d'un booléen volatile. Aucune requête. */
    public boolean isSystemHealthy() {
        return dbHealthy;
    }

    /** Dernier message d'erreur de la sonde (diagnostic / logs). */
    public String getLastProbeError() {
        return lastProbeError;
    }

    /**
     * Retourne le snapshot courant et, si nécessaire, DEMANDE (sans attendre) un rafraîchissement
     * en tâche de fond. La page sert donc toujours l'ancien cache pendant la mise à jour.
     */
    public Snapshot current() {
        Snapshot s = snapshot;
        if (dbHealthy && needsRefresh(s, System.currentTimeMillis())) {
            submit(false, "page");
        }
        return s;
    }

    /** Rafraîchissement manuel SYNCHRONE (bouton admin). Ignore TTL, fenêtre horaire et back-off. */
    public void refreshStats() {
        doRefresh(true, true, true, "manual");
    }

    /** Compatibilité ascendante : l'ancien refresh "jour" devient un refresh asynchrone complet. */
    public void refreshTodayOnly() {
        submit(true, "today");
    }

    /**
     * Cron de base : toutes les 2 h de 07h à 18h (7, 9, 11, 13, 15, 17).
     * Surchargeable : stats.refresh.cron dans application.yml.
     * N'EXÉCUTE RIEN lui-même → ne bloque jamais le thread @Scheduled partagé
     * (rtgs-cron, expiring-beneficiaires-cron…).
     */
    @Scheduled(cron = "${stats.refresh.cron:0 0 7-18/2 * * *}")
    public void scheduledRefresh() {
        submit(true, "cron");
    }

    // ═════════════════════════════════════════════════════════════════════
    //  DÉCLENCHEMENT / RAFRAÎCHISSEMENT
    // ═════════════════════════════════════════════════════════════════════

    private boolean needsRefresh(Snapshot s, long now) {
        if (now < nextAttemptMs) return false;                         // back-off actif
        if (s == Snapshot.EMPTY) return true;                          // jamais chargé
        if (!LocalDate.now().equals(s.generatedDate)) return true;     // changement de jour : "aujourd'hui" périmé
        long ageMs = now - s.generatedAtMillis;
        return ageMs >= ttlMinutes * 60000L && inWindow();             // TTL dépassé, pendant les heures de bureau
    }

    private boolean inWindow() {
        int h = LocalTime.now().getHour();
        return h >= windowStartHour && h <= windowEndHour;
    }

    /** Planifie UN rafraîchissement (au plus un en file d'attente). Retourne immédiatement. */
    private void submit(final boolean ignoreTtl, final String reason) {
        if (stopping || statsExec == null) return;
        if (!queued.compareAndSet(false, true)) return;
        try {
            statsExec.execute(new Runnable() {
                public void run() {
                    queued.set(false);
                    doRefresh(ignoreTtl, false, false, reason);
                }
            });
        } catch (RejectedExecutionException e) {
            queued.set(false);
        }
    }

    private boolean doRefresh(boolean ignoreTtl, boolean ignoreHealth, boolean wait, String reason) {
        if (wait) {
            refreshLock.lock();
        } else if (!refreshLock.tryLock()) {
            return false;                                              // un refresh est déjà en cours
        }
        try {
            long now = System.currentTimeMillis();
            Snapshot old = snapshot;
            if (!ignoreTtl && !needsRefresh(old, now)) return false;
            if (!ignoreHealth && !dbHealthy) {
                LOGGER.debug("Refresh stats ignoré ({}) : base indisponible", reason);
                return false;
            }
            if (!isStatsEnabled()) {
                LOGGER.info("ENABLE_PUBLIC_STATS désactivé — rafraîchissement ignoré.");
                nextAttemptMs = System.currentTimeMillis() + ttlMinutes * 60000L;   // ne pas re-tester à chaque visite
                return false;
            }

            long t0 = System.nanoTime();
            LocalDate today = LocalDate.now();

            Kpis kpis = queryKpis(today);                              // échec → on garde l'ancien snapshot

            long[] last14;
            try {
                last14 = queryLast14Days(today);
            } catch (Exception e) {
                LOGGER.warn("last14days échoué ({}) — valeur précédente conservée", rootMessage(e));
                last14 = old.last14;
            }

            List<Map<String, Object>> types;
            try {
                types = queryTopFileTypes(kpis.all.total);
            } catch (Exception e) {
                LOGGER.warn("topFileTypes échoué ({}) — valeur précédente conservée", rootMessage(e));
                types = old.topFileTypes;
            }

            long banks;
            List<String> abbrs;
            try {
                Set<String> excluded = excludedCodeNums();
                banks = queryBanksCount(excluded);
                abbrs = queryBankAbbreviations(excluded);
            } catch (Exception e) {
                LOGGER.warn("organismes échoué ({}) — valeur précédente conservée", rootMessage(e));
                banks = old.banksConnected;
                abbrs = old.bankAbbreviations;
            }

            Snapshot s = new Snapshot(System.currentTimeMillis(), today, kpis, last14, types, banks, abbrs);
            this.snapshot = s;                                         // publication atomique
            this.failures = 0;
            this.nextAttemptMs = 0L;

            LOGGER.info("Stats login OK [{}] {} ms — mois:{} total:{} today:{} taux:{}%",
                    reason, (System.nanoTime() - t0) / 1000000L,
                    s.month.total, s.all.total, s.today.total, String.format(Locale.ROOT, "%.1f", s.ratePctAll));
            return true;

        } catch (Exception e) {
            int f = ++failures;
            long delay = Math.min(10 * 60000L, 30000L * (1L << Math.min(f - 1, 5)));
            nextAttemptMs = System.currentTimeMillis() + delay;
            LOGGER.warn("Refresh stats échoué [{}] ({} échec(s) consécutif(s), prochaine tentative dans {} s) : {}",
                    reason, f, delay / 1000, rootMessage(e));
            LOGGER.debug("Détail de l'échec du refresh stats", e);
            return false;
        } finally {
            refreshLock.unlock();
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    //  SONDE DE SANTÉ (thread dédié — jamais dans un thread HTTP)
    // ═════════════════════════════════════════════════════════════════════

    private void probeAndReschedule() {
        boolean ok;
        try {
            ok = probeOnce() && !poolSaturated();
            if (ok) lastProbeError = "";
        } catch (Throwable t) {
            ok = false;
            lastProbeError = rootMessage(t);
        }

        boolean prev = dbHealthy;
        dbHealthy = ok;
        if (prev && !ok) {
            LOGGER.error("BASE DE DONNÉES INDISPONIBLE — mode dégradé activé : {}", lastProbeError);
        } else if (!prev && ok) {
            LOGGER.info("Base de données de nouveau disponible — mode normal, rafraîchissement des stats.");
            submit(true, "db-recovered");
        }

        if (!stopping) {
            long next = ok ? Math.max(5, probeIntervalSec) : 5;   // base KO : on re-sonde toutes les 5 s
            try {
                healthExec.schedule(new Runnable() { public void run() { probeAndReschedule(); } }, next, TimeUnit.SECONDS);
            } catch (RejectedExecutionException ignore) { /* arrêt de l'application */ }
        }
    }

    private boolean probeOnce() throws SQLException {
        int sec = Math.max(1, probeTimeoutMs / 1000);
        DataSource ds = (probeDs != null) ? probeDs : dataSource;
        try (Connection c = ds.getConnection()) {
            return c.isValid(sec);
        }
    }

    /**
     * Pool principal saturé en continu (≥ 2 sondes de suite : 0 connexion libre ET des threads en attente) :
     * même symptôme pour l'utilisateur qu'une base injoignable → on passe aussi en mode dégradé.
     * Lecture MXBean : aucune requête, aucun blocage.
     */
    private boolean poolSaturated() {
        try {
            if (dataSource instanceof HikariDataSource) {
                HikariPoolMXBean mx = ((HikariDataSource) dataSource).getHikariPoolMXBean();
                if (mx != null) {
                    boolean sat = mx.getIdleConnections() == 0 && mx.getThreadsAwaitingConnection() > 0;
                    saturatedStreak = sat ? saturatedStreak + 1 : 0;
                    if (saturatedStreak >= 2) {
                        lastProbeError = "pool de connexions saturé (" + mx.getActiveConnections() + " actives, "
                                + mx.getThreadsAwaitingConnection() + " en attente)";
                        return true;
                    }
                }
            }
        } catch (Throwable ignore) { /* MXBean indisponible : on ignore */ }
        return false;
    }

    private HikariDataSource buildProbeDataSource() {
        try {
            if (dsProps == null || dsProps.getUrl() == null || dsProps.getUrl().trim().isEmpty()) return null;
            int to = Math.max(1000, probeTimeoutMs);
            HikariConfig c = new HikariConfig();
            c.setPoolName("PortailBA-Probe");
            c.setJdbcUrl(dsProps.getUrl());
            c.setUsername(dsProps.getUsername());
            c.setPassword(dsProps.getPassword());
            String drv = dsProps.getDriverClassName();
            if (drv != null && !drv.trim().isEmpty()) c.setDriverClassName(drv.trim());
            c.setMaximumPoolSize(1);
            c.setMinimumIdle(0);
            c.setConnectionTimeout(to);
            c.setValidationTimeout(Math.max(250, Math.min(2000, to - 500)));
            c.setIdleTimeout(60000);
            c.setMaxLifetime(600000);
            c.setRegisterMbeans(false);
            c.setInitializationFailTimeout(-1);                        // ne bloque / ne lève rien à la création
            // Timeouts réseau Oracle propres à la sonde (pas de blocage sur une machine injoignable)
            c.addDataSourceProperty("oracle.net.CONNECT_TIMEOUT", String.valueOf(to));
            c.addDataSourceProperty("oracle.jdbc.ReadTimeout", String.valueOf(to + 2000));
            return new HikariDataSource(c);
        } catch (Throwable t) {
            LOGGER.warn("Pool de sonde non créé ({}) — la sonde utilisera le pool principal.", rootMessage(t));
            return null;
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    //  REQUÊTES
    // ═════════════════════════════════════════════════════════════════════

    private String prefix() {
        return (dbSchema != null && !dbSchema.trim().isEmpty()) ? dbSchema.trim() + "." : "";
    }

    private static java.sql.Date sd(LocalDate d) {
        return java.sql.Date.valueOf(d);
    }

    /** Paramètre ENABLE_PUBLIC_STATS : absent → activé ; erreur DB → on laisse l'exception remonter. */
    private boolean isStatsEnabled() {
        try {
            String v = npjt.getJdbcOperations().queryForObject(
                    "SELECT valparametre FROM " + prefix() + "parametre WHERE idparametre = 'ENABLE_PUBLIC_STATS'",
                    String.class);
            v = (v == null) ? "" : v.trim();
            return !"0".equals(v) && !"false".equalsIgnoreCase(v);
        } catch (EmptyResultDataAccessException e) {
            return true;
        }
    }

    /**
     * UNE requête, UNE passe : global + mois + mois précédent (même période) + aujourd'hui + hier,
     * chacun ventilé par état. Remplace collectMonthStats + collectTotalStats + collectTodayStats.
     */
    private Kpis queryKpis(LocalDate today) {
        LocalDate firstOfMonth = today.withDayOfMonth(1);
        LocalDate firstOfPrev = firstOfMonth.minusMonths(1);
        LocalDate prevEnd = firstOfPrev.plusDays(today.getDayOfMonth());   // même nombre de jours écoulés
        if (prevEnd.isAfter(firstOfMonth)) prevEnd = firstOfMonth;

        MapSqlParameterSource p = new MapSqlParameterSource()
                .addValue("mStart", sd(firstOfMonth)).addValue("mEnd", sd(today.plusDays(1)))
                .addValue("pStart", sd(firstOfPrev)).addValue("pEnd", sd(prevEnd))
                .addValue("tStart", sd(today)).addValue("tEnd", sd(today.plusDays(1)))
                .addValue("yStart", sd(today.minusDays(1))).addValue("yEnd", sd(today));

        String[][] periods = {
                { "A", null },
                { "M", "DATE_UPLOAD >= :mStart AND DATE_UPLOAD < :mEnd" },
                { "P", "DATE_UPLOAD >= :pStart AND DATE_UPLOAD < :pEnd" },
                { "T", "DATE_UPLOAD >= :tStart AND DATE_UPLOAD < :tEnd" },
                { "Y", "DATE_UPLOAD >= :yStart AND DATE_UPLOAD < :yEnd" } };

        StringBuilder sb = new StringBuilder("SELECT ");
        for (String[] per : periods) {
            String cond = (per[1] == null) ? "1=1" : per[1];
            sb.append("SUM(CASE WHEN ").append(cond).append(" THEN 1 ELSE 0 END) AS ").append(per[0]).append("_T, ");
            for (String[] st : STATES) {
                sb.append("SUM(CASE WHEN ").append(cond).append(" AND LOWER(ETAT_UPLOAD) = '").append(st[1])
                  .append("' THEN 1 ELSE 0 END) AS ").append(per[0]).append('_').append(st[0]).append(", ");
            }
        }
        sb.setLength(sb.length() - 2);
        sb.append(" FROM ").append(prefix()).append("TABLE_UPLOADS");

        ResultSetExtractor<Kpis> ex = new ResultSetExtractor<Kpis>() {
            public Kpis extractData(ResultSet rs) throws SQLException {
                if (!rs.next()) return Kpis.ZERO;
                return new Kpis(readCounts(rs, "A"), readCounts(rs, "M"), readCounts(rs, "P"),
                        readCounts(rs, "T"), readCounts(rs, "Y"));
            }
        };
        Kpis k = npjt.query(sb.toString(), p, ex);
        return k != null ? k : Kpis.ZERO;
    }

    private static Counts readCounts(ResultSet rs, String k) throws SQLException {
        return new Counts(rs.getLong(k + "_T"), rs.getLong(k + "_G"), rs.getLong(k + "_R"),
                rs.getLong(k + "_O"), rs.getLong(k + "_B"));
    }

    /**
     * 14 derniers jours (J-13 … aujourd'hui) en UNE requête. Indices 0..13.
     * CORRECTIF : "+=" (l'ancienne version écrasait quand plusieurs lignes tombaient le même jour)
     * et TRUNC() uniquement en SELECT/GROUP BY (le WHERE reste sur la colonne brute → index utilisable).
     */
    private long[] queryLast14Days(final LocalDate today) {
        final LocalDate start = today.minusDays(13);
        MapSqlParameterSource p = new MapSqlParameterSource()
                .addValue("s", sd(start)).addValue("e", sd(today.plusDays(1)));
        final long[] arr = new long[14];
        npjt.query("SELECT TRUNC(DATE_UPLOAD) AS JOUR, COUNT(1) AS CNT FROM " + prefix() + "TABLE_UPLOADS "
                + "WHERE DATE_UPLOAD >= :s AND DATE_UPLOAD < :e GROUP BY TRUNC(DATE_UPLOAD)", p,
                new RowCallbackHandler() {
                    public void processRow(ResultSet rs) throws SQLException {
                        Timestamp ts = rs.getTimestamp("JOUR");
                        if (ts == null) return;
                        LocalDate d = ts.toLocalDateTime().toLocalDate();
                        long off = java.time.temporal.ChronoUnit.DAYS.between(start, d);
                        if (off >= 0 && off < 14) arr[(int) off] += rs.getLong("CNT");
                    }
                });
        return arr;
    }

    /**
     * Types de fichiers. CORRECTIF : on regroupe par EXTENSION après mappage MIME → ext
     * (avant : "application/zip" et "application/x-zip-compressed" donnaient deux lignes "ZIP").
     * Pourcentage = part du total des fichiers.
     */
    private List<Map<String, Object>> queryTopFileTypes(long totalFiles) {
        final Map<String, TypeAgg> agg = new LinkedHashMap<String, TypeAgg>();
        npjt.getJdbcOperations().query(
                "SELECT FILETYPE, COUNT(1) AS CNT FROM " + prefix() + "TABLE_UPLOADS "
                        + "WHERE FILETYPE IS NOT NULL GROUP BY FILETYPE",
                new RowCallbackHandler() {
                    public void processRow(ResultSet rs) throws SQLException {
                        String mime = rs.getString("FILETYPE");
                        Kind kind = Kind.of(mime);
                        String ext = kind == Kind.OTHER ? otherExt(mime) : kind.ext;
                        TypeAgg a = agg.get(ext);
                        if (a == null) { a = new TypeAgg(kind, ext); agg.put(ext, a); }
                        a.count += rs.getLong("CNT");
                    }
                });
        if (agg.isEmpty()) return Collections.emptyList();

        List<TypeAgg> sorted = new ArrayList<TypeAgg>(agg.values());
        Collections.sort(sorted, new java.util.Comparator<TypeAgg>() {
            public int compare(TypeAgg x, TypeAgg y) { return Long.compare(y.count, x.count); }
        });

        long den = Math.max(1L, totalFiles);
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < sorted.size() && i < TOP_TYPES; i++) {
            TypeAgg a = sorted.get(i);
            int pct = (int) Math.max(1, Math.min(100, Math.round(a.count * 100.0 / den)));
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("ext", a.ext);
            m.put("label", a.kind.label);
            m.put("color", a.kind.gradient);
            m.put("cssColor", a.kind.cssColor);
            m.put("cssBg", a.kind.cssBg);
            m.put("count", Long.valueOf(a.count));
            m.put("pct", Integer.valueOf(pct));
            out.add(Collections.unmodifiableMap(m));
        }
        return Collections.unmodifiableList(out);
    }

    private long queryBanksCount(Set<String> excluded) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        StringBuilder sql = new StringBuilder("SELECT COUNT(DISTINCT code_num) FROM ").append(prefix())
                .append("organisme WHERE 1=1");
        if (!excluded.isEmpty()) {
            sql.append(" AND code_num NOT IN (:ex)");
            p.addValue("ex", new ArrayList<String>(excluded));
        }
        Long v = npjt.queryForObject(sql.toString(), p, Long.class);
        return v != null ? v.longValue() : 0L;
    }

    /** DISTINCT sur l'abréviation : les directions internes de la BA n'apparaissent qu'une fois. */
    private List<String> queryBankAbbreviations(Set<String> excluded) {
        MapSqlParameterSource p = new MapSqlParameterSource();
        StringBuilder sql = new StringBuilder(
                "SELECT ORGANISME_ABREVIATION FROM (SELECT ORGANISME_ABREVIATION, MIN(code_num) AS min_code FROM ")
                .append(prefix()).append("organisme WHERE ORGANISME_ABREVIATION IS NOT NULL "
                        + "AND TRIM(ORGANISME_ABREVIATION) IS NOT NULL");
        if (!excluded.isEmpty()) {
            sql.append(" AND code_num NOT IN (:ex)");
            p.addValue("ex", new ArrayList<String>(excluded));
        }
        sql.append(" GROUP BY ORGANISME_ABREVIATION) ORDER BY min_code ASC");

        List<String> raw = npjt.queryForList(sql.toString(), p, String.class);
        List<String> clean = new ArrayList<String>(raw.size());
        for (String s : raw) {
            if (s != null && !s.trim().isEmpty()) clean.add(s.trim());
        }
        return Collections.unmodifiableList(clean);
    }

    /** ORGANISME_NOT : codes à exclure, séparés par ; , ou espace. Valeurs passées en variables liées. */
    private Set<String> excludedCodeNums() {
        Set<String> out = new HashSet<String>();
        String raw = paramCache.get("ORGANISME_NOT");
        if (raw != null && !raw.trim().isEmpty()) {
            for (String part : raw.trim().split("[;,\\s]+")) {
                String t = part.replaceAll("[^a-zA-Z0-9]", "");
                if (!t.isEmpty()) out.add(t);
            }
        }
        return out;
    }

    private static String rootMessage(Throwable t) {
        Throwable r = t;
        while (r.getCause() != null && r.getCause() != r) r = r.getCause();
        String m = (r.getMessage() != null) ? r.getMessage() : r.getClass().getSimpleName();
        m = m.replace('\n', ' ').replace('\r', ' ');
        return m.length() > 220 ? m.substring(0, 220) + "…" : m;
    }

    // ═════════════════════════════════════════════════════════════════════
    //  GETTERS DE COMPATIBILITÉ (anciens appelants) — tous lisent le snapshot
    // ═════════════════════════════════════════════════════════════════════

    public long getBanksConnected()      { return current().banksConnected; }
    public long getFilesThisMonth()      { return current().month.total; }
    public long getFilesValidated()      { return current().month.processed; }
    public long getFilesRejected()       { return current().month.rejected; }
    public long getFilesPending()        { return current().month.pending; }
    public long getFilesUploaded()       { return current().month.uploaded; }
    public long getTotalAllTime()        { return current().all.total; }
    public long getTotalValidated()      { return current().all.processed; }
    public long getTotalRejected()       { return current().all.rejected; }
    public long getFilesToday()          { return current().today.total; }
    public long getValidatedToday()      { return current().today.processed; }
    public long getRejectedToday()       { return current().today.rejected; }
    public double getValidationRatePct() { return current().ratePctAll; }
    public String getLast7DaysJson()     { return current().last7Json; }
    public List<Map<String, Object>> getTopFileTypes() { return current().topFileTypes; }
    public List<String> getBankAbbreviations()         { return current().bankAbbreviations; }
    public boolean isAvailable() { return !current().bankAbbreviations.isEmpty(); }

    // ═════════════════════════════════════════════════════════════════════
    //  TYPES DE DONNÉES (immuables)
    // ═════════════════════════════════════════════════════════════════════

    /** Compteurs d'une période, ventilés par état. */
    public static final class Counts {
        static final Counts ZERO = new Counts(0, 0, 0, 0, 0);
        public final long total, processed, rejected, pending, uploaded;

        Counts(long total, long processed, long rejected, long pending, long uploaded) {
            this.total = total; this.processed = processed; this.rejected = rejected;
            this.pending = pending; this.uploaded = uploaded;
        }

        /** Taux de traitement = traités / (traités + rejetés), 1 décimale. */
        public double ratePct() {
            long den = processed + rejected;
            return den > 0 ? Math.round(processed * 1000.0 / den) / 10.0 : 0.0;
        }
    }

    static final class Kpis {
        static final Kpis ZERO = new Kpis(Counts.ZERO, Counts.ZERO, Counts.ZERO, Counts.ZERO, Counts.ZERO);
        final Counts all, month, prevMonth, today, yesterday;

        Kpis(Counts all, Counts month, Counts prevMonth, Counts today, Counts yesterday) {
            this.all = all; this.month = month; this.prevMonth = prevMonth;
            this.today = today; this.yesterday = yesterday;
        }
    }

    /** Photographie complète des stats à un instant donné. Jamais modifiée après construction. */
    public static final class Snapshot {
        public static final Snapshot EMPTY = new Snapshot();

        public final long generatedAtMillis;
        public final LocalDate generatedDate;
        public final boolean hasData;

        public final Counts all, month, prevMonth, today, yesterday;
        public final long banksConnected;
        public final long[] last14;                 // J-13 … J-0
        public final long[] last7;                  // J-6 … J-0
        public final String last7Json;
        public final long weekTotal, prevWeekTotal;
        public final double avgPerWorkingDay;       // fichiers / jour ouvré (dimanche→jeudi) sur le mois
        public final double ratePctAll, ratePctMonth;
        public final List<Map<String, Object>> topFileTypes;
        public final List<String> bankAbbreviations;

        private Snapshot() {
            this.generatedAtMillis = 0L; this.generatedDate = EPOCH; this.hasData = false;
            this.all = Counts.ZERO; this.month = Counts.ZERO; this.prevMonth = Counts.ZERO;
            this.today = Counts.ZERO; this.yesterday = Counts.ZERO;
            this.banksConnected = 0L;
            this.last14 = new long[14]; this.last7 = new long[7]; this.last7Json = "[0,0,0,0,0,0,0]";
            this.weekTotal = 0L; this.prevWeekTotal = 0L; this.avgPerWorkingDay = 0.0;
            this.ratePctAll = 0.0; this.ratePctMonth = 0.0;
            this.topFileTypes = Collections.emptyList();
            this.bankAbbreviations = Collections.emptyList();
        }

        Snapshot(long at, LocalDate date, Kpis k, long[] last14, List<Map<String, Object>> types,
                 long banks, List<String> abbrs) {
            this.generatedAtMillis = at; this.generatedDate = date; this.hasData = true;
            this.all = k.all; this.month = k.month; this.prevMonth = k.prevMonth;
            this.today = k.today; this.yesterday = k.yesterday;
            this.banksConnected = banks;

            long[] l14 = (last14 != null && last14.length == 14) ? last14.clone() : new long[14];
            this.last14 = l14;
            this.last7 = java.util.Arrays.copyOfRange(l14, 7, 14);
            long w = 0, pw = 0;
            for (int i = 0; i < 7; i++) { pw += l14[i]; w += l14[i + 7]; }
            this.weekTotal = w; this.prevWeekTotal = pw;

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < last7.length; i++) { if (i > 0) sb.append(','); sb.append(last7[i]); }
            this.last7Json = sb.append(']').toString();

            int wd = workingDays(date.withDayOfMonth(1), date);
            this.avgPerWorkingDay = wd > 0 ? Math.round(k.month.total * 10.0 / wd) / 10.0 : 0.0;
            this.ratePctAll = k.all.ratePct();
            this.ratePctMonth = k.month.ratePct();
            this.topFileTypes = types != null ? types : Collections.<Map<String, Object>>emptyList();
            this.bankAbbreviations = abbrs != null ? abbrs : Collections.<String>emptyList();
        }

        /** Jours ouvrés algériens : tous sauf vendredi et samedi. */
        private static int workingDays(LocalDate from, LocalDate to) {
            int n = 0;
            for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
                DayOfWeek w = d.getDayOfWeek();
                if (w != DayOfWeek.FRIDAY && w != DayOfWeek.SATURDAY) n++;
            }
            return n;
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    //  CLASSIFICATION DES TYPES DE FICHIERS (remplace 4 fonctions parallèles)
    //
    //  CORRECTIF : "…openxmlformats-officedocument.wordprocessingml…" CONTIENT "xml" ;
    //  l'ancien test contains("xml") placé avant "word" affichait donc DOCX/PPTX comme "XML".
    // ═════════════════════════════════════════════════════════════════════

    private enum Kind {
        XLSX("XLSX", "Fichier Excel",  "linear-gradient(90deg,#22c55e,#4ade80)", "#22c55e", "rgba(34,197,94,0.10)"),
        XLS ("XLS",  "Fichier Excel",  "linear-gradient(90deg,#22c55e,#4ade80)", "#22c55e", "rgba(34,197,94,0.10)"),
        PDF ("PDF",  "Document PDF",   "linear-gradient(90deg,#ef4444,#f87171)", "#f87171", "rgba(239,68,68,0.10)"),
        ZIP ("ZIP",  "Archive ZIP",    "linear-gradient(90deg,#3b82f6,#60a5fa)", "#60a5fa", "rgba(59,130,246,0.10)"),
        RAR ("RAR",  "Archive RAR",    "linear-gradient(90deg,#8b5cf6,#a78bfa)", "#a78bfa", "rgba(139,92,246,0.10)"),
        DOCX("DOCX", "Document Word",  "linear-gradient(90deg,#2563eb,#60a5fa)", "#60a5fa", "rgba(59,130,246,0.10)"),
        DOC ("DOC",  "Document Word",  "linear-gradient(90deg,#2563eb,#60a5fa)", "#60a5fa", "rgba(59,130,246,0.10)"),
        PPTX("PPTX", "Présentation",   "linear-gradient(90deg,#ea580c,#fb923c)", "#fb923c", "rgba(234,88,12,0.10)"),
        PPT ("PPT",  "Présentation",   "linear-gradient(90deg,#ea580c,#fb923c)", "#fb923c", "rgba(234,88,12,0.10)"),
        JSON("JSON", "Format JSON",    "linear-gradient(90deg,#f59e0b,#fbbf24)", "#fbbf24", "rgba(251,191,36,0.10)"),
        XML ("XML",  "Fichier XML",    "linear-gradient(90deg,#0891b2,#22d3ee)", "#22d3ee", "rgba(8,145,178,0.10)"),
        DMP ("DMP",  "Dump Oracle",    "linear-gradient(90deg,#e1cd5e,#fff8dc)", "#e1cd5e", "rgba(225,205,94,0.10)"),
        OTHER("???", "Autre",          "linear-gradient(90deg,rgba(255,255,255,0.4),rgba(255,255,255,0.2))",
                "rgba(255,255,255,0.45)", "rgba(255,255,255,0.06)");

        final String ext, label, gradient, cssColor, cssBg;

        Kind(String ext, String label, String gradient, String cssColor, String cssBg) {
            this.ext = ext; this.label = label; this.gradient = gradient; this.cssColor = cssColor; this.cssBg = cssBg;
        }

        static Kind of(String mime) {
            if (mime == null) return OTHER;
            String m = mime.toLowerCase(Locale.ROOT);
            if (m.contains("spreadsheetml"))                      return XLSX;
            if (m.contains("ms-excel") || m.contains("excel"))    return XLS;
            if (m.contains("pdf"))                                return PDF;
            if (m.contains("zip"))                                return ZIP;
            if (m.contains("rar"))                                return RAR;
            if (m.contains("wordprocessingml"))                   return DOCX;
            if (m.contains("msword"))                             return DOC;
            if (m.contains("presentationml"))                     return PPTX;
            if (m.contains("powerpoint"))                         return PPT;
            if (m.contains("json"))                               return JSON;
            if (m.endsWith("/xml") || m.endsWith("+xml"))         return XML;
            if (m.contains("octet-stream") || m.contains("pcap") || m.contains("tcpdump")) return DMP;
            return OTHER;
        }
    }

    private static String otherExt(String mime) {
        if (mime == null || mime.indexOf('/') < 0) return "???";
        String sub = mime.substring(mime.lastIndexOf('/') + 1).trim();
        if (sub.isEmpty()) return "???";
        sub = sub.toUpperCase(Locale.ROOT);
        return sub.length() > 6 ? sub.substring(0, 6) : sub;
    }

    private static final class TypeAgg {
        final Kind kind; final String ext; long count;
        TypeAgg(Kind kind, String ext) { this.kind = kind; this.ext = ext; }
    }
}
