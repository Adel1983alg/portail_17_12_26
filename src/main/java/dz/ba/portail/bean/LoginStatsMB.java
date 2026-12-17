package dz.ba.portail.bean;

import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;
import javax.inject.Named;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import dz.ba.portail.service.PublicStatsCacheService;
import dz.ba.portail.service.PublicStatsCacheService.Snapshot;

/**
 * Managed Bean — statistiques publiques de la page de connexion.
 *
 * ► AUCUN ACCÈS BASE DE DONNÉES ici, jamais : tout vient du Snapshot en mémoire.
 * ► COHÉRENCE PAR REQUÊTE : le snapshot (et l'état de santé) sont lus UNE fois par rendu de page
 *   puis gardés dans le requestMap. Les ~60 expressions EL de la page voient donc toutes les mêmes
 *   chiffres, même si un refresh se termine pendant le rendu, et l'EL ne touche plus qu'une Map.
 * ► Les noms de getters existants sont conservés → login.xhtml fonctionne sans modification.
 *   Vocabulaire : "validated" (code) = "traité" (affichage métier).
 */
@Named("loginStatsMB")
@ApplicationScoped
public class LoginStatsMB {

    private static final String REQ_SNAP   = "ba.loginStats.snapshot";
    private static final String REQ_HEALTH = "ba.loginStats.healthy";
    /** Abréviation → nom de fichier : lettres/chiffres/espace/_/- uniquement (aucun '.', '/' ni '\' : pas de traversée). */
    private static final Pattern SAFE_ABBR = Pattern.compile("^[\\p{L}\\p{N} _\\-]{1,40}$");
    private static final String MINUS = "\u2212";
    private static final String DASH  = "\u2014";

    @Autowired
    private PublicStatsCacheService statsService;

    /** Existence des logos : calculée une fois par abréviation puis mémorisée (invalidée à chaque nouveau snapshot). */
    private final ConcurrentHashMap<String, Boolean> logoCache = new ConcurrentHashMap<String, Boolean>();
    private volatile long logoCacheEpoch = -1L;


    // ═════════════════════════════════════════════════════════════════════
    //  ROBUSTESSE : ces getters ne doivent JAMAIS lever d'exception pendant le rendu.
    //  Une exception ici tronque la page HTML au milieu (et le formulaire de connexion, en bas, disparaît).
    // ═════════════════════════════════════════════════════════════════════

    /** Service de stats : injecté par Spring, sinon retrouvé dans le contexte web (un bean CDI @ApplicationScoped n'est pas toujours traité par @Autowired). */
    private PublicStatsCacheService svc() {
        PublicStatsCacheService x = statsService;
        if (x != null) return x;
        try {
            FacesContext fc = FacesContext.getCurrentInstance();
            if (fc != null) {
                ServletContext sc = (ServletContext) fc.getExternalContext().getContext();
                WebApplicationContext ctx = WebApplicationContextUtils.getWebApplicationContext(sc);
                if (ctx != null) { x = ctx.getBean(PublicStatsCacheService.class); statsService = x; }
            }
        } catch (Exception e) {
            LOGGER_WARN("PublicStatsCacheService introuvable : " + e);
        }
        return x;
    }

    private Snapshot safeCurrent() {
        try {
            PublicStatsCacheService x = svc();
            Snapshot sn = (x != null) ? x.current() : null;
            return sn != null ? sn : Snapshot.EMPTY;
        } catch (Throwable t) {
            LOGGER_WARN("Stats indisponibles (page servie sans statistiques) : " + t);
            return Snapshot.EMPTY;
        }
    }

    private boolean safeHealthy() {
        try {
            PublicStatsCacheService x = svc();
            return x != null && x.isSystemHealthy();
        } catch (Throwable t) {
            return false;
        }
    }

    private static void LOGGER_WARN(String m) {
        org.slf4j.LoggerFactory.getLogger(LoginStatsMB.class).warn(m);
    }

    // ═════════════════════════════════════════════════════════════════════
    //  ACCÈS AU SNAPSHOT (une lecture par requête)
    // ═════════════════════════════════════════════════════════════════════

    private Snapshot s() {
        try { return s0(); } catch (Throwable t) { return Snapshot.EMPTY; }
    }

    private Snapshot s0() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc == null) return safeCurrent();
        Map<String, Object> rm = fc.getExternalContext().getRequestMap();
        Object cached = rm.get(REQ_SNAP);
        if (cached instanceof Snapshot) return (Snapshot) cached;
        Snapshot snap = safeCurrent();          // peut DEMANDER un refresh asynchrone, ne bloque jamais
        rm.put(REQ_SNAP, snap);
        return snap;
    }

    // ── Santé du système ─────────────────────────────────────────────────

    /** Lecture d'un booléen volatile (aucune requête SQL) ; figé pour toute la durée du rendu. */
    public boolean isSystemHealthy() {
        try { return h0(); } catch (Throwable t) { return false; }
    }

    private boolean h0() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc == null) return safeHealthy();
        Map<String, Object> rm = fc.getExternalContext().getRequestMap();
        Object c = rm.get(REQ_HEALTH);
        if (c instanceof Boolean) return ((Boolean) c).booleanValue();
        boolean h = safeHealthy();
        rm.put(REQ_HEALTH, Boolean.valueOf(h));
        return h;
    }

    public boolean isDegraded() { return !isSystemHealthy(); }

    /** true dès qu'un premier jeu de statistiques a été chargé (sinon : afficher "chargement"). */
    public boolean isStatsAvailable() { return s().hasData; }

    /** Heure de la dernière mise à jour des stats, ex. "13:00" (chaîne vide si jamais chargé). */
    public String getUpdatedAt() {
        Snapshot sn = s();
        if (!sn.hasData) return "";
        DateFormat f = new SimpleDateFormat("HH:mm", Locale.ROOT);   // instance locale : SimpleDateFormat n'est pas thread-safe
        return f.format(new Date(sn.generatedAtMillis));
    }

    // ═════════════════════════════════════════════════════════════════════
    //  AUJOURD'HUI / HIER
    // ═════════════════════════════════════════════════════════════════════
    public long getFilesToday()       { return s().today.total; }
    public long getValidatedToday()   { return s().today.processed; }
    public long getRejectedToday()    { return s().today.rejected; }

    public long getFilesYesterday()     { return s().yesterday.total; }
    public long getValidatedYesterday() { return s().yesterday.processed; }
    public long getRejectedYesterday()  { return s().yesterday.rejected; }

    // ═════════════════════════════════════════════════════════════════════
    //  MOIS EN COURS
    // ═════════════════════════════════════════════════════════════════════
    public long getBanksConnected()   { return s().banksConnected; }
    public long getFilesThisMonth()   { return s().month.total; }
    public long getFilesValidated()   { return s().month.processed; }
    public long getFilesRejected()    { return s().month.rejected; }
    /** Attente de complément (orange). */
    public long getFilesPending()     { return s().month.pending; }
    /** Téléversés, pas encore traités (bleu). */
    public long getFilesUploaded()    { return s().month.uploaded; }

    /** Taux de traitement du mois (traités / (traités + rejetés)), 1 décimale. */
    public double getMonthRatePct()   { return s().ratePctMonth; }

    /** Moyenne de fichiers par jour ouvré (dimanche→jeudi), arrondie : prête pour un .count-up. */
    public long getAvgPerWorkingDay() { return Math.round(s().avgPerWorkingDay); }

    // ── Évolution mois en cours vs mois précédent À PÉRIODE ÉGALE ────────
    public boolean isMonthDeltaAvailable() { return s().prevMonth.total > 0; }
    public String getMonthDeltaText()  { Snapshot x = s(); return deltaText(x.month.total, x.prevMonth.total); }
    public String getMonthDeltaTrend() { Snapshot x = s(); return trend(x.month.total, x.prevMonth.total); }

    // ═════════════════════════════════════════════════════════════════════
    //  7 DERNIERS JOURS
    // ═════════════════════════════════════════════════════════════════════
    public String getLast7DaysJson()   { return s().last7Json; }
    public long getWeekTotal()         { return s().weekTotal; }
    public long getPrevWeekTotal()     { return s().prevWeekTotal; }
    public boolean isWeekDeltaAvailable() { return s().prevWeekTotal > 0; }
    public String getWeekDeltaText()   { Snapshot x = s(); return deltaText(x.weekTotal, x.prevWeekTotal); }
    public String getWeekDeltaTrend()  { Snapshot x = s(); return trend(x.weekTotal, x.prevWeekTotal); }

    // ═════════════════════════════════════════════════════════════════════
    //  CUMUL DEPUIS 2022
    // ═════════════════════════════════════════════════════════════════════
    public long getTotalAllTime()      { return s().all.total; }
    public long getTotalValidated()    { return s().all.processed; }
    public long getTotalRejected()     { return s().all.rejected; }
    public long getTotalPending()      { return s().all.pending; }
    public long getTotalUploaded()     { return s().all.uploaded; }
    /** Taux de traitement global (nom historique conservé : data-pct de l'anneau). */
    public double getValidationRatePct() { return s().ratePctAll; }

    // ═════════════════════════════════════════════════════════════════════
    //  TYPES DE FICHIERS
    //  Chaque Map : ext, label, color, cssColor, cssBg, count (Long), pct (Integer, part du total 1-100)
    // ═════════════════════════════════════════════════════════════════════
    public List<Map<String, Object>> getTopFileTypes() { return s().topFileTypes; }
    public boolean isTopFileTypesAvailable()           { return !s().topFileTypes.isEmpty(); }

    // ═════════════════════════════════════════════════════════════════════
    //  BANQUES
    // ═════════════════════════════════════════════════════════════════════
    public List<String> getBankAbbreviations() {
        List<String> l = s().bankAbbreviations;
        return l != null ? l : Collections.<String>emptyList();
    }

    public boolean isTickerAvailable() { return !getBankAbbreviations().isEmpty(); }

    /**
     * Le logo existe-t-il dans /resources/images/banq/{abbr}_S.png ?
     * Avant : un getResource() (accès disque / classpath) par banque, DEUX fois par rendu
     * (rendered + style). Maintenant : un seul accès par banque, puis lecture en mémoire.
     */
    public boolean bankLogoExists(String abbr) {
        if (abbr == null) return false;
        String key = abbr.trim();
        if (key.isEmpty() || !SAFE_ABBR.matcher(key).matches()) return false;

        long epoch = s().generatedAtMillis;
        if (epoch != logoCacheEpoch) {                    // nouveau snapshot : on réévalue (logo ajouté entre-temps)
            logoCache.clear();
            logoCacheEpoch = epoch;
        }
        Boolean known = logoCache.get(key);
        if (known != null) return known.booleanValue();

        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc == null) return false;                     // pas de contexte : on ne mémorise pas
        boolean exists;
        try {
            URL res = fc.getExternalContext().getResource("/resources/images/banq/" + key + "_S.png");
            exists = (res != null);
        } catch (Exception e) {
            exists = false;
        }
        logoCache.put(key, Boolean.valueOf(exists));
        return exists;
    }

    // ═════════════════════════════════════════════════════════════════════
    //  UTILITAIRES
    // ═════════════════════════════════════════════════════════════════════

    /** "+12%", "−5%", "0%" ou "—" si pas de base de comparaison. Neutre vis-à-vis de la langue. */
    private static String deltaText(long cur, long prev) {
        if (prev <= 0) return DASH;
        long pct = Math.round((cur - prev) * 100.0 / prev);
        if (pct > 0) return "+" + pct + "%";
        if (pct < 0) return MINUS + Math.abs(pct) + "%";
        return "0%";
    }

    /** "up" | "down" | "flat" : sert de classe CSS (.stat-d.up / .down / .flat). */
    private static String trend(long cur, long prev) {
        if (prev <= 0) return "flat";
        long pct = Math.round((cur - prev) * 100.0 / prev);
        return pct > 0 ? "up" : (pct < 0 ? "down" : "flat");
    }
}
