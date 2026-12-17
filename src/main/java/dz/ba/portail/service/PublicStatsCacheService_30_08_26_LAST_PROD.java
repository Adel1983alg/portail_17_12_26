package dz.ba.portail.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import dz.ba.portail.util.EmailParameterCache;

/**
 * Cache des statistiques publiques affichées sur la page de connexion.
 *
 * PERFORMANCE — 200 000 lignes dans TABLE_UPLOADS :
 *  ► UNE SEULE requête SQL GROUP BY remplace 4 COUNT séparés.
 *    Coût : un seul full-scan ou index range scan au lieu de 4.
 *  ► Les résultats sont mis en cache en mémoire (volatile pour la visibilité multi-thread).
 *  ► Rafraîchissement programmé 07h00 et 13h00 seulement (cron).
 *    La page de login ne déclenche AUCUNE requête DB à l'affichage.
 *
 * INDEX RECOMMANDÉ sur Oracle (à créer si pas déjà présent) :
 *   CREATE INDEX IDX_UPLOADS_DATE_ETAT   ON TABLE_UPLOADS (DATE_UPLOAD, ETAT_UPLOAD);
 *   Cet index couvre les 2 colonnes des 2 requêtes → index-only scan possible.
 *   
 *   CREATE INDEX IDX_UPLOADS_FILETYPE  ON TABLE_UPLOADS (FILETYPE);
 *
 * Statuts (colonne ETAT_UPLOAD / COLOR dans l'entité) :
 *   blue   → Téléversé (en attente de traitement)
 *   green  → Traité / Validé
 *   orange → Attente de complément
 *   red    → Rejeté
 */
//@Service
public class PublicStatsCacheService_30_08_26_LAST_PROD {

    private static final Logger LOGGER = LoggerFactory.getLogger(PublicStatsCacheService_30_08_26_LAST_PROD.class);

    //@Autowired
    private JdbcTemplate jdbcTemplate;
    
    //@Autowired
	EmailParameterCache paramCache;
    
    @Value("${spring.datasource.hikari.schema:}")
    private String dbSchema;

    private String prefix() {
        return (dbSchema != null && !dbSchema.trim().isEmpty())
            ? dbSchema.trim() + "."
            : "";
    }
    
    /**
     * Checks database connectivity seamlessly using JdbcTemplate.
     */
    public boolean isSystemHealthy() {
        try {
            String query = "SELECT 1 FROM DUAL";
            jdbcTemplate.execute(query);
            return true;
        } catch (Exception e) {
            LOGGER.error("Database health check failed: {}", e.getMessage());
            return false;
        }
    }

    // ── Statistiques du mois en cours ────────────────────────────────────
    private volatile long banksConnected  = 0;
    private volatile long filesThisMonth  = 0;
    private volatile long filesValidated  = 0;   // green
    private volatile long filesRejected   = 0;   // red
    private volatile long filesPending    = 0;   // orange (attente complément)
    private volatile long filesUploaded   = 0;   // blue  (téléversé, pas encore traité)

    // ── Statistiques globales (toutes dates depuis 2022) ─────────────────
    private volatile long totalAllTime    = 0;
    private volatile long totalValidated  = 0;   // green total
    private volatile long totalRejected   = 0;   // red total

    // ── Statistiques du jour (aujourd'hui) ───────────────────────────────
    private volatile long filesToday      = 0;
    private volatile long validatedToday  = 0;
    private volatile long rejectedToday   = 0;

    // ── Activité des 7 derniers jours (pour le mini sparkline) ───────────
    // clé = "J-6" … "J-0"  valeur = nombre d'uploads
    private volatile long[] last7Days     = new long[7];  // index 0=J-6, 6=aujourd'hui

    // ── Taux de validation (arrondi à 1 décimale) ────────────────────────
    private volatile double validationRatePct = 0.0;

    // ─────────────────────────────────────────────────────────────────────

    // ── Top 3 types de fichiers ──────────────────────────────────────────
    // Chaque entrée : {"ext":"xlsx","label":"Excel","count":2841,"pct":100}
    private volatile List<Map<String, Object>> topFileTypes = Collections.emptyList();

    /** Liste des abréviations bancaires ex: ["BNA","CPA","BEA",...] */
    private volatile List<String> bankAbbreviations = Collections.emptyList();
    
    @PostConstruct
    public void init() {
        refreshStats();
    }

    /**
     * Rafraîchit à 07h00 et 13h00 chaque jour ouvrable.
     * Pour forcer un refresh manuel (admin), appeler refreshStats() directement.
     */
    // @Scheduled(cron = "0 0 7,13 * * SUN-THU") // @Scheduled(cron = "0 0 7,13 * * MON-FRI")
    @Scheduled(cron = "0 0 7,13 * * *")   // tous les jours, 07h et 13h
    public void refreshStats() {
        LOGGER.info("Début rafraîchissement stats publiques (page login)…");
        try {
            if (!isStatsEnabled()) {
                LOGGER.info("ENABLE_PUBLIC_STATS désactivé — rafraîchissement ignoré.");
                return;
            }
            collectBanks();
            collectMonthStats();
            collectTotalStats();
            collectTodayStats();
            collectLast7Days();
            computeRates();
            collectTopFileTypes();
            collectBankAbRV();
            // removed 07/06/26 LOGGER.info("Stats login OK — mois: {} total:{} today:{} taux:{}%",   filesThisMonth, totalAllTime, filesToday, topFileTypes.size(),  String.format("%.1f", validationRatePct));
         // ─── 3. LOG CORRIGÉ : validationRatePct en 4ème position ──────────
            LOGGER.info("Stats login OK — mois:{} total:{} today:{} taux:{}%",
                filesThisMonth, totalAllTime, filesToday,
                String.format("%.1f", validationRatePct));
        } catch (Exception e) {
            // System.err.println("exception scheduler refresh");
        	//e.printStackTrace();
        	LOGGER.error("Erreur rafraîchissement stats publiques", e);
        }
    }
    
    /** Refresh données du jour toutes les 30 minutes */
   // @Scheduled(cron = "0 */30 * * * *")
    //@Scheduled(cron = "0 0 7,13 * * SUN-THU") // @Scheduled(cron = "0 0 7,13 * * MON-FRI")
    @Scheduled(cron = "0 0 7,13 * * *")   // tous les jours, 07h et 13h
    public void refreshTodayOnly() {
        try {
            if (!isStatsEnabled()) return;
            collectLast7Days();
            collectTodayStats();
            collectTopFileTypes();
            LOGGER.debug("Refresh today OK — today={} last7={}", filesToday, Arrays.toString(last7Days));
        } catch (Exception e) {
            LOGGER.warn("Erreur refresh today : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — banques Abreviations 
    // ─────────────────────────────────────────────────────────────────────
    
    private void collectBankAbRV() {
        try {
            /*
             * Requête légère — retourne uniquement les abréviations.
             * Adapter le nom de la colonne selon ta table organisme :
             *   code_num  → pour l'ORDER BY
             *   abreviation → pour le nom du logo
             *
             * Si ta colonne s'appelle différemment, remplacer ici.
             */
            // ── ÉTAPE 1 : lire le paramètre d'exclusion ────────────────────
            // "ORGANISME_NOT" contient les code_num à exclure, ex: "050;099;111"
            // Adapter getParam() selon ton implémentation de emailParameterCache.
            // Si le cache expose getParameterValue(String key) :
            //   String excludeRaw = emailParameterCache.getParameterValue("ORGANISME_NOT");
            // Si c'est une Map :
            //   String excludeRaw = emailParameterCache.getParams().get("ORGANISME_NOT");
        	
                       
            // ── ÉTAPE 2 : construire la requête avec exclusion ─────────────
            /*
             * DÉDUPLICATION BA :
             * On utilise DISTINCT sur ORGANISME_ABREVIATION pour n'avoir qu'une ligne "BA".
             * Toutes les directions internes ont le même ORGANISME_ABREVIATION = 'BA'
             * → DISTINCT retourne "BA" une seule fois.
             *
             * ORDER BY MIN(code_num) : pour Oracle, avec DISTINCT on ne peut pas
             * ORDER BY directement sur code_num (pas dans la SELECT list).
             * Solution : sous-requête avec MIN(code_num) pour ordonner sur le principal.
             *
             * Si ta table s'appelle autrement, adapter le nom de colonne.
             */
            String prefix = prefix();

            java.util.Set<String> excludedCodeNums = getExcludedCodeNums();

            StringBuilder sql = new StringBuilder(
                "SELECT ORGANISME_ABREVIATION " +
                "FROM ( " +
                "  SELECT ORGANISME_ABREVIATION, MIN(code_num) AS min_code " +
                "  FROM " + prefix + "organisme " +
                "  WHERE ORGANISME_ABREVIATION IS NOT NULL " +
                "  AND TRIM(ORGANISME_ABREVIATION) IS NOT NULL "
            );

            sql.append(buildExcludedCodeNumClause(excludedCodeNums));

            sql.append(
                " GROUP BY ORGANISME_ABREVIATION " +
                ") " +
                "ORDER BY min_code ASC"
            );
            LOGGER.debug("collectBankAbrv SQL : {}", sql);

            List<String> result = jdbcTemplate.queryForList(sql.toString(), String.class);
          

            // removed 17/05/26 String sql =  "SELECT ORGANISME_ABREVIATION " + "FROM organisme " + "WHERE ORGANISME_ABREVIATION IS NOT NULL " + "ORDER BY code_num ASC";
         // ── ÉTAPE 3 : nettoyage défensif ──────────────────────────────
            List<String> clean = new java.util.ArrayList<>();
            for (String abbr : result) {
                if (abbr != null && !abbr.trim().isEmpty()) {
                    // Trim pour éviter les espaces parasites d'Oracle
                    clean.add(abbr.trim());
                }
            }
            this.bankAbbreviations = Collections.unmodifiableList(clean);

            LOGGER.info("collectBankAbrv OK — {} organismes (exclus: {})",  clean.size(), excludedCodeNums.size());
            //System.err.println("public stat collect abbr size: " + clean.size()+ " exclus: " + excludedCodeNums);
 
            // removed 17/05/26 this.bankAbbreviations = jdbcTemplate.queryForList(sql, String.class);
            // removed 17/05/26 LOGGER.info("OrganismeTickerMB initialisé : {} banques chargées", bankAbbreviations.size());
 //System.err.println("public stat collect abvr size: "+bankAbbreviations.size());
        } catch (Exception e) {
            LOGGER.warn("OrganismeTickerMB — impossible de charger les organismes : {}", e.getMessage());
            this.bankAbbreviations = Collections.emptyList();
        }
    }

    	
    /**
     * Retourne true si au moins une banque est disponible.
     * Permet de masquer le ticker si la DB n'est pas accessible.
     */
    public boolean isAvailable() {
        return bankAbbreviations != null && !bankAbbreviations.isEmpty();
    }


    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — banques
    // ─────────────────────────────────────────────────────────────────────

    private void collectBanks() {
        try {
        	String prefix = prefix();
        	
        	java.util.Set<String> excludedCodeNums = getExcludedCodeNums();
            String sql =
                "SELECT COUNT(DISTINCT code_num) " +
                "FROM " + prefix + "organisme " +
                "WHERE 1=1 " +
                buildExcludedCodeNumClause(excludedCodeNums);

            LOGGER.debug("collectBanks SQL : {}", sql);
            Long v = jdbcTemplate.queryForObject(sql, Long.class);
        	// removed 17/05/26 Long v = jdbcTemplate.queryForObject(    "SELECT COUNT(1) FROM " + prefix + "organisme",   Long.class  	);
        	
            this.banksConnected = v != null ? v : 0;
        } catch (Exception e) {
            LOGGER.warn("collectBanks échoué : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — mois en cours (UNE seule requête GROUP BY)
    //
    //  Oracle : TRUNC(SYSDATE,'MM') = 1er du mois à 00:00:00
    //  Une seule passe sur l'index IDX_UPLOADS_DATE_ETAT
    // ─────────────────────────────────────────────────────────────────────

    private void collectMonthStats() {
        try {
            /*
             * Retourne des lignes : (etat_upload, count)
             * On initialise tous les compteurs à 0 avant d'itérer
             * → si un statut est absent ce mois-ci, il reste à 0.
             */
        	String prefix = prefix();

			/*
			 * String sql = "SELECT ETAT_UPLOAD, COUNT(1) AS cnt " + "FROM " + prefix +
			 * "TABLE_UPLOADS " + "WHERE DATE_UPLOAD >= TRUNC(SYSDATE, 'MM') " +
			 * "GROUP BY ETAT_UPLOAD";
			 */
        	
        	 // Premier jour du mois en cours, calculé côté Java → portable
            LocalDate firstOfMonth = LocalDate.now().withDayOfMonth(1);
            java.sql.Date dateMonth = java.sql.Date.valueOf(firstOfMonth);

            String sql =
                "SELECT ETAT_UPLOAD, COUNT(1) AS cnt " +
                "FROM " + prefix + "TABLE_UPLOADS " +
                "WHERE DATE_UPLOAD >= ? " +
                "GROUP BY ETAT_UPLOAD";

            long month = 0, green = 0, red = 0, orange = 0, blue = 0;
            // removed 07/06/26 List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, dateMonth);
            for (Map<String, Object> row : rows) {
                String etat = toString(row.get("ETAT_UPLOAD"));
                long   cnt  = toLong(row.get("CNT"));
                month += cnt;
                if ("green".equalsIgnoreCase(etat))  green  += cnt;
                else if ("red".equalsIgnoreCase(etat))   red    += cnt;
                else if ("orange".equalsIgnoreCase(etat)) orange += cnt;
                else if ("blue".equalsIgnoreCase(etat))  blue   += cnt;
            }
            this.filesThisMonth = month;
            this.filesValidated = green;
            this.filesRejected  = red;
            this.filesPending   = orange;
            this.filesUploaded  = blue;
        } catch (Exception e) {
            LOGGER.warn("collectMonthStats échoué : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — totaux depuis le 10/01/2022
    // ─────────────────────────────────────────────────────────────────────

    private void collectTotalStats() {
        try {
        	String prefix = prefix();

        	String sql =
        	    "SELECT ETAT_UPLOAD, COUNT(1) AS cnt " +
        	    "FROM " + prefix + "TABLE_UPLOADS " +
        	    "GROUP BY ETAT_UPLOAD";

            long total = 0, green = 0, red = 0;
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            for (Map<String, Object> row : rows) {
                String etat = toString(row.get("ETAT_UPLOAD"));
                long   cnt  = toLong(row.get("CNT"));
                total += cnt;
                if ("green".equalsIgnoreCase(etat)) green += cnt;
                else if ("red".equalsIgnoreCase(etat))  red   += cnt;
            }
            this.totalAllTime   = total;
            this.totalValidated = green;
            this.totalRejected  = red;
        } catch (Exception e) {
            LOGGER.warn("collectTotalStats échoué : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — aujourd'hui
    // ─────────────────────────────────────────────────────────────────────

    private void collectTodayStats() {
        try {
        	String prefix = prefix();

			/*
			 * String sql = "SELECT ETAT_UPLOAD, COUNT(1) AS cnt " + "FROM " + prefix +
			 * "TABLE_UPLOADS " + "WHERE DATE_UPLOAD = TRUNC(SYSDATE) " +
			 * "GROUP BY ETAT_UPLOAD";
			 */
        	
        	 // Plage [aujourd'hui 00:00 → demain 00:00[ calculée côté Java → portable added 07/06/2026 
            LocalDate today = LocalDate.now();
            java.sql.Date dateStart = java.sql.Date.valueOf(today);
            java.sql.Date dateEnd   = java.sql.Date.valueOf(today.plusDays(1));

            String sql =
                "SELECT ETAT_UPLOAD, COUNT(1) AS cnt " +
                "FROM " + prefix + "TABLE_UPLOADS " +
                "WHERE DATE_UPLOAD >= ? " +
                "  AND DATE_UPLOAD <  ? " +
                "GROUP BY ETAT_UPLOAD";

            long todayCnt = 0, green = 0, red = 0;
			/* removed 07/06/2026 List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql); */
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, dateStart, dateEnd);
            for (Map<String, Object> row : rows) {
                String etat = toString(row.get("ETAT_UPLOAD"));
                long   cnt  = toLong(row.get("CNT"));
                todayCnt += cnt;
                if ("green".equalsIgnoreCase(etat)) green += cnt;
                else if ("red".equalsIgnoreCase(etat))  red   += cnt;
            }
            this.filesToday     = todayCnt;
            this.validatedToday = green;
            this.rejectedToday  = red;
        } catch (Exception e) {
            LOGGER.warn("collectTodayStats échoué : {}", e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — sparkline 7 jours
    //  Retourne 7 valeurs : J-6, J-5, …, J-1, J-0
    // ─────────────────────────────────────────────────────────────────────

    
    private void collectLast7Days() {

        try {

            String prefix = prefix();
			/*
			 * String sql = "SELECT TRUNC(DATE_UPLOAD) AS JOUR, COUNT(1) AS CNT " + "FROM "
			 * + prefix + "TABLE_UPLOADS " + "WHERE DATE_UPLOAD >= TRUNC(SYSDATE) - 6 " +
			 * "GROUP BY TRUNC(DATE_UPLOAD) " + "ORDER BY TRUNC(DATE_UPLOAD)";
			 */
            
            // TRUNC() reste dans le GROUP BY/SELECT pour regrouper par jour —
            // c'est de la présentation, pas du filtrage.
            // Si tu changes de DB : remplacer TRUNC(DATE_UPLOAD) par
            //   PostgreSQL : DATE_TRUNC('day', DATE_UPLOAD)
            //   MySQL      : DATE(DATE_UPLOAD)
            //   Standard   : CAST(DATE_UPLOAD AS DATE)
			/*
			 *   removed 07/06/26 
			 * String sql = "SELECT TRUNC(DATE_UPLOAD) AS JOUR, COUNT(1) AS CNT " + "FROM "
			 * + prefix + "TABLE_UPLOADS " + "WHERE DATE_UPLOAD >= ? " +
			 * "GROUP BY TRUNC(DATE_UPLOAD) " + "ORDER BY TRUNC(DATE_UPLOAD)";
			 */
            String sql =
                    "SELECT DATE_UPLOAD AS JOUR, COUNT(1) AS CNT " +
                    "FROM " + prefix + "TABLE_UPLOADS " +
                    "WHERE DATE_UPLOAD >= ? " +
                    "GROUP BY DATE_UPLOAD " +
                    "ORDER BY DATE_UPLOAD";
            
            LocalDate today   = LocalDate.now();
            LocalDate sevenDaysAgo = today.minusDays(6);

            long[] arr = new long[7];

            //LocalDate today = LocalDate.now();
            java.sql.Date dateStart = java.sql.Date.valueOf(sevenDaysAgo);
            
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, dateStart); // ete juste sql); 
                
            for (Map<String, Object> row : rows) {

                Object jourObj = row.get("JOUR");

				/*  removed 07/06/26 
				 * LocalDate jour = null;
				 * 
				 * if (jourObj instanceof java.sql.Timestamp) {
				 * 
				 * jour = ((java.sql.Timestamp) jourObj).toLocalDateTime().toLocalDate();
				 * 
				 * } else if (jourObj instanceof java.sql.Date) {
				 * 
				 * jour = ((java.sql.Date) jourObj).toLocalDate();
				 * 
				 * } else if (jourObj instanceof LocalDate) {
				 * 
				 * jour = (LocalDate) jourObj; }
				 * 
				 * if (jour == null) {
				 * 
				 * LOGGER.warn("Unexpected JOUR type: {}", jourObj != null ?
				 * jourObj.getClass().getName() : "null");
				 * 
				 * continue; }
				 */
                
                LocalDate jour = toLocalDate(jourObj);  // helper centralisé ci-dessous

                if (jour == null) {
                    LOGGER.warn("collectLast7Days — JOUR type inattendu : {}",
                        jourObj != null ? jourObj.getClass().getName() : "null");
                    continue;
                }

                long cnt = toLong(row.get("CNT"));

                // removed 07/06/26 long offset =   ChronoUnit.DAYS.between( today.minusDays(6),  jour);
                long offset = ChronoUnit.DAYS.between(sevenDaysAgo, jour);

                if (offset >= 0 && offset < 7) {
                    arr[(int) offset] = cnt;
                }
            }

            this.last7Days = arr;

        } catch (Exception e) {

            LOGGER.warn("collectLast7Days échoué", e);

            this.last7Days = new long[7];
        }
    }
    
    
    /**
     * Conversion centralisée et sécurisée : tous les types Oracle possibles
     * vers LocalDate, SANS passer par les constructeurs Calendar-based
     * qui appliquent la TZ de la JVM et peuvent décaler d'un jour.
     *
     * Oracle JDBC retourne TRUNC(DATE_UPLOAD) soit en java.sql.Date,
     * soit en java.sql.Timestamp selon le driver et la version.
     * On normalise les deux ici.
     */
    private LocalDate toLocalDate(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDate) {
            return (LocalDate) o;
        }
        if (o instanceof java.sql.Timestamp) {
            // toLocalDateTime() utilise le calendrier local du driver,
            // on convertit ensuite en date sans heure → pas de décalage TZ
            return ((java.sql.Timestamp) o).toLocalDateTime().toLocalDate();
        }
        if (o instanceof java.sql.Date) {
            // ATTENTION : java.sql.Date.toLocalDate() est safe depuis Java 8
            // car il convertit directement sans passer par Calendar.
            // C'est le cas qui déclenchait le décalage avec l'ancienne méthode.
            return ((java.sql.Date) o).toLocalDate();
        }
        // Fallback : convertir via toString "YYYY-MM-DD" si possible
        try {
            return LocalDate.parse(o.toString().substring(0, 10));
        } catch (Exception e) {
            LOGGER.warn("toLocalDate : impossible de parser '{}'", o);
            return null;
        }
    }
    
    
    private void collectLast7Days_old_wrong() {
        try {
            /*
             * Oracle : TRUNC(SYSDATE) - n = n jours avant aujourd'hui
             * On récupère les 7 derniers jours d'un coup.
             */
        	String prefix = prefix();

        	String sql =
        	    "SELECT TRUNC(DATE_UPLOAD) AS jour, COUNT(1) AS cnt " +
        	    "FROM " + prefix + "TABLE_UPLOADS " +
        	    "WHERE DATE_UPLOAD >= TRUNC(SYSDATE) - 6 " +
        	    "GROUP BY TRUNC(DATE_UPLOAD) " +
        	    "ORDER BY jour ASC";

            // Initialiser à 0
            long[] arr = new long[7];
            java.time.LocalDate today = java.time.LocalDate.now();

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
         // See everything returned
            LOGGER.info("Total rows fetched: {}", rows.size());
                       
            for (Map<String, Object> row : rows) {
                LOGGER.info("Row: {}", row);  // Prints all key-value pairs
            }
            for (Map<String, Object> row : rows) {
                Object jourObj = row.get("JOUR");
                Object cntObj=row.get("CNT");
                long   cnt     = toLong(row.get("CNT"));
                LOGGER.info("JOUR={}, CNT={}, CNT type={}", 
                        jourObj, 
                        cnt, 
                        cntObj != null ? cntObj.getClass().getSimpleName() : "null"
                    );
                if (jourObj instanceof java.sql.Date) {
                    //System.err.println("Jour Object Instance of sql date");
                	java.time.LocalDate jour = ((java.sql.Date) jourObj).toLocalDate();
                    long offset = java.time.temporal.ChronoUnit.DAYS.between(
                        today.minusDays(6), jour);
                    if (offset >= 0 && offset < 7) {
                        arr[(int) offset] = cnt;
                    }
                }else {
                	//System.err.println("jour object not instance ");
                	LOGGER.warn("Unexpected JOUR type: {}", 
                		    jourObj != null ? jourObj.getClass().getName() : "null");
                }
            }
            this.last7Days = arr;
        } catch (Exception e) {
            LOGGER.warn("collectLast7Days échoué : {}", e.getMessage());
            this.last7Days = new long[7];
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  CALCULS DÉRIVÉS
    // ─────────────────────────────────────────────────────────────────────

    private void computeRates() {
        long denom = this.totalValidated + this.totalRejected;
        this.validationRatePct = denom > 0
            ? Math.round((this.totalValidated * 1000.0 / denom)) / 10.0
            : 0.0;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  PARAMÈTRE DE SÉCURITÉ (on/off depuis la table parametre)
    // ─────────────────────────────────────────────────────────────────────

    private boolean isStatsEnabled() {
        try {
        	String prefix = prefix();
        	//System.err.println("is stat enabled prefix: "+prefix);
        	String v = jdbcTemplate.queryForObject(
        	    "SELECT valparametre FROM " + prefix + "parametre " +
        	    "WHERE idparametre = 'ENABLE_PUBLIC_STATS'",
        	    String.class
        	);
            return !"0".equals(v) && !"false".equalsIgnoreCase(v);
        } catch (Exception e) {
            // Paramètre absent → activé par défaut
        	//e.printStackTrace();
            LOGGER.info("ENABLE_PUBLIC_STATS absent → activé par défaut");
            return true;
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────────────────

    private long toLong(Object o) {
        if (o instanceof Number) return ((Number) o).longValue();
        
        return 0L;
    }

    private String toString(Object o) {
        return o != null ? o.toString() : "";
    }

    /**
     * Retourne les 7 valeurs du sparkline sous forme de chaîne JSON
     * pour le script JavaScript (ex : "[0,5,12,8,20,15,7]").
     * Aucune dépendance Jackson requise.
     */
    public String getLast7DaysJson() {
        long[] d = this.last7Days;
        if (d == null || d.length == 0) return "[0,0,0,0,0,0,0]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < d.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(d[i]);
        }
        sb.append("]");
        return sb.toString();
    }
    
    
    // ─────────────────────────────────────────────────────────────────────
    //  COLLECTE — Top 3 types de fichiers depuis TABLE_UPLOADS.FILETYPE
    //
    //  SOURCE : TABLE_UPLOADS.FILETYPE (mimetype réel du fichier)
    //  ex: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    //
    //  On mappe le mimetype vers une extension courte lisible pour l'UI.
    //  La barre de progression est relative au type le plus fréquent (=100%).
    // ─────────────────────────────────────────────────────────────────────
 
    private void collectTopFileTypes() {
        try {
        	String prefix = prefix();

        	String sql =
        	    "SELECT FILETYPE, COUNT(1) AS CNT " +
        	    "FROM " + prefix + "TABLE_UPLOADS " +
        	    "WHERE FILETYPE IS NOT NULL " +
        	   // add this for month  AND DATE_UPLOAD >= TRUNC(SYSDATE, 'MM')
        	    "GROUP BY FILETYPE " +
        	    "ORDER BY CNT DESC " +
        	    "FETCH FIRST 4 ROWS ONLY";
            /*
             * Oracle 12c+ : FETCH FIRST 5 ROWS ONLY
             * Oracle 11g  : utiliser ROWNUM <= 5 dans une sous-requête :
             *   SELECT * FROM (
             *     SELECT FILETYPE, COUNT(1) AS CNT FROM TABLE_UPLOADS
             *     WHERE FILETYPE IS NOT NULL GROUP BY FILETYPE ORDER BY CNT DESC
             *   ) WHERE ROWNUM <= 5
             */
 
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            if (rows.isEmpty()) {
                this.topFileTypes = Collections.emptyList();
                return;
            }
 
           // long maxCount = toLong(rows.get(0).get("CNT"));
            long maxCount= toLong(this.totalAllTime);
            if (maxCount == 0) maxCount = 1;
 
            List<Map<String, Object>> result = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                String mime  = toString(row.get("FILETYPE"));
                long   cnt   = toLong(row.get("CNT"));
                int    pct   = (int) Math.max(1, Math.min(100, (cnt * 100L) / maxCount));
 
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("ext",   mimeToExt(mime));
                entry.put("label", mimeToLabel(mime));
                entry.put("color", mimeToColor(mime));
                entry.put("cssColor", mimeToCSSColor(mime));
                entry.put("cssBg", mimeToBgColor(mime));
                entry.put("count", cnt);
                entry.put("pct",   pct);
                result.add(entry);
            }
            this.topFileTypes = Collections.unmodifiableList(result);
 
        } catch (Exception e) {
            LOGGER.warn("collectTopFileTypes : {}", e.getMessage());
            this.topFileTypes = Collections.emptyList();
        }
    }
    
    /** Couleur CSS de la barre (classe ou valeur inline) */
    private String mimeToBgColor(String mime) {
        if (mime == null) return "rgba(108,117,125,0.6)";
        if (mime.contains("spreadsheetml") || mime.contains("excel"))
            return "rgba(34,197,94,0.10)";
        if (mime.contains("pdf"))    return "rgba(239,68,68,0.10)";
        if (mime.contains("zip"))    return "rgba(59,130,246,0.10)";
        if (mime.contains("rar"))    return "rgba(59,130,246,0.10)";
        if (mime.contains("xml"))    return "rgba(225,205,94,0.10)";
        if (mime.contains("json"))   return "rgba(251,191,36,0.10)";
        if (mime.contains("word"))   return "rgba(59,130,246,0.10)";
        if (mime.contains("octet") || mime.contains("pcap"))
            return "rgba(6,182,212,0.10)";
        return "rgba(255,255,255,0.06)";
    }
    
    private String mimeToCSSColor(String mime) {
        if (mime == null) return "rgba(108,117,125,0.6)";
        if (mime.contains("spreadsheetml") || mime.contains("excel"))
            return "#22c55e";
        if (mime.contains("pdf"))    return "#f87171";
        if (mime.contains("zip"))    return "#60a5fa";
        if (mime.contains("rar"))    return "#60a5fa";
        if (mime.contains("xml"))    return "#e1cd5e";
        if (mime.contains("json"))   return "#fbbf24";
        if (mime.contains("word"))   return "#60a5fa";
        if (mime.contains("octet") || mime.contains("pcap"))
            return "#22d3ee";
        return "rgba(255,255,255,0.45)";
    }


 
    // ─────────────────────────────────────────────────────────────────────
    //  MAPPAGE MIME → EXTENSION COURTE
    // ─────────────────────────────────────────────────────────────────────
 
    private String mimeToExt(String mime) {
        if (mime == null) return "???";
        if (mime.contains("spreadsheetml"))          return "XLSX";
        if (mime.contains("excel"))                  return "XLS";
        if (mime.contains("pdf"))                    return "PDF";
        if (mime.contains("zip"))                    return "ZIP";
        if (mime.contains("rar"))                    return "RAR";
        if (mime.contains("xml"))                    return "XML";
        if (mime.contains("json"))                   return "JSON";
        if (mime.contains("wordprocessingml"))        return "DOCX";
        if (mime.contains("msword"))                 return "DOC";
        if (mime.contains("presentationml"))          return "PPTX";
        if (mime.contains("powerpoint"))             return "PPT";
        if (mime.contains("octet-stream"))           return "DMP";
        if (mime.contains("pcap") || mime.contains("tcpdump")) return "DMP";
        return mime.contains("/") ? mime.substring(mime.lastIndexOf('/') + 1).toUpperCase() : "???";
    }
 
    private String mimeToLabel(String mime) {
        if (mime == null) return "Autre";
        if (mime.contains("spreadsheetml") || mime.contains("excel")) return "Fichier Excel";
        if (mime.contains("pdf"))           return "Document PDF";
        if (mime.contains("zip"))           return "Archive ZIP";
        if (mime.contains("rar"))           return "Archive RAR";
        if (mime.contains("xml"))           return "Fichier XML";
        if (mime.contains("json"))          return "Format JSON";
        if (mime.contains("wordprocessingml") || mime.contains("msword")) return "Document Word";
        if (mime.contains("octet-stream") || mime.contains("pcap")) return "Dump Oracle";
        return "Autre";
    }
 
    /** Couleur CSS de la barre (classe ou valeur inline) */
    private String mimeToColor(String mime) {
        if (mime == null) return "rgba(108,117,125,0.6)";
        if (mime.contains("spreadsheetml") || mime.contains("excel"))
            return "linear-gradient(90deg,#22c55e,#4ade80)";
        if (mime.contains("pdf"))    return "linear-gradient(90deg,#ef4444,#f87171)";
        if (mime.contains("zip"))    return "linear-gradient(90deg,#3b82f6,#60a5fa)";
        if (mime.contains("rar"))    return "linear-gradient(90deg,#8b5cf6,#a78bfa)";
        if (mime.contains("xml"))    return "linear-gradient(90deg,#0891b2,#22d3ee)";
        if (mime.contains("json"))   return "linear-gradient(90deg,#f59e0b,#fbbf24)";
        if (mime.contains("word"))   return "linear-gradient(90deg,#2563eb,#60a5fa)";
        if (mime.contains("octet") || mime.contains("pcap"))
            return "linear-gradient(90deg,#e1cd5e,#fff8dc)";
        return "linear-gradient(90deg,rgba(255,255,255,0.4),rgba(255,255,255,0.2))";
    }

    
    
    private java.util.Set<String> getExcludedCodeNums() {

        String excludeRaw = paramCache.get("ORGANISME_NOT");

        java.util.Set<String> excluded = new java.util.HashSet<>();

        if (excludeRaw != null && !excludeRaw.trim().isEmpty()) {

            String[] parts = excludeRaw.trim().split("[;,\\s]+");

            for (String p : parts) {

                String trimmed = p.trim();

                if (!trimmed.isEmpty()) {
                    excluded.add(trimmed);
                }
            }
        }

        return excluded;
    }
    
    private String buildExcludedCodeNumClause(java.util.Set<String> excludedCodeNums) {

        if (excludedCodeNums == null || excludedCodeNums.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder(" AND code_num NOT IN (");

        boolean first = true;

        for (String codeNum : excludedCodeNums) {

            if (!first) {
                sb.append(",");
            }

            // sécurité minimale
            String safe = codeNum.replaceAll("[^a-zA-Z0-9]", "");

            sb.append("'").append(safe).append("'");

            first = false;
        }

        sb.append(")");

        return sb.toString();
    }
    

    // ─────────────────────────────────────────────────────────────────────
    //  GETTERS (tous volatile → thread-safe en lecture)
    // ─────────────────────────────────────────────────────────────────────

    public long getBanksConnected()     { return banksConnected;  }
    public long getFilesThisMonth()     { return filesThisMonth;  }
    public long getFilesValidated()     { return filesValidated;  }
    public long getFilesRejected()      { return filesRejected;   }
    public long getFilesPending()       { return filesPending;    }
    public long getFilesUploaded()      { return filesUploaded;   }

    public long getTotalAllTime()       { return totalAllTime;    }
    public long getTotalValidated()     { return totalValidated;  }
    public long getTotalRejected()      { return totalRejected;   }

    public long getFilesToday()         { return filesToday;      }
    public long getValidatedToday()     { return validatedToday;  }
    public long getRejectedToday()      { return rejectedToday;   }

    public double getValidationRatePct(){ return validationRatePct; }

	public List<Map<String, Object>> getTopFileTypes() {
		return topFileTypes;
	}

	// Ajoutez le getter
	public List<String> getBankAbbreviations() {
	    return bankAbbreviations;
	}
}
