package dz.ba.portail.service;



import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.UserFullData;
//import dz.ba.portail.repo.FileDownloadRepo;
import dz.ba.portail.repo.UserRepo;
import dz.ba.portail.util.UserSessionData;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;

/**
 * Service responsible for loading ALL data needed by SessionMB in a single
 * short-lived read-only transaction.
 *
 * ROOT CAUSE FIX:
 * Previously SessionMB.init() called oService, uService, and fdService
 * independently — each call acquired its own connection from HikariCP.
 * Under concurrent logins that drained the pool.
 *
 * Now ONE @Transactional(readOnly = true) boundary wraps all three calls.
 * Spring/Hibernate reuses the same connection for every repository call
 * inside this method, and the connection is returned to the pool the
 * instant this method returns.
 *
 * NOTE: This service is annotated ONLY with @Service.
 *       Do NOT add @SessionScope, @ViewScoped, or @RequestScope here.
 *       It must be a plain singleton so that Spring manages its own
 *       transaction proxy correctly.
 */

/**
 * RÉPONSE AU POINT 2 — POURQUOI PAS UNE SEULE REQUÊTE ?
 * ══════════════════════════════════════════════════════════════════════
 *
 * RÈGLE FONDAMENTALE Oracle :
 *   Si une table référencée dans un SQL n'existe PAS, Oracle lève
 *   ORA-00942 à la COMPILATION du statement — AVANT l'exécution.
 *   Un try-catch autour de jdbcTemplate.query() ne protège pas d'une
 *   table manquante dans la même requête : le parser Oracle échoue
 *   sur le texte SQL, et Spring lève BadSqlGrammarException (wrapping
 *   ORA-00942) immédiatement, avant même d'envoyer des paramètres.
 *
 * CAS CONCRET :
 *   CNT_ORG  → ORG_DOWNFILE  existe en prod  → toujours OK
 *   CNT_USER → USER_DOWNFILE peut ne pas exister encore
 *
 *   Une seule requête avec les deux sous-requêtes inlinées ferait :
 *     - Oracle reçoit le SQL complet.
 *     - Oracle parse et résout TOUS les noms de tables.
 *     - Si USER_DOWNFILE est absente → ORA-00942 sur tout le statement.
 *     - La requête User+Organisme+Direction échoue aussi → null retourné.
 *     → L'utilisateur ne peut plus se connecter. ❌
 *
 * SOLUTION CORRECTE = 2 SQL isolés :
 *   SQL 1 (critique, jamais en échec attendu) : User + Org + Direction
 *   SQL 2a (prod existant)                   : COUNT par organisme
 *   SQL 2b (try-catch dédié, table optionnelle) : COUNT par user
 *
 * COROLLAIRE :
 *   Dès que la DDL CREATE TABLE USER_DOWNFILE sera exécutée en prod,
 *   safeCountUser() fonctionnera automatiquement sans aucune
 *   modification de code. Zéro redéploiement nécessaire.
 *
 * QUAND UNE SEULE REQUÊTE SERAIT POSSIBLE ?
 *   Si les deux tables sont garanties présentes (après la migration DDL),
 *   on pourrait écrire :
 *
 *     SELECT ...,
 *       (SELECT COUNT(*) FROM ORG_DOWNFILE od JOIN DOWNLOAD_FILE df ...) AS CNT_ORG,
 *       (SELECT COUNT(*) FROM USER_DOWNFILE ud JOIN DOWNLOAD_FILE df ...) AS CNT_USER
 *     FROM USERS u INNER JOIN ORGANISME o ... LEFT JOIN DIRECTION d ...
 *     WHERE u.USERNAME = ? AND u.STATUS = 'ACTIVER'
 *
 *   C'est 1 aller-retour DB au lieu de 3. Gain mesurable sur VPN.
 *   La méthode singleQueryWhenBothTablesExist() ci-dessous est prête
 *   pour quand la table USER_DOWNFILE sera créée en prod.
 * ══════════════════════════════════════════════════════════════════════
 */

@Service
// *** NO @SessionScope / @ViewScoped / @RequestScope — plain singleton ***
public class UserSessionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserSessionService.class);

  // removed 24/02/26  @Autowired     private OrganismeService oService;

  //  @Autowired   private FileDownloadService fdService;

    // @Autowired     private UserSercvice uService;
    
    private final UserRepo userRepository;
    private final FileDownloadService fileDownloadService;
    private final JdbcTemplate jdbcTemplate;

    public UserSessionService(UserRepo userRepository,	FileDownloadService fileDownloadService, JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.fileDownloadService = fileDownloadService;
        this.jdbcTemplate=jdbcTemplate;
    }
    
    /** Schéma Oracle — ex: "portail". Vide si non défini. */
    @Value("${spring.datasource.hikari.schema:}")
    private String dbSchema;
    
    /**
     * Charge les données de session en 2 requêtes SQL JdbcTemplate.
     *
     * ARCHITECTURE :
     * ──────────────────────────────────────────────────────────────────────
     *  SQL 1  : User + Organisme + Direction  (scalaires, zéro entité JPA)
     *  SQL 2a : COUNT download files par ORGANISME  (table prod existante)
     *  SQL 2b : COUNT download files par USER       (nouvelle feature)
     *           ↳ try-catch isolé : si la table USER_DOWNFILE n'existe pas
     *             encore → retourne 0 proprement, aucune exception remontée.
     *
     *  Les deux compteurs sont stockés SÉPARÉMENT dans UserSessionData.
     *  La logique d'affichage reste dans SessionMB / la vue.
     * ──────────────────────────────────────────────────────────────────────
     */
   
 // ══════════════════════════════════════════════════════════════════
    //  MÉTHODE EN PRODUCTION : 2 SQL séparés (USER_DOWNFILE optionnelle)
    // ═
    @Transactional(readOnly = true) // added 05/05/26
        public UserSessionData loadSessionData(String username) {
            if (username == null || username.trim().isEmpty()) {
                //System.err.println("loadsession user null");
            	LOGGER.info("loadSessionData : username null/vide.");
                return null;
            }
            String p = prefix();
     //System.err.println("user session prefix: :"+p);
            String sql =
                "SELECT u.IDUSERS, u.USERNAME, u.USERUPLOAD, u.EMAIL1, " +
                "       o.IDORGANISME, o.CODE_NUM, o.ORGANISME_ABREVIATION, " +
                "       o.IMAGE_SMALL, o.IMAGE_LARGE, " +
                "       d.IDDIRECTION, d.DIRECTIONNAME " +
                "FROM   " + p + "USERS u " +
                "INNER JOIN " + p + "ORGANISME o ON o.CODE_NUM = u.CODE_ORGANISME " +
                "LEFT  JOIN " + p + "DIRECTION  d ON d.IDDIRECTION = u.ID_DIRECTION " +
                "WHERE  u.USERNAME = ? AND u.STATUS = 'ACTIVER'";
     
            try {
                List<UserSessionData> rows = jdbcTemplate.query(
                    sql, new Object[]{username}, (rs, n) -> mapUserRow(rs));
     
                if (rows.isEmpty()) {
                    //System.err.println("load session row is empty");
                	LOGGER.info("loadSessionData : aucun utilisateur actif [{}].", username);
                    return null;
                }
               // System.err.println("load session row is not");
                UserSessionData data = rows.get(0);
     
                int cntOrg  = safeCountOrg(data.getCode_organisme(), p);
                //System.err.println("after count org: "+cntOrg);
                int cntUser = safeCountUser(data.getIdUser(), p);
                //System.err.println("after count user : "+cntUser);
     
                data.setNbrFileToDown    (cntOrg);
                data.setNbrFileToDownUser(cntUser);
     
                LOGGER.info("Session OK user=[{}] org=[{}] cntOrg={} cntUser={}",
                            username, data.getCode_organisme(), cntOrg, cntUser);
                return data;
     
            } catch (Exception ex) {
                //System.err.println("error in user session");
            	//ex.printStackTrace();
                
            	LOGGER.info("loadSessionData ERREUR user=[{}] : {}", username, ex.getMessage(), ex);
                return null;
            }
        }
     
        private UserSessionData mapUserRow(ResultSet rs) throws SQLException {
            UserSessionData d = new UserSessionData();
    // System.err.println("in mapUser row");
            Object idObj = rs.getObject("IDUSERS");
            //System.err.println("in map user row object: "+idObj);
            d.setIdUser(idObj != null ? ((Number) idObj).longValue() : null);
     
            d.setCurrentUser    (str(rs,"USERNAME"));
            d.setPassDefault    (str(rs,"USERUPLOAD"));
            d.setEmailUser      (str(rs,"EMAIL1"));
            d.setId_organisme   (str(rs,"IDORGANISME"));
            d.setCode_organisme (str(rs,"CODE_NUM"));
            d.setOrg_abreviation(str(rs,"ORGANISME_ABREVIATION"));
            d.setImage_small    (str(rs,"IMAGE_SMALL"));
            d.setImage_large    (str(rs,"IMAGE_LARGE"));
     
            String dirId  = str(rs,"IDDIRECTION");
            String dirName= str(rs,"DIRECTIONNAME");
            String orgAbr = d.getOrg_abreviation();
     
            if (dirId != null && !dirId.trim().isEmpty()) {
                d.setUserDirectionId(dirId);
                d.setUserDirection(dirName != null ? dirName : orgAbr);
            } else {
                d.setUserDirectionId(orgAbr != null ? orgAbr : "");
                d.setUserDirection  (orgAbr != null ? orgAbr : "");
            }
            return d;
        }
     
        /** COUNT par organisme — table prod toujours présente. */
        private int safeCountOrg(String codeOrg, String p) {
            if (codeOrg == null || codeOrg.trim().isEmpty()) {
            	//System.err.println("safecount org null ou empty");
            	return 0;
            }
            try {
                String sql =
                    "SELECT COUNT(df.ID_FILE_DOWNLOAD) " +
                    "FROM   " + p + "ORG_DOWNFILE od " +
                    "INNER JOIN " + p + "DOWNLOAD_FILE df ON df.ID_FILE_DOWNLOAD = od.FK_DOWNFILE " +
                    "WHERE  od.FK_ORG = ? AND df.STATUS_FILE_DOWNLOAD = 'ACTIVER'";
                Integer c = jdbcTemplate.queryForObject(sql, new Object[]{codeOrg}, Integer.class);
                return c != null ? c : 0;
            } catch (Exception ex) {
                //ex.printStackTrace();
            	LOGGER.info("safeCountOrg ERREUR org=[{}] : {}", codeOrg, ex.getMessage());
                return 0;
            }
        }
        
        
        // ══════════════════════════════════════════════════════════════════
        //  MÉTHODE PRÊTE POUR APRÈS LA MIGRATION DDL : 1 SEUL SQL
        //  À activer quand CREATE TABLE USER_DOWNFILE aura été exécuté en prod.
        //  Remplacer simplement l'appel loadSessionData() par celui-ci.
        // ══════════════════════════════════════════════════════════════════
        @Transactional(readOnly = true) // added 05/05/26
        public UserSessionData loadSessionDataSingleQuery(String username) {
            if (username == null || username.trim().isEmpty()) {
                LOGGER.error("loadSessionDataSingleQuery : username null/vide.");
                return null;
            }
            String p = prefix();

            // UNE SEULE REQUÊTE : User + Org + Dir + CNT_ORG + CNT_USER
            // Valide uniquement si USER_DOWNFILE existe dans le schéma.
            String sql =
                "SELECT u.IDUSERS, u.USERNAME, u.USERUPLOAD, u.EMAIL, " +
                "       o.IDORGANISME, o.CODE_NUM, o.ORGANISME_ABREVIATION, " +
                "       o.IMAGE_SMALL, o.IMAGE_LARGE, " +
                "       d.IDDIRECTION, d.DIRECTIONNAME, " +
                // Sous-requête corrélée COUNT par organisme
                "       (SELECT COUNT(df1.ID_FILE_DOWNLOAD) " +
                "          FROM " + p + "ORG_DOWNFILE od1 " +
                "          INNER JOIN " + p + "DOWNLOAD_FILE df1 ON df1.ID_FILE_DOWNLOAD = od1.FK_DOWNFILE " +
                "          WHERE od1.FK_ORG = o.CODE_NUM " +
                "            AND df1.STATUS_FILE_DOWNLOAD = 'ACTIVER') AS CNT_ORG, " +
                // Sous-requête corrélée COUNT par user (table doit exister)
                "       (SELECT COUNT(df2.ID_FILE_DOWNLOAD) " +
                "          FROM " + p + "USER_DOWNFILE ud2 " +
                "          INNER JOIN " + p + "DOWNLOAD_FILE df2 ON df2.ID_FILE_DOWNLOAD = ud2.FK_DOWNFILE " +
                "          WHERE ud2.FK_USER = u.IDUSERS " +
                "            AND df2.STATUS_FILE_DOWNLOAD = 'ACTIVER') AS CNT_USER " +
                "FROM   " + p + "USERS u " +
                "INNER JOIN " + p + "ORGANISME o ON o.CODE_NUM = u.CODE_ORGANISME " +
                "LEFT  JOIN " + p + "DIRECTION  d ON d.IDDIRECTION = u.ID_DIRECTION " +
                "WHERE  u.USERNAME = ? AND u.STATUS = 'ACTIVER'";

            try {
                List<UserSessionData> rows = jdbcTemplate.query(
                    sql, new Object[]{username}, (rs, n) -> {
                        UserSessionData d = mapUserRow(rs);
                        d.setNbrFileToDown    (safeInt(rs, "CNT_ORG"));
                        d.setNbrFileToDownUser(safeInt(rs, "CNT_USER"));
                        return d;
                    });

                if (rows.isEmpty()) {
                    LOGGER.warn("loadSessionDataSingleQuery : aucun utilisateur actif [{}].", username);
                    return null;
                }
                UserSessionData data = rows.get(0);
                LOGGER.info("Session (1 SQL) OK user=[{}] org=[{}] cntOrg={} cntUser={}",
                            username, data.getCode_organisme(),
                            data.getNbrFileToDown(), data.getNbrFileToDownUser());
                return data;

            } catch (Exception ex) {
                LOGGER.error("loadSessionDataSingleQuery ERREUR user=[{}] : {}", username, ex.getMessage(), ex);
                return null;
            }
        }
        
        private int safeInt(ResultSet rs, String col) throws SQLException {
            int v = rs.getInt(col); return rs.wasNull() ? 0 : v;
        }
     
        /**
         * COUNT par user — table USER_DOWNFILE peut ne pas exister encore.
         * ORA-00942 (table inconnue) est traité en WARN, retourne 0.
         * Dès que la DDL est exécutée, cette requête fonctionnera automatiquement.
         */
        private int safeCountUser(Long idUser, String p) {
            if (idUser == null) {
            	//System.err.println("safecount user id user null");
            	return 0;
            }
            try {
                String sql =
                    "SELECT COUNT(df.ID_FILE_DOWNLOAD) " +
                    "FROM   " + p + "USER_DOWNFILE ud " +
                    "INNER JOIN " + p + "DOWNLOAD_FILE df ON df.ID_FILE_DOWNLOAD = ud.FK_DOWNFILE " +
                    "WHERE  ud.FK_USER = ? AND df.STATUS_FILE_DOWNLOAD = 'ACTIVER'";
                Integer c = jdbcTemplate.queryForObject(sql, new Object[]{idUser}, Integer.class);
                return c != null ? c : 0;
            } catch (Exception ex) {
                // ORA-00942 = table USER_DOWNFILE absente (avant création DDL) — cas normal
            	//System.err.println("exception safe count user");
            	//ex.printStackTrace();
                LOGGER.info("safeCountUser : USER_DOWNFILE absente ou erreur (idUser={}) : {}",
                            idUser, ex.getMessage());
                return 0;
            }
        }
     
        private String str(ResultSet rs, String col) throws SQLException {
            String v = rs.getString(col);
            return rs.wasNull() ? null : v;
        }
     
        private String prefix() {
            return (dbSchema != null && !dbSchema.trim().isEmpty())
                   ? dbSchema.trim() + "." : "";
        }
 
    // ══════════════════════════════════════════════════════════════════
    //  Méthode conservée pour compatibilité (non utilisée activement)
    // ══════════════════════════════════════════════════════════════════
 
    /**
     * @deprecated Remplacée par {@link #loadSessionData(String)}.
     *             Conservée pour éviter des erreurs de compilation si référencée ailleurs.
     */
	/*
	 * @Deprecated public dz.ba.portail.model.UserFullData loadFullUserData(String
	 * username) { LOGGER.
	 * warn("loadFullUserData est dépréciée — utiliser loadSessionData à la place."
	 * ); return new dz.ba.portail.model.UserFullData(); }
	 */
    
    
    @Transactional(readOnly = true)
    public UserSessionData loadSessionData_last_old_multipeCalls_DB(String username) {

        //User user = userRepository.findActiveUserWithOrganisme(username, Status.ACTIVER);
    	 User user = userRepository.findUserForSession(username, Status.ACTIVER);

         if (user == null) {
             return null;
         }
      
         Organisme o = user.getOrganisme();

         String userDirection;
         String userDirectionId;

         if (user.getIdDirection() == null) {
             userDirection = o.getOrganismeAbreviation();
             userDirectionId=o.getOrganismeAbreviation();
         } else {
             userDirection = user.getIdDirection().getDirectionname();
             userDirectionId=user.getIdDirection().getIddirection();
         }

         int nbrFileToDown = fileDownloadService.countDownloadFiles( o.getCodeNum(),   Status.ACTIVER    );
       
        UserSessionData data = new UserSessionData();
//System.err.println("user session service: "+user.getUsername());
        data.setCurrentUser(user.getUsername());
        data.setPassDefault(user.getUserupload());
        data.setEmailUser(user.getEmail());
        data.setImage_small(o.getImage_small());
        data.setImage_large(o.getImage_large());
        data.setId_organisme(o.getIdorganisme());
        data.setCode_organisme(o.getCodeNum());
        data.setOrg_abreviation(o.getOrganismeAbreviation());
        data.setUserDirection(userDirection);
        data.setNbrFileToDown(nbrFileToDown);
        data.setUserDirectionId(userDirectionId);


        // === USER ===
		/*
		 * data.setCurrentUser(user.getUsername()); data.setEmailUser(user.getEmail());
		 * data.setUserDirection(user.getDirection());
		 * data.setPassDefault(user.getPassDefault()); data.setChat(user.getChat());
		 */

        // === ORGANISME ===
		/*
		 * data.setIdOrganisme(String.valueOf(user.getOrganisme().getIdorganisme()));
		 * data.setCodeOrganisme(user.getOrganisme().getCodeNum());
		 * data.setOrgAbreviation(user.getOrganisme().getOrganismeAbreviation());
		 * data.setLoca(user.getOrganisme().getLocalisation());
		 * data.setImageSmall(user.getOrganisme().getImage_small());
		 * data.setImageLarge(user.getOrganisme().getImage_large());
		 */

        // === COUNT DOWNLOAD FILES (ULTRA IMPORTANT) ===
        //int count = downloadFileRepository.countActiveDownloadFiles(        user.getOrganisme().getCodeNum(),         Status.ACTIVER   );

        //data.setNbrFileToDown(count);

        return data;
    }
    

    /**
     * Loads organisme + user + downloadFiles for the given username.
     *
     * All three repository calls share ONE connection because they run
     * inside the same @Transactional method.
     *
     * @param username the authenticated user's login name
     * @return a UserFullData DTO (never null; individual fields may be null
     *         if the corresponding record was not found)
     */
    @Transactional(readOnly = true)
    public UserFullData loadFullUserData(String username) {

        UserFullData data = new UserFullData();

		/*
		 * try { // 1. Load organisme — uses same Hibernate session / JDBC connection
		 * data.setOrganisme(oService.getOrganismeByUsernameNew(username));
		 * 
		 * // 2. Load user data.setUser(uService.getUser1(username, Status.ACTIVER));
		 * 
		 * // 3. Load downloadFiles only if we have a valid organisme if
		 * (data.getOrganisme() != null) { data.setDownloadFiles(
		 * fdService.getDownloadFiles( data.getOrganisme().getCodeNum(), Status.ACTIVER
		 * ) ); }
		 * 
		 * } catch (Exception ex) {
		 * LOGGER.error("Error loading full user data for [{}]: {}", username,
		 * ex.getMessage(), ex); // Return whatever was populated — SessionMB handles
		 * nulls gracefully }
		 */

        return data;
    }
}