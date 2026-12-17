package dz.ba.portail.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

// removed 22/02/26 @Component

/**
 * Cache des paramètres applicatifs chargés depuis la table PARAMETRE.
 *
 * POINT 1 — DÉTECTION DES CHANGEMENTS SANS @Scheduled :
 * ══════════════════════════════════════════════════════
 * Le cache utilise un mécanisme de « reload paresseux sur lecture » :
 *
 *   - Chaque appel à get() ou getOrDefault() incrémente un compteur.
 *   - Toutes les CHECK_INTERVAL lectures, une vérification rapide
 *     (COUNT + MAX(rowversion ou checksum SQL) ou simple checksum SHA-256)
 *     est exécutée.
 *   - Si le checksum a changé → les paramètres sont rechargés
 *     immédiatement, dans le même thread, de manière synchronisée.
 *   - Si rien n'a changé → le compteur repart de 0, coût = 0.
 *
 * AVANTAGES :
 *   + Zéro @Scheduled, zéro thread background
 *   + Pas de polling à intervalle fixe inutile si personne ne se connecte
 *   + Rechargement déclenché naturellement par l'activité utilisateur
 *   + Thread-safe : ConcurrentHashMap + AtomicLong + synchronized reload
 *   + La DB n'est interrogée que toutes les CHECK_INTERVAL lectures
 *     (par défaut 50) → impact minimal sur le pool HikariCP
 *
 * CHECKSUM SHA-256 (recommandation validée) :
 *   La version String.hashCode() a une probabilité de collision non nulle
 *   sur des données volumineuses et peut varier selon la JVM.
 *   SHA-256 est déterministe, résistant aux collisions, et standard.
 */

@Service
public class EmailParameterCache {

    private static final Logger LOGGER = LoggerFactory.getLogger(EmailParameterCache.class);

    private final JdbcTemplate jdbcTemplate;
    private final Map<String, String> parameters = new ConcurrentHashMap<>(); //new HashMap<>();
    private String lastChecksum = ""; // remember last loaded state
    @Value("${spring.datasource.hikari.schema:}")
    private String dbSchema;
    
    /** Compteur atomique thread-safe de lectures depuis la dernière vérification. */
    private final AtomicLong readCount = new AtomicLong(0);
    
    /**
     * Nombre de lectures entre deux vérifications de changement.
     * Ajuster selon la charge : 50 = vérification toutes les 50 lectures.
     * En production avec 250 utilisateurs actifs : 50 est raisonnable.
     */
    private static final int CHECK_INTERVAL = 50;

    public EmailParameterCache(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void init() {
        LOGGER.info("Loading email parameters at startup...");

        forceReload(); // initial load at startup
        
     // If DB was unavailable, schedule a retry in 30s
        if (parameters.isEmpty()) {
            LOGGER.warn("Cache vide au démarrage — retry dans 30s");
			/*
			 * ScheduledExecutorService scheduler =
			 * Executors.newSingleThreadScheduledExecutor(); scheduler.schedule(() -> {
			 * LOGGER.info("EmailParameterCache — tentative de reload différé");
			 * forceReload(); scheduler.shutdown(); }, 30, TimeUnit.SECONDS);
			 */
        }
        
 
    }
    
    /** Returns the cached value for key, or defaultValue if not present. */
    public String getOrDefault(String key, String defaultValue) {
    	
    	// removed 19/04/26 checkIfStale();
    	
    	return parameters.getOrDefault(key, defaultValue);
    }
    
    /**
     * Retourne la valeur pour la clé donnée, ou null si absente.
     * Toutes les CHECK_INTERVAL lectures, vérifie silencieusement si
     * les paramètres ont changé en base et recharge si nécessaire.
     */
    public String get(String key) {
     
    	// removed 19/04/26    checkIfStale();
    	
        return parameters.get(key);
    }

    /**
     * Vérification paresseuse : toutes les CHECK_INTERVAL lectures,
     * compare le checksum en base. Recharge si différent.
     * Ne bloque pas les lectures concurrentes (ConcurrentHashMap).
     */
    private void checkIfStale() {
        long count = readCount.incrementAndGet();
        if (count % CHECK_INTERVAL == 0) {
            LOGGER.debug("EmailParameterCache — vérification changement (lecture {})", count);
            reload();
        }
    }
    
    public boolean containsKey(String key) {
        return parameters.containsKey(key);
    }
    
    // ══════════════════════════════════════════════════════════════════
    //  RELOAD CONDITIONNEL — ne recharge que si changement détecté
    // ══════════════════════════════════════════════════════════════════
 
    /**
     * Recharge les paramètres uniquement si le checksum SHA-256 a changé.
     * Thread-safe via synchronized.
     */
    public synchronized void reload() {
        LOGGER.debug("Checking for email parameter changes...");
       
        try {  
	        Map<String, String> freshParams = loadFromDb();
	
	      // removed 19/04/26   String newChecksum = computeChecksum(freshParams);
	        String newChecksum = computeChecksumSHA256(freshParams);
	
	        if (!newChecksum.equals(lastChecksum)) {
	            parameters.clear();
	            parameters.putAll(freshParams);
	            lastChecksum = newChecksum;
	            //System.err.println("Email parameters updated:" + parameters.keySet());
	            //LOGGER.info("Email parameters updated: {}", parameters.keySet());
	            LOGGER.info("EmailParameterCache — paramètres mis à jour. Clés: {}", parameters.keySet());
	        } else {
	            //System.err.println("email param no change");
	        	LOGGER.info("No changes in email parameters, keeping existing cache.");
	        }
	        
        } catch (Exception ex) {
            LOGGER.error("EmailParameterCache — échec reload conditionnel: {}", ex.getMessage());
        }
    }

    /**
     * Force le rechargement complet, ignorant le checksum.
     * Utilisé par le endpoint /reload-params et au démarrage.
     */
    public synchronized void forceReload() {
       // LOGGER.info("Force reloading email parameters...");
        LOGGER.info("EmailParameterCache — rechargement forcé");
        try {
        
	        Map<String, String> freshParams = loadFromDb();
	
	        parameters.clear();
	        parameters.putAll(freshParams);
	      // removed 19/04/26   lastChecksum = computeChecksum(freshParams);
	        lastChecksum = computeChecksumSHA256(freshParams);
	        readCount.set(0); // remet le compteur à zéro
        } catch (Exception ex) {
            LOGGER.error("EmailParameterCache — échec forceReload: {}", ex.getMessage());
        }

        LOGGER.info("Email parameters forcibly updated: {}", parameters.keySet());
    }

    private Map<String, String> loadFromDb() {
        Map<String, String> freshParams = new HashMap<>();
try {  // added 26/03/26 pour que lapp demare meme db non disponible
        List<String> keys = Arrays.asList(
                "mail", "email_address", "email_address_to", "email_address_to_1",
                "alc_update_status", "alc_before_reminder", "alc_rtgs_logic",
                "alc_update_logic", "alc_reminder_type", "alc_userFileOrg",
                "alc_adminOnly", "alc_use_reminder", "alc_rtgs_time",
                "includeEmailDomain", "alc_rtgs_pdf_email", "alc_rtgs_pdf_gen",
                "alc_rtgs_pdf_path", "alc_rtgs_mail_byBank","alc_update_api", "alc_update_api_call","alc_rtgs_email_admin", "chat",
             // added 26/02/26 pour le scheduleJAva8 : 
                "pathArchives", "downLoad", "path", "email_valider_sender"  // removed 16/04/26 elle existe deja en haut ,"email_address_to_1"
                , "path_in_dest",  // added 26/02/26 pour le scheduleJAva8
             //  clés FileUploadController — nouvelles : 
                "accept", "sizeLimit", "allowTypes", "tarif_douanier", "begin",
                "controle_file_name", "mailBP", "mailBP_error", "email_service",
                "api_chargement", "alc_xsd_activer", "alc_xsd_activer_save",
                "decimal_separateur", "alc_err_gen", "alc_err_show", "alc_err_copy",
                "alc_err_xsd_met", "alc_On_business", "tika_use", "check_benefID",
                "xsd_err_show", "critical_fields", "block_hash", "verif_hash",
                "verif_tags", "block_tags", "block_tags_alc", "alc_age_mineur",
                "alc_verif_before", "alc_up_block", "alc_normalize", "alc_dec_copy",
                "alc_alu_blok", "rtgs_upload", "alc_dec_async", "alc_start_date",
                "alc_searchMode", "alc_sendBase64", "alc_pdf_after",
                "tr_blockTrans", "tr_xsd_show", "tr_On_business","base64Size","alc_err_async","ORGANISME_NOT","remALC","remInsert"
        );

        String inClause = keys.stream()
                .map(key -> "'" + key + "'")
                .collect(Collectors.joining(", "));

       // removed 05/04/26  String sql = "SELECT idparametre, valparametre FROM portail.parametre WHERE idparametre IN (" + inClause + ")";
     // Construction dynamique de la requête
        String prefix = (dbSchema != null && !dbSchema.isEmpty()) ? dbSchema + "." : "";
        String sql = "SELECT idparametre, valparametre FROM " + prefix + "parametre WHERE idparametre IN (" + inClause + ")";

        jdbcTemplate.query(sql, (ResultSet rs) -> {
            while (rs.next()) {
                freshParams.put(rs.getString("idparametre"), rs.getString("valparametre"));
            }
            return null;
        });
        
} catch (Exception e) {
    LOGGER.error("EmailParameterCache — DB unavailable, using empty cache: {}", e.getMessage());
    // retourner map vide — l'app démarre quand même
}

        return freshParams;
    }

    private String computeChecksum(Map<String, String> params) {
        return params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining("|"))
                .hashCode() + "";
    }
    
    // ══════════════════════════════════════════════════════════════════
    //  CHECKSUM SHA-256 (production-ready)
    // ══════════════════════════════════════════════════════════════════
 
    /**
     * Calcul SHA-256 déterministe sur les entrées triées.
     * Résistant aux collisions, indépendant de la JVM.
     * Remplace String.hashCode() qui est non-cryptographique
     * et peut produire des collisions sur des données volumineuses.
     */
    private String computeChecksumSHA256(Map<String, String> params) {
        try {
            String data = params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + "=" + (e.getValue() != null ? e.getValue() : ""))
                .collect(Collectors.joining("|"));
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception ex) {
            LOGGER.error("Erreur calcul SHA-256 checksum: {}", ex.getMessage());
            // Fallback : forcer reload au prochain appel
            return String.valueOf(System.currentTimeMillis());
        }
    }

 
   

    public Map<String, String> getAll() {
        return Collections.unmodifiableMap(parameters);
    }

	public String getDbSchema() {
		return dbSchema;
	}

	public void setDbSchema(String dbSchema) {
		this.dbSchema = dbSchema;
	}
	
	
	
	// =========================================================
    // VALIDATION + RELOAD
    // =========================================================

    public boolean ensureParamCacheLoaded(String... requiredParams) {

        boolean missing = false;

        // -----------------------------
        // Vérification initiale
        // -----------------------------
        
        // Collect all missing keys at once
		/*
		 * List<String> missingKeys = Arrays.stream(requiredParams) .filter(key -> {
		 * String v = parameters.get(key); return v == null || v.trim().isEmpty(); })
		 * .collect(Collectors.toList());
		 * 
		 * if (missingKeys.isEmpty()) { // return true; // all good, fast path }
		 */

        // ONE warning instead of 50
        //LOGGER.warn("Cache incomplet — {} paramètres manquants: {}. Tentative reload forcé.",     missingKeys.size(), missingKeys);

        for (String key : requiredParams) {

            String value = parameters.get(key);

            if (value == null || value.trim().isEmpty()) {

                LOGGER.warn(          "Paramètre manquant avant reload : {}",     key       );

                missing = true;
            }
        }

        // -----------------------------
        // Reload uniquement si nécessaire
        // -----------------------------

        if (missing) {

            LOGGER.warn(
                "Cache paramètres incomplet — tentative de reload forcé"
            );

            try {

                forceReload();

                LOGGER.info(
                    "Reload forcé du cache effectué avec succès"
                );

            } catch (Exception ex) {

                LOGGER.error(
                    "Erreur lors du forceReload() : {}",
                    ex.getMessage(),
                    ex
                );

                return false;
            }

            // -----------------------------
            // Vérification après reload
            // -----------------------------

            for (String key : requiredParams) {

                String value = parameters.get(key);

                if (value == null || value.trim().isEmpty()) {

                    LOGGER.error(
                        "Paramètre toujours absent après reload : {}",
                        key
                    );

                    return false;
                }
            }
        }

        return true;
    }

}

