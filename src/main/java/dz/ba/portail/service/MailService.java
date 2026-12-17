package dz.ba.portail.service;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import javax.mail.MessagingException;
//import javax.mail.MessagingException;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
//import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import dz.ba.portail.bean.SessionMB;
import dz.ba.portail.dto.MailNotificationDTO;
import dz.ba.portail.dto.MailValidationDTO;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.Files;
//import dz.ba.portail.model.LocalDateAdapter;
import dz.ba.portail.model.Mail_Bean;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.RtgsTotal;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.model.User;
import dz.ba.portail.repo.MailBeanRepo;
import dz.ba.portail.util.EmailParameterCache;

@Service
public class MailService {
	private static final Logger LOGGER = LoggerFactory.getLogger(MailService.class);
	
    private JavaMailSender javaMailSender;    
    private FilesService fService;   
    private OrganismeService oService;
    private UserSercvice userService;
    private  MailBeanRepo mailBeanRepo;
    
    @Autowired
	JdbcTemplate jdbcTemplate;
    
    @Autowired
    private EmailParameterCache emailParameterCache; // Injection du cache
    
    /** Préfixe schéma Oracle (ex: "portail."). Vide si absent. */
    @Value("${spring.datasource.hikari.schema:}")
    private String dbSchema;
    
 // Ajouter ces champs
    private final ConcurrentHashMap<String, String> emailStatus = new ConcurrentHashMap<>();
    
 // Dans votre MailService.java
    public static final String NO_TRACKING = "NO_TRACKING";

    // Clé = username + timestamp pour identifier l'envoi
    public String getEmailStatus(String key) {
        return emailStatus.getOrDefault(key, "NONE");
    }
    public void clearEmailStatus(String key) {
        emailStatus.remove(key);
    }

    public MailService(JavaMailSender javaMailSender, FilesService fService, OrganismeService oService,	UserSercvice userService, MailBeanRepo mailBeanRepo) {
		super();
		this.javaMailSender = javaMailSender;
		this.fService = fService;
		this.oService = oService;
		this.userService = userService;
		this.mailBeanRepo=mailBeanRepo;
	}

    // ══════════════════════════════════════════════════════════════════
    //  MÉTHODES EMAIL LOOKUP — JdbcTemplate (zéro entité JPA)
    // ══════════════════════════════════════════════════════════════════
 
    /**
     * Emails CC liés au fichier (table email_files).
     * Requête directe sur la table de jointure via le codeFile.
     */
    public Set<String> getEmailsByFile(String codeFile) {
        if (codeFile == null || codeFile.trim().isEmpty()) return Collections.emptySet();
        String p = prefix();
        try {
            // email_files.fk_files référence files.idfiles
            // On joint avec files pour filtrer par code_file
            String sql =
                "SELECT m.EMAIL_ID " +
                "FROM " + p + "MAIL_BEAN m " +
                "INNER JOIN " + p + "EMAIL_FILES ef ON ef.FK_EMAIL = m.EMAIL_ID " +
                "INNER JOIN " + p + "FILES f        ON f.IDFILES   = ef.FK_FILES " +
                "WHERE f.CODE_FILE = ?";
            List<String> emails = jdbcTemplate.queryForList(sql, String.class, codeFile);
            return new HashSet<>(emails);
        } catch (Exception ex) {
            LOGGER.error("getEmailsByFile ERREUR codeFile=[{}] : {}", codeFile, ex.getMessage());
            return Collections.emptySet();
        }
    }
 
    /**
     * Emails BCC liés à l'organisme de l'utilisateur (table email_organismes).
     */
    public Set<String> getEmailsByOrg(String username) {
        if (username == null || username.trim().isEmpty()) return Collections.emptySet();
        String p = prefix();
        try {
            // Chemin : username → users.code_organisme → organisme.code_num → email_organismes
            String sql =
                "SELECT m.EMAIL_ID " +
                "FROM " + p + "MAIL_BEAN m " +
                "INNER JOIN " + p + "EMAIL_ORGANISMES eo ON eo.FK_EMAIL      = m.EMAIL_ID " +
                "INNER JOIN " + p + "ORGANISME        o  ON o.CODE_NUM        = eo.FK_ORGANISMES " +
                "INNER JOIN " + p + "USERS            u  ON u.CODE_ORGANISME  = o.CODE_NUM " +
                "WHERE u.USERNAME = ?";
            List<String> emails = jdbcTemplate.queryForList(sql, String.class, username);
            return new HashSet<>(emails);
        } catch (Exception ex) {
            LOGGER.error("getEmailsByOrg ERREUR username=[{}] : {}", username, ex.getMessage());
            return Collections.emptySet();
        }
    }
 
    /**
     * Emails CC liés directement à l'utilisateur (table email_user).
     */
    public Set<String> getEmailsByUser(String username) {
        if (username == null || username.trim().isEmpty()) return Collections.emptySet();
        String p = prefix();
        try {
            String sql =
                "SELECT m.EMAIL_ID " +
                "FROM " + p + "MAIL_BEAN m " +
                "INNER JOIN " + p + "EMAIL_USER eu ON eu.FK_EMAIL = m.EMAIL_ID " +
                "INNER JOIN " + p + "USERS      u  ON u.IDUSERS   = eu.FK_USER " +
                "WHERE u.USERNAME = ?";
            List<String> emails = jdbcTemplate.queryForList(sql, String.class, username);
            return new HashSet<>(emails);
        } catch (Exception ex) {
            LOGGER.error("getEmailsByUser ERREUR username=[{}] : {}", username, ex.getMessage());
            return Collections.emptySet();
        }
    }
 
    private String prefix() {
        return (dbSchema != null && !dbSchema.trim().isEmpty()) ? dbSchema.trim() + "." : "";
    }


    /** Compatibilité avec l'ancienne signature SessionMB */
    public void sendEmailNotification(String mail, String email_address,
            String email_address_to_1, Files fuzzyFileSelected,
            SessionMB sessionMB, String emailBody, String emailSubject,
            String adminOnly, String userFileOrg) {
        sendEmailNotification(mail, email_address, email_address_to_1,
            fuzzyFileSelected,
            sessionMB.getCurrentUser(), sessionMB.getEmailUser(),
            sessionMB.getOrg_abreviation(),
            emailBody, emailSubject, adminOnly, userFileOrg);
    }
    
	public void sendEmailNotification_OLD_Via_SessionMB_Object(String mail, String email_address, String email_address_to_1, Files fuzzyFileSelected, SessionMB sessionMB,String emailBody,
			String emailSubject, String adminOnly, String userFileOrg) {    
    	if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) {
            return; // Exit if email sending is disabled
        }

        try {
            
        	if("o".equalsIgnoreCase(adminOnly)) {
        		LOGGER.info("Preparing email notification for Admin only for the User Session ----> "+sessionMB.getCurrentUser());
        		 MimeMessage msg = javaMailSender.createMimeMessage();
                 MimeMessageHelper helper = new MimeMessageHelper(msg, true);
                 helper.setFrom(email_address);
                 // sessionMB.getOrg_abreviation() + " --- " + LocalDate.now() + " --- notification de téléversement"
                 helper.setSubject(emailSubject);
                 
                 Set<String> bccRecipients = new HashSet<>();

                 // Add First BCC Recipient
                 if (email_address_to_1 != null) {
                 	if (email_address_to_1.contains(";")) {
                         // Split by ";" and add each email separately
                         Collections.addAll(bccRecipients, email_address_to_1.split(";"));
                     } else {
                         // Single email, add directly
                         bccRecipients.add(email_address_to_1);
                     }
                 }

                
                 // Set BCC in Helper
                 if (!bccRecipients.isEmpty()) {
                     helper.setBcc(bccRecipients.toArray(new String[0]));
                 }
                 
              // Add Custom Email Body as a Parameter
                 helper.setText(emailBody, true);
                 
                 // Send Email
                 javaMailSender.send(msg);
                 LOGGER.info("Mail Sent Successfully");


        	}else {
        	 	LOGGER.info("Preparing email notification for user Session ----> "+sessionMB.getCurrentUser());

                Set<Mail_Bean> setEmail = new HashSet<>();
                Set<Mail_Bean> setEmailOrg = new HashSet<>();
                Set<String> liEmail = new HashSet<>();
                Set<String> liEmailOrg = new HashSet<>();
                Set<Mail_Bean> setEmailUser = new HashSet<>();
                Set<String> liEmailUser = new HashSet<>();

                MimeMessage msg = javaMailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(msg, true);
                helper.setFrom(email_address);
                // sessionMB.getOrg_abreviation() + " --- " + LocalDate.now() + " --- notification de téléversement"
                helper.setSubject(emailSubject);

                // Fetch Emails from DB
                if (userFileOrg.contains("f")) {  // "ufo", "uf", "fo", "f"
                	LOGGER.info("Email FIle will be used: " + userFileOrg);
                	Files f1 = fService.getFilesByCode(fuzzyFileSelected.getCodeFile());
	                if (f1 != null) {
	                    setEmail = f1.getSetEmail();// ← déclenche une 2e requête LAZY ici si la requete est non tuned
	                }
                }
    
                if (userFileOrg.contains("o")) {  // "ufo", "fo", "uo", "o"
            	   LOGGER.info("Email organisme will be used: " + userFileOrg);
            	   Organisme o1 = oService.getOrganismeByUsernameNew(sessionMB.getCurrentUser());
                   if (o1 != null) {
                       setEmailOrg = o1.getSetEmailBA();
                   }
               }
                
               if (userFileOrg.contains("u")) {  // "ufo", "uf", "uo", "u"
            	   LOGGER.info("Email User will be used: " + userFileOrg);
	                User u1 = userService.getUserEmailsByUsername(sessionMB.getCurrentUser());
	                if (u1 != null) {
	                    setEmailUser = u1.getSetEmail();
	                }
               }

                LOGGER.info("Email File size: " + setEmail.size());
                LOGGER.info("Email User size: " + setEmailUser.size());
                LOGGER.info("Email Org BA size: " + setEmailOrg.size());

                // BCC First Recipient
    			/*
    			 * if (email_address_to_1 != null) { helper.setBcc(email_address_to_1);
    			 * LOGGER.info("Sending Email to: " + email_address_to_1); }
    			 */

                // Email for Users
                if (sessionMB.getEmailUser() != null && !sessionMB.getEmailUser().equalsIgnoreCase("n")) {
                    if (sessionMB.getEmailUser().contains(";")) {
                        helper.setTo(sessionMB.getEmailUser().split(";"));
                    } else {
                        helper.setTo(sessionMB.getEmailUser());
                    }
                    LOGGER.info("Sending Email to: " + sessionMB.getEmailUser());
                }

                // CC Emails
                if (!setEmail.isEmpty()) {
                    liEmail = setEmail.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet());
                    if (!setEmailUser.isEmpty()) {
                        liEmailUser = setEmailUser.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet());
                    }
                    liEmail.addAll(liEmailUser);
                    helper.setCc(liEmail.toArray(new String[0]));
                } else if (!setEmailUser.isEmpty()) {
                    liEmailUser = setEmailUser.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet());
                    helper.setCc(liEmailUser.toArray(new String[0]));
                }

             // BCC List (Combine email_address_to_1 and Org BA Emails)
                Set<String> bccRecipients = new HashSet<>();

                // Add First BCC Recipient
                if (email_address_to_1 != null) {
                	if (email_address_to_1.contains(";")) {
                        // Split by ";" and add each email separately
                        Collections.addAll(bccRecipients, email_address_to_1.split(";"));
                    } else {
                        // Single email, add directly
                        bccRecipients.add(email_address_to_1);
                    }
                }

                // Add Org BA Emails
                if (!setEmailOrg.isEmpty()) {
                    bccRecipients.addAll(setEmailOrg.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
                }

                // Set BCC in Helper
                if (!bccRecipients.isEmpty()) {
                    helper.setBcc(bccRecipients.toArray(new String[0]));
                }

                LOGGER.info("Final Sending Email CC: " + liEmail);
                LOGGER.info("Final Sending Email Org BA BCC: " + liEmailOrg);
                LOGGER.info("Final Sending Email BCC Recipient: " + bccRecipients);

                // Email Body
         //       helper.setText(
         //           "<img src='cid:BA' alt='Banque of Algeria'/>  <h2>" +
        //            "Le fichier : " + fuzzyFileSelected.getFilesname() +
        //            " a été téléversé avec succès. L'exploitation donnera lieu éventuellement à une demande de complément ou de modification",
        //            true
         //       );
                
             // Add Custom Email Body as a Parameter
                helper.setText(emailBody, true);

                // Attach Logo
                helper.addInline("BA", new ClassPathResource("logo_full.png"));

                // Send Email
                javaMailSender.send(msg);
                LOGGER.info("Mail Sent Successfully");

        		
        	}
        	
        	
       
        } catch (Exception e) {
            LOGGER.error("Error while sending email notification", e);
        }
    }
	
	
	
    // ══════════════════════════════════════════════════════════════════
    //  VERSION SYNCHRONE (conservée pour compatibilité)
    // ══════════════════════════════════════════════════════════════════
 
    public void sendEmailNotification(
            String mail, String email_address, String email_address_to_1,
            Files fuzzyFileSelected,
            String currentUser, String emailUser, String orgAbreviation,
            String emailBody, String emailSubject,
            String adminOnly, String userFileOrg) {
 
        // Délégation vers la même logique optimisée, de manière synchrone
        if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) return;
        try {
            MimeMessage msg = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
            helper.setFrom(email_address);
            helper.setSubject(emailSubject);
 
            if ("o".equalsIgnoreCase(adminOnly)) {
                Set<String> bcc = splitEmails(email_address_to_1);
                if (!bcc.isEmpty()) helper.setBcc(bcc.toArray(new String[0]));
                helper.setText(emailBody, true);
                javaMailSender.send(msg);
                return;
            }
 
            if (emailUser != null && !emailUser.equalsIgnoreCase("n")) {
                helper.setTo(emailUser.contains(";") ? emailUser.split(";") : new String[]{emailUser});
            }
            Set<String> cc = new HashSet<>();
            if (userFileOrg.contains("f") && fuzzyFileSelected != null)
                cc.addAll(getEmailsByFile(fuzzyFileSelected.getCodeFile()));
            if (userFileOrg.contains("u"))
                cc.addAll(getEmailsByUser(currentUser));
            if (!cc.isEmpty()) helper.setCc(cc.toArray(new String[0]));
 
            Set<String> bcc = splitEmails(email_address_to_1);
            if (userFileOrg.contains("o"))
                bcc.addAll(getEmailsByOrg(currentUser));
            if (!bcc.isEmpty()) helper.setBcc(bcc.toArray(new String[0]));
 
            helper.setText(emailBody, true);
            helper.addInline("BA", new ClassPathResource("logo_full.png"));
            javaMailSender.send(msg);
            LOGGER.info("Mail sent — user: {}", currentUser);
        } catch (Exception e) {
            LOGGER.error("Mail ERROR user={}: {}", currentUser, e.getLocalizedMessage(), e);
        }
    }
	public void sendEmailNotification_old_NOT_via_SessionMB_Object(
	        String mail,
	        String email_address,
	        String email_address_to_1,
	        Files fuzzyFileSelected,
	        String currentUser,      //  remplace sessionMB.getCurrentUser()
	        String emailUser,        //  remplace sessionMB.getEmailUser()
	        String orgAbreviation,   //  remplace sessionMB.getOrg_abreviation()
	        String emailBody,
	        String emailSubject,
	        String adminOnly,
	        String userFileOrg) {

	    if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) return;

	    try {
	        if ("o".equalsIgnoreCase(adminOnly)) {
	            LOGGER.info("Async email Admin only for user: {}", currentUser);
	            MimeMessage msg = javaMailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	            helper.setFrom(email_address);
	            helper.setSubject(emailSubject);

	            Set<String> bccRecipients = new HashSet<>();
	            if (email_address_to_1 != null) {
	                if (email_address_to_1.contains(";")) {
	                    Collections.addAll(bccRecipients, email_address_to_1.split(";"));
	                } else {
	                    bccRecipients.add(email_address_to_1);
	                }
	            }
	            if (!bccRecipients.isEmpty()) helper.setBcc(bccRecipients.toArray(new String[0]));
	            helper.setText(emailBody, true);
	            javaMailSender.send(msg);
	            LOGGER.info("Async mail sent successfully");

	        } else {
	            LOGGER.info("Async email for user: {}", currentUser);

	            Set<Mail_Bean> setEmail = new HashSet<>();
	            Set<Mail_Bean> setEmailOrg = new HashSet<>();
	            Set<Mail_Bean> setEmailUser = new HashSet<>();

	            MimeMessage msg = javaMailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	            helper.setFrom(email_address);
	            helper.setSubject(emailSubject);

	            if (userFileOrg.contains("f") && fuzzyFileSelected != null) {
	                Files f1 = fService.getFilesByCode(fuzzyFileSelected.getCodeFile());
	                if (f1 != null) setEmail = f1.getSetEmail();
	            }
	            if (userFileOrg.contains("o")) {
	                Organisme o1 = oService.getOrganismeByUsernameNew(currentUser); //  String
	                if (o1 != null) setEmailOrg = o1.getSetEmailBA();
	            }
	            if (userFileOrg.contains("u")) {
	                User u1 = userService.getUserEmailsByUsername(currentUser); //  String
	                if (u1 != null) setEmailUser = u1.getSetEmail();
	            }

	            // To — email user direct
	            if (emailUser != null && !emailUser.equalsIgnoreCase("n")) { //  String
	                if (emailUser.contains(";")) {
	                    helper.setTo(emailUser.split(";"));
	                } else {
	                    helper.setTo(emailUser);
	                }
	            }

	            // CC
	            Set<String> ccEmails = new HashSet<>();
	            if (!setEmail.isEmpty()) {
	                setEmail.stream().map(Mail_Bean::getEmailId).forEach(ccEmails::add);
	            }
	            if (!setEmailUser.isEmpty()) {
	                setEmailUser.stream().map(Mail_Bean::getEmailId).forEach(ccEmails::add);
	            }
	            if (!ccEmails.isEmpty()) helper.setCc(ccEmails.toArray(new String[0]));

	            // BCC
	            Set<String> bccRecipients = new HashSet<>();
	            if (email_address_to_1 != null) {
	                if (email_address_to_1.contains(";")) {
	                    Collections.addAll(bccRecipients, email_address_to_1.split(";"));
	                } else {
	                    bccRecipients.add(email_address_to_1);
	                }
	            }
	            if (!setEmailOrg.isEmpty()) {
	                setEmailOrg.stream().map(Mail_Bean::getEmailId).forEach(bccRecipients::add);
	            }
	            if (!bccRecipients.isEmpty()) helper.setBcc(bccRecipients.toArray(new String[0]));

	            helper.setText(emailBody, true);
	            helper.addInline("BA", new ClassPathResource("logo_full.png"));
	            javaMailSender.send(msg);
	            LOGGER.info("Async mail sent successfully for user: {}", currentUser);
	        }

	    } catch (Exception e) {
	        LOGGER.error("Async mail error for user {}: {}", currentUser, e.getLocalizedMessage());
	    }
	}
	
    	
	@Async("mailExecutor")
	// Retry up to 3 times, waiting 2 seconds, then 4 seconds, then 8 seconds between attempts
	/*
	 * @Retryable( retryFor = { MailException.class, RuntimeException.class }, //
	 * only retry real send failures , removed Exception retryFor = {
	 * Exception.class }, // <-- Fixed: replaced 'value' with 'retryFor' maxAttempts
	 * = 3, backoff = @Backoff(delay = 2000, multiplier = 2.0) // <-- Fixed: matches
	 * the correct import )
	 */
	public void sendEmailNotificationAsync_last_good_before_Retryable(
	        String mail,
	        String email_address,
	        String email_address_to_1,
	        Files  fuzzyFileSelected,
	        String currentUser,
	        String emailUser,
	        String orgAbreviation,
	        String emailBody,
	        String emailSubject,
	        String adminOnly,
	        String userFileOrg,
	        String trackingId)  {  // removed 09/06/26 throws Exception
	 
	    // ── 1. Tracking flag ─────────────────────────────────────────────────
	    boolean trackingEnabled =
	            trackingId != null && !trackingId.trim().isEmpty();
	 
	    if (trackingEnabled) {
	        emailStatus.put(trackingId, "PENDING");
	    }
	 
	    LOGGER.info("MAIL START trackingId={} user={}", trackingId, currentUser);
	 
	    try {
	 
	        // ── 2. Mail globally disabled ────────────────────────────────────
	        if (mail == null || "n".equalsIgnoreCase(mail)) {
	            LOGGER.info("MAIL SKIP - mail flag disabled. trackingId={}", trackingId);
	            if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	            return;
	        }
	 
	        // ── 3. From address: presence ────────────────────────────────────
	        if (email_address == null || email_address.trim().isEmpty()) {
	            LOGGER.warn("MAIL SKIP - sender address missing. trackingId={}", trackingId);
	            if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	            return;
	        }
	 
	        // ── 4. From address: format validation ───────────────────────────
	        String fromAddress = email_address.trim();
	        if (!isValidEmail(fromAddress)) {
	            LOGGER.error("MAIL SKIP - invalid sender address [{}]. trackingId={}",
	                    fromAddress, trackingId);
	            if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	            return;
	        }
	 
	        // ── 5. Null-safe inputs ──────────────────────────────────────────
	        String fileOrg = (userFileOrg != null) ? userFileOrg : "";
	 
	        String subject;
	        if (emailSubject == null || emailSubject.trim().isEmpty()) {
	            subject = "(aucun objet)";
	            LOGGER.warn("MAIL subject null/empty, fallback used. trackingId={}", trackingId);
	        } else {
	            subject = emailSubject.trim();
	        }
	 
	        String body;
	        if (emailBody == null || emailBody.trim().isEmpty()) {
	            body = "<p>&nbsp;</p>";
	            LOGGER.warn("MAIL body null/empty, fallback used. trackingId={}", trackingId);
	        } else {
	            body = emailBody;
	        }
	 
	        // ── 6. Build MIME message ────────────────────────────────────────
	   
	        
	        MimeMessage        msg    = javaMailSender.createMimeMessage();
	        MimeMessageHelper  helper = new MimeMessageHelper(msg, true, "UTF-8");
	 
	        helper.setFrom(fromAddress);
	        helper.setSubject(subject);
	 
	        // ── 7. ADMIN-ONLY path ───────────────────────────────────────────
	        if ("o".equalsIgnoreCase(adminOnly)) {
	 
	            LOGGER.info("MAIL admin-only mode. trackingId={} user={}", trackingId, currentUser);
	 
	            String[] bcc = sanitizeAddresses(
	                    splitEmails(email_address_to_1), "BCC(admin)", trackingId);
	 
	            if (bcc.length == 0) {
	                LOGGER.warn("MAIL SKIP - admin mode but no valid BCC recipient. trackingId={}",
	                        trackingId);
	                if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	                return;
	            }
	 
	        
	            helper.setBcc(bcc);
	            helper.setText(body, true);
	            attachLogo(helper, trackingId);
	 
	            LOGGER.info("MAIL SEND (ADMIN) trackingId={} BCC={}",
	                    trackingId, Arrays.toString(bcc));
	 
	            javaMailSender.send(msg);
	            if (trackingEnabled) emailStatus.put(trackingId, "DONE");
	            LOGGER.info("MAIL DONE (ADMIN) trackingId={}", trackingId);
	            return;
	       
	        // MailException from javaMailSender.send() is already unchecked
	        // — it bubbles naturally to @Retryable without being caught here
	            
	        }
	        
	   
	 
	        // ── 8. Normal path — TO ──────────────────────────────────────────
	        String[] toRecipients = new String[0];
	 
	        if (emailUser != null && !"n".equalsIgnoreCase(emailUser)) {
	            toRecipients = sanitizeAddresses(
	                    Arrays.asList(emailUser.split(";")), "TO", trackingId);
	 
	            if (toRecipients.length > 0) {
	                helper.setTo(toRecipients);
	                LOGGER.info("MAIL TO set: {} trackingId={}",
	                        Arrays.toString(toRecipients), trackingId);
	            } else {
	                LOGGER.warn("MAIL TO provided but no valid address found. emailUser=[{}] trackingId={}",
	                        emailUser, trackingId);
	            }
	        } else {
	            LOGGER.info("MAIL TO skipped (null or 'n'). trackingId={}", trackingId);
	        }
	 
	        // ── 9. Normal path — CC ──────────────────────────────────────────
	        Set<String> ccRaw = new HashSet<>();
	 
	        if (fileOrg.contains("f") && fuzzyFileSelected != null) {
	            Set<String> fileEmails = getEmailsByFile(fuzzyFileSelected.getCodeFile());
	            ccRaw.addAll(fileEmails);
	            LOGGER.info("MAIL CC from FILE count={} trackingId={}", fileEmails.size(), trackingId);
	        }
	 
	        if (fileOrg.contains("u")) {
	            Set<String> userEmails = getEmailsByUser(currentUser);
	            ccRaw.addAll(userEmails);
	            LOGGER.info("MAIL CC from USER count={} trackingId={}", userEmails.size(), trackingId);
	        }
	 
	        String[] cc = sanitizeAddresses(ccRaw, "CC", trackingId);
	        if (cc.length > 0) helper.setCc(cc);
	 
	        // ── 10. Normal path — BCC ────────────────────────────────────────
	        Set<String> bccRaw = new HashSet<>(splitEmails(email_address_to_1));
	 
	        if (fileOrg.contains("o")) {
	            Set<String> orgEmails = getEmailsByOrg(currentUser);
	            bccRaw.addAll(orgEmails);
	            LOGGER.info("MAIL BCC from ORG count={} trackingId={}", orgEmails.size(), trackingId);
	        }
	 
	        String[] bcc = sanitizeAddresses(bccRaw, "BCC", trackingId);
	        if (bcc.length > 0) helper.setBcc(bcc);
	 
	        // ── 11. Final guard: at least one recipient ──────────────────────
	        if (toRecipients.length == 0 && cc.length == 0 && bcc.length == 0) {
	            LOGGER.warn("MAIL SKIP - no valid recipient (TO/CC/BCC all empty). trackingId={} user={}",
	                    trackingId, currentUser);
	            if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	            return;
	        }
	 
	        // ── 12. Compose and send ─────────────────────────────────────────
	        LOGGER.info("MAIL SEND trackingId={} TO={} CC={} BCC={}",
	                trackingId,
	                Arrays.toString(toRecipients),
	                Arrays.toString(cc),
	                Arrays.toString(bcc));
	 
	        helper.setText(body, true);
	        attachLogo(helper, trackingId);
	        javaMailSender.send(msg);
	 
	        if (trackingEnabled) emailStatus.put(trackingId, "DONE");
	        LOGGER.info("MAIL DONE trackingId={} user={}", trackingId, currentUser);
	
    // MailException from javaMailSender.send() is already unchecked
    // — it bubbles naturally to @Retryable without being caught here
	   } catch (Exception e) {
	      LOGGER.error("MAIL ERROR trackingId={} user={}", trackingId, currentUser, e);
	       if (trackingEnabled) emailStatus.put(trackingId, "ERROR");
	    }
	}
	
	
	@Async("mailExecutor")
	@Retryable(
			value    = { MailException.class, RuntimeException.class },
	        maxAttempts = 3,
	        backoff     = @Backoff(delay = 5000, multiplier = 2.0)
	)
	public void sendEmailNotificationAsync(MailNotificationDTO dto) {

	    // ── 1. Tracking ──────────────────────────────────────────────────────
	    String  trackingId      = dto.getTrackingId();
	    boolean trackingEnabled = (trackingId != null && !trackingId.trim().isEmpty());
	    if (trackingEnabled) emailStatus.put(trackingId, "PENDING");

	    String logRef = trackingEnabled ? trackingId :                 (dto.getCurrentUser() != null ? dto.getCurrentUser() : "unknown");
	    StringJoiner logParts = new StringJoiner("|");
	    if (trackingId           != null && !trackingId.trim().isEmpty())           logParts.add("tid="  + trackingId.trim());
	    if (dto.getCurrentUser() != null && !dto.getCurrentUser().isEmpty())        logParts.add("user=" + dto.getCurrentUser());
	    if (dto.getFileName()    != null && !dto.getFileName().isEmpty())           logParts.add("file=" + dto.getFileName());
	    if (dto.getFileCode()    != null && !dto.getFileCode().isEmpty())           logParts.add("code=" + dto.getFileCode());
	    final String lr = logParts.length() > 0 ? logParts.toString() : "unknown";

	    LOGGER.info("MAIL START {}", lr);

	    // removed 12/06/26 LOGGER.info("MAIL START logRef={} user={}", logRef, dto.getCurrentUser());

	    // ── 2. SKIP guards ───────────────────────────────────────────────────
	    if (dto.getMail() == null || "n".equalsIgnoreCase(dto.getMail())) {
	        // removed 12/06/26 LOGGER.info("MAIL SKIP - mail flag disabled. logRef={}", logRef);
	        LOGGER.info("MAIL SKIP - mail flag disabled. lr={}", lr);
	        if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	        return;
	    }

	    if (dto.getEmailFrom() == null || dto.getEmailFrom().trim().isEmpty()) {
	        // removed 12/06/26 LOGGER.warn("MAIL SKIP - sender address missing. logRef={}", logRef);
	    	LOGGER.warn("MAIL SKIP - sender address missing. lr={}", lr);
	        if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	        return;
	    }

	    String fromAddress = dto.getEmailFrom().trim();
	    if (!isValidEmail(fromAddress)) {
	       // removed 12/06/26  LOGGER.error("MAIL SKIP - invalid sender email [{}]. logRef={}", fromAddress, logRef);
	    	LOGGER.error("MAIL SKIP - invalid sender email [{}]. lr={}", fromAddress, lr);
	        if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	        return;
	    }

	    // ── 3. Null-safe content ─────────────────────────────────────────────
	    String subject = (dto.getEmailSubject() != null && !dto.getEmailSubject().trim().isEmpty())
	            ? dto.getEmailSubject().trim()
	            : "(aucun objet)";

	    String body = (dto.getEmailBody() != null && !dto.getEmailBody().trim().isEmpty())
	            ? dto.getEmailBody()
	            : "<p>&nbsp;</p>";

	    // ── 4. ONE try/catch ─────────────────────────────────────────────────
	    try {
	        MimeMessage       msg    = javaMailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");

	        helper.setFrom(fromAddress);
	        helper.setSubject(subject);

	        // ── 5. ADMIN-ONLY path ───────────────────────────────────────────
	        if ("o".equalsIgnoreCase(dto.getAdminOnly())) {
	            String[] bcc = sanitizeAddresses(splitEmails(dto.getEmailAddressTo1()), "BCC(admin)",lr); // removed 12/06/26  logRef);

	            if (bcc.length == 0) {
	                LOGGER.warn("MAIL SKIP - admin mode, no valid BCC. lr={}", lr); // removed 12/06/26  logRef);
	                if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	                return;
	            }

	            helper.setBcc(bcc);
	            helper.setText(body, true);
	            attachLogo(helper, logRef);

	            // removed 12/06/26 LOGGER.info("MAIL SEND (ADMIN) logRef={} BCC={}", logRef, Arrays.toString(bcc));
	            javaMailSender.send(msg);
	            LOGGER.info("MAIL SEND (ADMIN) lr={} BCC={}", lr, Arrays.toString(bcc));
	            if (trackingEnabled) emailStatus.put(trackingId, "DONE");
	            // removed 12/06/26 LOGGER.info("MAIL DONE (ADMIN) logRef={}", logRef);
	            LOGGER.info("MAIL DONE (ADMIN) lr={}", lr);
	            return;
	        }

	        // ── 6. TO ────────────────────────────────────────────────────────
	        String[] toRecipients = new String[0];
	        String   emailUser    = dto.getEmailUser();
//System.err.println("mail service dto email user: "+emailUser);
	        if (emailUser != null && !"n".equalsIgnoreCase(emailUser.trim())) {
	            toRecipients = sanitizeAddresses(    Arrays.asList(emailUser.split(";")), "TO", lr);
	            if (toRecipients.length > 0) {
	                helper.setTo(toRecipients);
	                // removed 12/06/26 LOGGER.info("MAIL TO set: {} logRef={}", Arrays.toString(toRecipients), logRef);
	                LOGGER.info("MAIL TO set: {} lr={}", Arrays.toString(toRecipients), lr);
	            } else {
	                // removed 12/06/26 LOGGER.warn("MAIL TO present but invalid. emailUser=[{}] logRef={}", emailUser, logRef);
	            	LOGGER.warn("MAIL TO present but no valid address. emailUser=[{}] lr={}", emailUser, lr);
	            }
	        } else {
	            LOGGER.info("MAIL TO skipped (null/empty/'n'). emailUser=[{}] {}", emailUser, lr);
	        }

	        // ── 7. CC — merge pre-resolved file + user sets ──────────────────
	        // No routing flag check needed — empty sets are already correct
	        Set<String> ccRaw = new HashSet<>();
	        ccRaw.addAll(dto.getFileEmails());
	        ccRaw.addAll(dto.getUserEmails());

	        String[] cc = sanitizeAddresses(ccRaw, "CC", lr);
	        if (cc.length > 0) {
	            helper.setCc(cc);
	            // removed 12/06/26 LOGGER.info("MAIL CC count={} logRef={}", cc.length, logRef);
	            LOGGER.info("MAIL CC count={} {}", cc.length, lr);
	        }

	        // ── 8. BCC — internal collaborators + pre-resolved org set ───────
	        // No routing flag check needed — empty set is already correct
	        Set<String> bccRaw = new HashSet<>(splitEmails(dto.getEmailAddressTo1()));
	        bccRaw.addAll(dto.getOrgEmails());

	        String[] bcc = sanitizeAddresses(bccRaw, "BCC", lr);
	        if (bcc.length > 0) {
	            helper.setBcc(bcc);
	            // removed 12/06/26 LOGGER.info("MAIL BCC count={} logRef={}", bcc.length, logRef);
	            LOGGER.info("MAIL BCC count={} {}", bcc.length, lr);
	        }

	        // ── 9. Final recipient guard ──────────────────────────────────────
	        if (toRecipients.length == 0 && cc.length == 0 && bcc.length == 0) {
	            // removed 12/06/26 LOGGER.warn("MAIL SKIP - no valid recipient. logRef={} user={}",           logRef, dto.getCurrentUser());
	        	LOGGER.warn("MAIL SKIP - no valid recipient (TO/CC/BCC all empty). {}", lr);
	            if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	            return;
	        }

	        

	        // ── 10. Body + logo + send ────────────────────────────────────────
	        helper.setText(body, true);
	        attachLogo(helper, lr);
	        LOGGER.info(
	        	    "MAIL ATTEMPT - user={} file={} TO={} CC={} BCC={}",
	        	    dto.getCurrentUser(),
	        	    dto.getFileName(),
	        	    Arrays.toString(toRecipients),
	        	    Arrays.toString(cc),
	        	    Arrays.toString(bcc)
	        	);  // added 10/11/26

	        	
	        javaMailSender.send(msg);
	        
	     // removed 12/06/26 LOGGER.info("MAIL SEND logRef={} TO={} CC={} BCC={}",            logRef, Arrays.toString(toRecipients),      Arrays.toString(cc), Arrays.toString(bcc));
	        LOGGER.info("MAIL SEND {} TO={} CC={} BCC={}",
	                lr, Arrays.toString(toRecipients),
	                Arrays.toString(cc), Arrays.toString(bcc));

	        if (trackingEnabled) emailStatus.put(trackingId, "DONE");
	        LOGGER.info("MAIL DONE logRef={} user={}", lr, dto.getCurrentUser());

	    } catch (MessagingException e) {
	        throw new RuntimeException("MAIL BUILD ERROR logRef=" + lr, e);
	    }
	}

	@Recover
	public void recoverMailFailure(Exception e, MailNotificationDTO dto) {
	   // String logRef     = dto.getTrackingId() != null ? dto.getTrackingId() : dto.getCurrentUser();
		/*
		 * String trackingId = dto.getTrackingId(); if (trackingId != null &&
		 * !trackingId.trim().isEmpty()) { emailStatus.put(trackingId, "FAILED"); }
		 * LOGGER.error("MAIL FATAL - all retries exhausted. logRef={} user={}", lr,
		 * dto.getCurrentUser(), e);
		 */
		// Reconstruct lr identically so FATAL log is traceable
	    StringJoiner logParts = new StringJoiner("|");
	    if (dto.getTrackingId()    != null && !dto.getTrackingId().trim().isEmpty())    logParts.add("tid="  + dto.getTrackingId().trim());
	    if (dto.getCurrentUser()   != null && !dto.getCurrentUser().isEmpty())          logParts.add("user=" + dto.getCurrentUser());
	    if (dto.getFileName()      != null && !dto.getFileName().isEmpty())             logParts.add("file=" + dto.getFileName());
	    if (dto.getFileCode()      != null && !dto.getFileCode().isEmpty())             logParts.add("code=" + dto.getFileCode());
	    String lr = logParts.length() > 0 ? logParts.toString() : "unknown";

	    String trackingId = dto.getTrackingId();
	    if (trackingId != null && !trackingId.trim().isEmpty()) {
	        emailStatus.put(trackingId, "FAILED");
	    }
	    LOGGER.error("MAIL FATAL - all retries exhausted. {}", lr, e);
	}
	
	
	@Async("mailExecutor")
	@Retryable(
	        value  = { MailException.class, RuntimeException.class },
	        maxAttempts = 3,
	        backoff   = @Backoff(delay = 2000, multiplier = 2.0)
	)
	public void sendEmailNotificationAsync(
	        String mail,
	        String email_address,
	        String email_address_to_1,
	        Files  fuzzyFileSelected,
	        String currentUser,
	        String emailUser,
	        String orgAbreviation,
	        String emailBody,
	        String emailSubject,
	        String adminOnly,
	        String userFileOrg,
	        String trackingId) {
	 
	    // ── 1. Tracking flag ─────────────────────────────────────────────────
	    boolean trackingEnabled =
	            trackingId != null && !trackingId.trim().isEmpty();
	 
	    if (trackingEnabled) {
	        emailStatus.put(trackingId, "PENDING");
	    }
	 
	    LOGGER.info("MAIL START trackingId={} user={}", trackingId, currentUser);
	 
	    // ── 2. SKIP guards — intentional exits, never retried ────────────────
	    //    These are all BEFORE the try block intentionally:
	    //    a clean "return" here means no exception, nothing to retry.
	 
	    if (mail == null || "n".equalsIgnoreCase(mail)) {
	        LOGGER.info("MAIL SKIP - mail flag disabled. trackingId={}", trackingId);
	        if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	        return;
	    }
	 
	    if (email_address == null || email_address.trim().isEmpty()) {
	        LOGGER.warn("MAIL SKIP - sender address missing. trackingId={}", trackingId);
	        if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	        return;
	    }
	 
	    String fromAddress = email_address.trim();
	    if (!isValidEmail(fromAddress)) {
	        LOGGER.error("MAIL SKIP - invalid sender address [{}]. trackingId={}",
	                fromAddress, trackingId);
	        if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	        return;
	    }
	 
	    // ── 3. Null-safe inputs — computed before try, used inside ───────────
	    String fileOrg = (userFileOrg != null) ? userFileOrg : "";
	 
	    String subject;
	    if (emailSubject == null || emailSubject.trim().isEmpty()) {
	        subject = "(aucun objet)";
	        LOGGER.warn("MAIL subject null/empty, fallback used. trackingId={}", trackingId);
	    } else {
	        subject = emailSubject.trim();
	    }
	 
	    String body;
	    if (emailBody == null || emailBody.trim().isEmpty()) {
	        body = "<p>&nbsp;</p>";
	        LOGGER.warn("MAIL body null/empty, fallback used. trackingId={}", trackingId);
	    } else {
	        body = emailBody;
	    }
	 
	    // ── 4. ONE try/catch — wraps everything from message creation to send ─
	    //    WHY one block: helper is declared here and used throughout.
	    //    The admin-only "return" inside the try is safe — exits cleanly.
	    //    MessagingException (checked) → wrapped → @Retryable retries.
	    //    MailException from send() (unchecked) → bubbles past catch → @Retryable retries.
	    try {
	 
	        MimeMessage       msg    = javaMailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
	 
	        helper.setFrom(fromAddress);
	        helper.setSubject(subject);
	 
	        // ── 5. ADMIN-ONLY path ───────────────────────────────────────────
	        //    return inside try is perfectly valid — exits method cleanly,
	        //    catch block is never triggered.
	        if ("o".equalsIgnoreCase(adminOnly)) {
	 
	            LOGGER.info("MAIL admin-only mode. trackingId={} user={}", trackingId, currentUser);
	 
	            String[] bcc = sanitizeAddresses(
	                    splitEmails(email_address_to_1), "BCC(admin)", trackingId);
	 
	            if (bcc.length == 0) {
	                LOGGER.warn("MAIL SKIP - admin mode but no valid BCC recipient. trackingId={}",
	                        trackingId);
	                if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	                return;  // ← clean exit, no exception, no retry
	            }
	 
	            helper.setBcc(bcc);
	            helper.setText(body, true);
	            attachLogo(helper, trackingId);
	 
	            LOGGER.info("MAIL SEND (ADMIN) trackingId={} BCC={}",
	                    trackingId, Arrays.toString(bcc));
	 
	            javaMailSender.send(msg);  // MailException bubbles to @Retryable if it fails
	 
	            if (trackingEnabled) emailStatus.put(trackingId, "DONE");
	            LOGGER.info("MAIL DONE (ADMIN) trackingId={}", trackingId);
	            return;  // ← clean exit after successful send
	        }
	 
	        // ── 6. Normal path — TO ──────────────────────────────────────────
	        String[] toRecipients = new String[0];
	 
	        if (emailUser != null && !"n".equalsIgnoreCase(emailUser)) {
	            toRecipients = sanitizeAddresses(
	                    Arrays.asList(emailUser.split(";")), "TO", trackingId);
	 
	            if (toRecipients.length > 0) {
	                helper.setTo(toRecipients);
	                LOGGER.info("MAIL TO set: {} trackingId={}",
	                        Arrays.toString(toRecipients), trackingId);
	            } else {
	                LOGGER.warn("MAIL TO provided but no valid address found. emailUser=[{}] trackingId={}",
	                        emailUser, trackingId);
	            }
	        } else {
	            LOGGER.info("MAIL TO skipped (null or 'n'). trackingId={}", trackingId);
	        }
	 
	        // ── 7. Normal path — CC ──────────────────────────────────────────
	        Set<String> ccRaw = new HashSet<>();
	 
	        if (fileOrg.contains("f") && fuzzyFileSelected != null) {
	            Set<String> fileEmails = getEmailsByFile(fuzzyFileSelected.getCodeFile());
	            ccRaw.addAll(fileEmails);
	            LOGGER.info("MAIL CC from FILE count={} trackingId={}", fileEmails.size(), trackingId);
	        }
	 
	        if (fileOrg.contains("u")) {
	            Set<String> userEmails = getEmailsByUser(currentUser);
	            ccRaw.addAll(userEmails);
	            LOGGER.info("MAIL CC from USER count={} trackingId={}", userEmails.size(), trackingId);
	        }
	 
	        String[] cc = sanitizeAddresses(ccRaw, "CC", trackingId);
	        if (cc.length > 0) helper.setCc(cc);
	 
	        // ── 8. Normal path — BCC ─────────────────────────────────────────
	        Set<String> bccRaw = new HashSet<>(splitEmails(email_address_to_1));
	 
	        if (fileOrg.contains("o")) {
	            Set<String> orgEmails = getEmailsByOrg(currentUser);
	            bccRaw.addAll(orgEmails);
	            LOGGER.info("MAIL BCC from ORG count={} trackingId={}", orgEmails.size(), trackingId);
	        }
	 
	        String[] bcc = sanitizeAddresses(bccRaw, "BCC", trackingId);
	        if (bcc.length > 0) helper.setBcc(bcc);
	 
	        // ── 9. Final recipient guard ──────────────────────────────────────
	        if (toRecipients.length == 0 && cc.length == 0 && bcc.length == 0) {
	            LOGGER.warn("MAIL SKIP - no valid recipient (TO/CC/BCC all empty). trackingId={} user={}",
	                    trackingId, currentUser);
	            if (trackingEnabled) emailStatus.put(trackingId, "SKIP");
	            return;  // ← clean exit, no exception, no retry
	        }
	 
	        LOGGER.info("MAIL SEND trackingId={} TO={} CC={} BCC={}",
	                trackingId,
	                Arrays.toString(toRecipients),
	                Arrays.toString(cc),
	                Arrays.toString(bcc));
	 
	        // ── 10. Body + logo + send ────────────────────────────────────────
	        helper.setText(body, true);
	        attachLogo(helper, trackingId);
	 
	        javaMailSender.send(msg);  // MailException (unchecked) bubbles to @Retryable if it fails
	 
	        if (trackingEnabled) emailStatus.put(trackingId, "DONE");
	        LOGGER.info("MAIL DONE trackingId={} user={}", trackingId, currentUser);
	 
	    } catch (MessagingException e) {
	        // MessagingException is checked — must catch it.
	        // Wrap as RuntimeException so @Retryable sees it and retries.
	        // Do NOT log here — @Recover will log after all retries are exhausted.
	        throw new RuntimeException("MAIL BUILD ERROR trackingId=" + trackingId, e);
	    }
	    // MailException from javaMailSender.send() is unchecked — it is NOT caught
	    // here, it bubbles directly to @Retryable which retries it automatically.
	}

	
	
	/**
	 * This method is automatically called by Spring if sendEmailNotificationAsync
	 * fails 3 times in a row. It acts as your final "catch" block.
	 */
	/**
	 * Called automatically by Spring after sendEmailNotificationAsync fails
	 * maxAttempts=3 times in a row. This is the terminal failure handler.
	 * Exception e = first param (required by Spring Retry matching).
	 * Remaining params must mirror sendEmailNotificationAsync exactly, in order.
	 */

	@Recover
	public void recoverEmailFailure(Exception e, 
	        String mail, String email_address, String email_address_to_1,
	        Files fuzzyFileSelected, String currentUser, String emailUser,
	        String orgAbreviation, String emailBody, String emailSubject,
	        String adminOnly, String userFileOrg, String trackingId) {
	    
	    LOGGER.error("MAIL FATAL ERROR - All retries failed for trackingId={} user={}", trackingId, currentUser, e);
	    
	    if (trackingId != null && !trackingId.trim().isEmpty()) {
	        emailStatus.put(trackingId, "ERROR");
	    }
	}
	
	
	/**
	 * Validates an email address using JavaMail's own RFC-5322 parser.
	 * Strictly superior to any hand-written regex.
	 */
	private boolean isValidEmail(String email) {
	    if (email == null) return false;
	    String trimmed = email.trim();
	    if (trimmed.isEmpty()) return false;
	    try {
	        InternetAddress address = new InternetAddress(trimmed);
	        address.validate();
	        return true;
	    } catch (AddressException ex) {
	        return false;
	    }
	}
	 
	/**
	 * Splits a semicolon-separated email string into a Set.
	 * Guards against null, blank, and the application convention "n".
	 */
	private Set<String> splitEmails(String emails) {
	    if (emails == null
	            || emails.trim().isEmpty()
	            || "n".equalsIgnoreCase(emails.trim())) {
	        return Collections.emptySet();
	    }
	    return Arrays.stream(emails.split(";"))
	            .map(String::trim)
	            .filter(s -> !s.isEmpty())
	            .collect(Collectors.toSet());
	}
	
	 // ══════════════════════════════════════════════════════════════════
    //  UTILITAIRE — split email ";" safe
    // ══════════════════════════════════════════════════════════════════
 
    private Set<String> splitEmails_old_PROD(String raw) {
        if (raw == null || raw.trim().isEmpty()) return new HashSet<>();
        Set<String> result = new HashSet<>();
        for (String e : raw.split(";")) {
            String trimmed = e.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result;
    }
	 
	/**
	 * Filters a collection of email strings: validates each with isValidEmail(),
	 * logs and discards every invalid address.
	 *
	 * @param emails     raw collection (may contain nulls or malformed addresses)
	 * @param type       label for logging ("TO", "CC", "BCC", "BCC(admin)")
	 * @param trackingId for log correlation
	 * @return array of validated, trimmed addresses (never null, may be empty)
	 */
	private String[] sanitizeAddresses(
	        Collection<String> emails,
	        String type,
	        String trackingId) {
	 
	    if (emails == null || emails.isEmpty()) return new String[0];
	 
	    List<String> valid = new ArrayList<>();
	    for (String email : emails) {
	        if (isValidEmail(email)) {
	            valid.add(email.trim());
	        } else {
	            LOGGER.warn("MAIL invalid {} address ignored [{}] trackingId={}",
	                    type, email, trackingId);
	        }
	    }
	    return valid.toArray(new String[0]);
	}
	 
	/**
	 * Attaches the inline logo to the message.
	 * Logs a warning and continues (non-fatal) if the resource is absent.
	 */
	private void attachLogo(MimeMessageHelper helper, String trackingId) {
	    try {
	        ClassPathResource logo = new ClassPathResource("logo_full.png");
	        if (logo.exists()) {
	            helper.addInline("BA", logo);
	        } else {
	           // removed 12/06/26  LOGGER.warn("MAIL logo_full.png not found in classpath. trackingId={}", trackingId);
	        	LOGGER.warn("MAIL logo_full.png not found in classpath. lr={}", trackingId);
	        }
	    } catch (Exception ex) {
	        // removed 12/06/26 LOGGER.warn("MAIL unable to attach logo. trackingId={}", trackingId, ex);
	    	LOGGER.warn("MAIL unable to attach logo. lr={}", trackingId, ex);
	    }
	}
	 
	 
	// ─────────────────────────────────────────────────────────────────────────────
	// DATABASE LOOKUP METHODS  (unchanged from your originals — kept for reference)
	// ─────────────────────────────────────────────────────────────────────────────
	 
	


	
    @Async("mailExecutor")
    public void sendEmailNotificationAsync_old_PROD(
            String mail,
            String email_address,
            String email_address_to_1,
            Files  fuzzyFileSelected,
            String currentUser,
            String emailUser,
            String orgAbreviation,
            String emailBody,
            String emailSubject,
            String adminOnly,
            String userFileOrg,String trackingId) {
 
    	// Clé unique par utilisateur + envoi
      //  String statusKey = currentUser + "_" + System.currentTimeMillis();
        // Note : stocker la clé dans le controller avant l'appel (voir ci-dessous)
        // removed 27/04/26 emailStatus.put(currentUser + "_mail", "PENDING"); // clé simplifiée
		/*
		 * if(!NO_TRACKING.equalsIgnoreCase(trackingId)) { emailStatus.put(trackingId,
		 * "PENDING"); }
		 */
     // Enregistrer PENDING seulement si tracking demandé
        if (trackingId != null) {
            emailStatus.put(trackingId, "PENDING");
        }
        
        System.err.println("email map: "+emailStatus.size());
        if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) {
        	//emailStatus.put(currentUser + "_mail", "SKIP");
        	if (trackingId != null) emailStatus.put(trackingId, "SKIP");
        	
        	return;
        }
 
        try {
        	LOGGER.info("MAIL START Tracking {}", trackingId);
        	
        	MimeMessage     msg    = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
            helper.setFrom(email_address);
            helper.setSubject(emailSubject);
 
            if ("o".equalsIgnoreCase(adminOnly)) {
                // Admin only — BCC fixe uniquement
                LOGGER.info("Async email Admin only — user: {}", currentUser);
                Set<String> bcc = splitEmails(email_address_to_1);
                if (!bcc.isEmpty()) helper.setBcc(bcc.toArray(new String[0]));
                
                helper.setText(emailBody, true);
                javaMailSender.send(msg);
                if (trackingId != null) emailStatus.put(trackingId, "DONE");
                LOGGER.info("Async mail (admin) sent — user: {}", currentUser);
                return;
            }
 
            LOGGER.info("Async email — user: {} — mode: {}", currentUser, userFileOrg);
 System.err.println("email user email: "+emailUser);
            // ── TO : email direct de l'utilisateur ──────────────────
            if (emailUser != null && !emailUser.equalsIgnoreCase("n")) {
                // removed 07/06/26 helper.setTo(emailUser.contains(";") ? emailUser.split(";") : new String[]{emailUser});
                
                String[] recipients = Arrays.stream(emailUser.split(";"))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toArray(String[]::new);

                LOGGER.info("Async mail - TO recipients: {}", Arrays.toString(recipients));

                helper.setTo(recipients);
            }
 
            // ── CC : emails fichier + emails user ────────────────────
            Set<String> ccEmails = new HashSet<>();
            if (userFileOrg.contains("f") && fuzzyFileSelected != null) {
                ccEmails.addAll(getEmailsByFile(fuzzyFileSelected.getCodeFile()));
                LOGGER.info("Emails FILE CC count: {}", ccEmails.size());
            }
            if (userFileOrg.contains("u")) {
                Set<String> eu = getEmailsByUser(currentUser);
                ccEmails.addAll(eu);
                LOGGER.info("Emails USER CC count: {}", eu.size());
            }
            if (!ccEmails.isEmpty()) helper.setCc(ccEmails.toArray(new String[0]));
 
            // ── BCC : email_address_to_1 + emails organisme ──────────
            Set<String> bccEmails = splitEmails(email_address_to_1);
            if (userFileOrg.contains("o")) {
                Set<String> eo = getEmailsByOrg(currentUser);
                bccEmails.addAll(eo);
                LOGGER.info("Emails ORG BCC count: {}", eo.size());
            }
            if (!bccEmails.isEmpty()) helper.setBcc(bccEmails.toArray(new String[0]));
 
            LOGGER.info("Final CC: {} | Final BCC: {}", ccEmails, bccEmails);
 
            helper.setText(emailBody, true);
            helper.addInline("BA", new ClassPathResource("logo_full.png"));
           
            javaMailSender.send(msg);
            LOGGER.info("MAIL SEND {}", trackingId);
            //emailStatus.put(currentUser + "_mail", "DONE");
            if (trackingId != null) emailStatus.put(trackingId, "DONE");           
            LOGGER.info("Async mail sent — user: {}", currentUser);
 
        } catch (Exception e) {
            LOGGER.error("Async mail ERROR user={}: {}", currentUser, e.getLocalizedMessage(), e);
            if (trackingId != null) emailStatus.put(trackingId, "ERROR");
        }
    }
    
	
	@Async("mailExecutor")
	public void sendEmailNotificationAsync_old(
	        String mail,
	        String email_address,
	        String email_address_to_1,
	        Files fuzzyFileSelected,
	        String currentUser,      //  remplace sessionMB.getCurrentUser()
	        String emailUser,        //  remplace sessionMB.getEmailUser()
	        String orgAbreviation,   //  remplace sessionMB.getOrg_abreviation()
	        String emailBody,
	        String emailSubject,
	        String adminOnly,
	        String userFileOrg) {

	    if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) return;

	    try {
	        if ("o".equalsIgnoreCase(adminOnly)) {
	            LOGGER.info("Async email Admin only for user: {}", currentUser);
	            MimeMessage msg = javaMailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	            helper.setFrom(email_address);
	            helper.setSubject(emailSubject);

	            Set<String> bccRecipients = new HashSet<>();
	            if (email_address_to_1 != null) {
	                if (email_address_to_1.contains(";")) {
	                    Collections.addAll(bccRecipients, email_address_to_1.split(";"));
	                } else {
	                    bccRecipients.add(email_address_to_1);
	                }
	            }
	            if (!bccRecipients.isEmpty()) helper.setBcc(bccRecipients.toArray(new String[0]));
	            helper.setText(emailBody, true);
	            javaMailSender.send(msg);
	            LOGGER.info("Async mail sent successfully");

	        } else {
	            LOGGER.info("Async email for user: {}", currentUser);

	            Set<Mail_Bean> setEmail = new HashSet<>();
	            Set<Mail_Bean> setEmailOrg = new HashSet<>();
	            Set<Mail_Bean> setEmailUser = new HashSet<>();

	            MimeMessage msg = javaMailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	            helper.setFrom(email_address);
	            helper.setSubject(emailSubject);

	            if (userFileOrg.contains("f") && fuzzyFileSelected != null) {
	                Files f1 = fService.getFilesByCode(fuzzyFileSelected.getCodeFile());
	                if (f1 != null) setEmail = f1.getSetEmail();
	            }
	            if (userFileOrg.contains("o")) {
	                Organisme o1 = oService.getOrganismeByUsernameNew(currentUser); //  String
	                if (o1 != null) setEmailOrg = o1.getSetEmailBA();
	            }
	            if (userFileOrg.contains("u")) {
	                User u1 = userService.getUserEmailsByUsername(currentUser); //  String
	                if (u1 != null) setEmailUser = u1.getSetEmail();
	            }

	            // To — email user direct
	            if (emailUser != null && !emailUser.equalsIgnoreCase("n")) { //  String
	                if (emailUser.contains(";")) {
	                    helper.setTo(emailUser.split(";"));
	                } else {
	                    helper.setTo(emailUser);
	                }
	            }

	            // CC
	            Set<String> ccEmails = new HashSet<>();
	            if (!setEmail.isEmpty()) {
	                setEmail.stream().map(Mail_Bean::getEmailId).forEach(ccEmails::add);
	            }
	            if (!setEmailUser.isEmpty()) {
	                setEmailUser.stream().map(Mail_Bean::getEmailId).forEach(ccEmails::add);
	            }
	            if (!ccEmails.isEmpty()) helper.setCc(ccEmails.toArray(new String[0]));

	            // BCC
	            Set<String> bccRecipients = new HashSet<>();
	            if (email_address_to_1 != null) {
	                if (email_address_to_1.contains(";")) {
	                    Collections.addAll(bccRecipients, email_address_to_1.split(";"));
	                } else {
	                    bccRecipients.add(email_address_to_1);
	                }
	            }
	            if (!setEmailOrg.isEmpty()) {
	                setEmailOrg.stream().map(Mail_Bean::getEmailId).forEach(bccRecipients::add);
	            }
	            if (!bccRecipients.isEmpty()) helper.setBcc(bccRecipients.toArray(new String[0]));

	            helper.setText(emailBody, true);
	            helper.addInline("BA", new ClassPathResource("logo_full.png"));
	            javaMailSender.send(msg);
	            LOGGER.info("Async mail sent successfully for user: {}", currentUser);
	        }

	    } catch (Exception e) {
	        LOGGER.error("Async mail error for user {}: {}", currentUser, e.getLocalizedMessage());
	    }
	}
	

	
	
	//mail, emailAddress, emailTo,emailTo1, null, emailSubject, "n", "uf", matching, rtgs, match, sum
	public void sendRtgsComparisonEmail(String mail,
            String email_address,
            String email_address_to,
            String email_address_to_1,
            String emailBody,
            String emailSubject,
            String adminOnly,
            String userFileOrg,List<Declaration> declarations,
            RtgsTotal rtgsTotal,boolean match, BigDecimal sum) throws Exception {
		if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) {
		    return;
		}
		
		ObjectMapper objectMapper = new ObjectMapper();
	// removed 17/6/25	try {
			// Build email body
	        StringBuilder body = new StringBuilder();
	        

	        body.append("Code banque: ").append(rtgsTotal.getBankCode())
	            .append("\nDate déclaration: ").append(rtgsTotal.getDateDeclaration())
	            .append("\n\n")
	            .append(match ? "✅ MONTANTS IDENTIQUES\n" : "❌ MONTANTS DIFFÉRENTS\n")
	            .append("\nTotal RTGS: ").append(rtgsTotal.getTotalAmount())
	            .append("\nSomme Déclarations: ").append(sum)
	            .append("\n\nDéclaration(s) associée(s):\n");

	        declarations.forEach(d ->
	            body.append("- Code: ").append(d.getCodeDeclaration())
	                .append(" | Montant: ").append(d.getTotalContreValeur())
	                .append(" | Utilisateur: ").append(d.getUsername())
	                .append("\n")
	        );
			
			if ("o".equalsIgnoreCase(adminOnly)) {
	            LOGGER.info("Preparing email notification for Admin only");
//System.err.println("inside send only admin");
	            MimeMessage msg = javaMailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	            helper.setFrom(email_address);
	            helper.setSubject(emailSubject);

	            Set<String> bccRecipients = new HashSet<>();

	            if (email_address_to_1 != null) {
	                if (email_address_to_1.contains(";")) {
	                    Collections.addAll(bccRecipients, email_address_to_1.split(";"));
	                } else {
	                    bccRecipients.add(email_address_to_1);
	                }
	            }

	            if (!bccRecipients.isEmpty()) {
	                helper.setBcc(bccRecipients.toArray(new String[0]));
	            }

	            helper.setText(emailBody, true);
	            javaMailSender.send(msg);
	            LOGGER.info("Mail Sent Successfully");

	        } else {
	            LOGGER.info("Preparing email notification for declarations/users");
	           // System.err.println("Preparing email notification for declarations/users");
	            StringBuilder html = new StringBuilder();
	            html.append("<html><body>");

	            html.append("<h3>Comparaison RTGS vs Déclarations</h3>");
       

	            html.append("<p><strong>Code banque :</strong> ").append(rtgsTotal.getBankCode()).append("</p>");
	            html.append("<p><strong>Date déclaration :</strong> ").append(rtgsTotal.getDateDeclaration()).append("</p>");

	            if (match) {
	                html.append("<h4 style='color:green;'>✅ MONTANTS IDENTIQUES</h4>");
	            } else {
	                html.append("<h4 style='color:red;'>❌ MONTANTS DIFFÉRENTS</h4>");
	            }

	            html.append("<p><strong>Total RTGS :</strong> ").append(rtgsTotal.getTotalAmount()).append("<br/>")
	                .append("<strong>Total Contre Valeur Déclarations :</strong> ").append(sum).append("</p>");

	            html.append("<h4>Déclaration(s) associée(s) :</h4><ul>");
	            for (Declaration d : declarations) {
	            	html.append("<li>")
	                .append("<strong>ID:</strong> ").append(d.getId()).append("<br/>")
	                .append("<strong>Code Déclaration:</strong> ").append(d.getCodeDeclaration()).append("<br/>")
	                .append("<strong>Num Upload:</strong> ").append(d.getNumUpload()).append("<br/>")
	                .append("<strong>Nombre de Bénéficiaires:</strong> ").append(d.getNbrBeneficiaire()).append("<br/>");

	            // MontantByMonnaie
	            String montantByMonnaie = d.getMontantByMonnaie();
	            if (montantByMonnaie != null) {
	                try {
	                    Map<String, Object> monnaies = objectMapper.readValue(montantByMonnaie, new TypeReference<Map<String, Object>>() {});
	                    html.append("<strong>Montants par Monnaie:</strong> <ul>");
	                    for (Map.Entry<String, Object> entry : monnaies.entrySet()) {
	                        html.append("<li>").append(entry.getKey()).append(": ").append(entry.getValue()).append("</li>");
	                    }
	                    html.append("</ul>");
	                } catch (Exception e) {
	                    LOGGER.info("Invalid JSON in MontantByMonnaie for declaration id={}", d.getId(), e);
	                }
	            }

	            // BeneficiairesByAgence
	            String benefByAgence = d.getBeneficiairesByAgence();
	            if (benefByAgence != null) {
	                try {
	                    Map<String, Object> agences = objectMapper.readValue(benefByAgence, new TypeReference<Map<String, Object>>() {});
	                    html.append("<strong>Bénéficiaires par Agence:</strong> <ul>");
	                    for (Map.Entry<String, Object> entry : agences.entrySet()) {
	                        html.append("<li>Agence ").append(entry.getKey()).append(": ").append(entry.getValue()).append("</li>");
	                    }
	                    html.append("</ul>");
	                } catch (Exception e) {
	                    LOGGER.info("Invalid JSON in BeneficiairesByAgence for declaration id={}", d.getId(), e);
	                }
	            }

	            html.append("<strong>Total Contre Valeur:</strong> ").append(d.getTotalContreValeur()).append("<br/>")
	                .append("<strong>Code Banque:</strong> ").append(d.getCodeBank()).append("<br/>")
	                .append("<strong>Date Déclaration:</strong> ").append(d.getDateDeclaration()).append("<br/>")
	                .append("<strong>Date/Heure Upload:</strong> ").append(d.getDateTimeUpDeclaration()).append("<br/>")
	                .append("<strong>Fichier Uploadé:</strong> ").append(d.getFilename()).append("<br/>")
	                .append("<strong>Utilisateur:</strong> ").append(d.getUsername())
	                .append("</li><br/>");
	        }
	        html.append("</ul>");



	            html.append("<p>Merci de vérifier les montants ou de contacter votre interlocuteur en cas de doute.</p>");

	            html.append("</body></html>");

	            Set<String> ccEmails = new HashSet<>();
	            Set<String> bccEmails = new HashSet<>();

	            for (Declaration declaration : declarations) {
	                //System.err.println("inside declarat , mail service");
	            	if (userFileOrg.contains("f")) {
	                    //System.err.println("");
	            		Files file = fService.getFilesByCode(declaration.getCodeDeclaration());
	            		 //System.err.println("");
	                    if (file != null) {
	                    	 //System.err.println("");
	                    	Set<Mail_Bean> setEmail = file.getSetEmail();
	                        ccEmails.addAll(setEmail.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
	                    }
	                }

	                if (userFileOrg.contains("o")) {
	                	 //System.err.println("");
	                	Organisme org = oService.getOrganismeByUsernameNew(declaration.getUsername());
	                	 //System.err.println("");
	                    if (org != null) {
	                    	 //System.err.println("");
	                    	Set<Mail_Bean> setEmailOrg = org.getSetEmailBA();
	                        bccEmails.addAll(setEmailOrg.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
	                    }
	                }

	                if (userFileOrg.contains("u")) {
	                	 //System.err.println("");
	                	User user = userService.getUserEmailsByUsername(declaration.getUsername());
	                	 //System.err.println("");
	                    if (user != null) {
	                    	 //System.err.println("");
	                    	Set<Mail_Bean> setEmailUser = user.getSetEmail();
	                        ccEmails.addAll(setEmailUser.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
	                    }
	                }
	            }

	            MimeMessage msg = javaMailSender.createMimeMessage();
	            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	            helper.setFrom(email_address);
	            helper.setSubject(emailSubject);

	            // Add static BCC
	            if (email_address_to_1 != null) {
	            	 //System.err.println("");
	            	if (email_address_to_1.contains(";")) {
	                	 //System.err.println("");
	                	Collections.addAll(bccEmails, email_address_to_1.split(";"));
	                } else {
	                	 //System.err.println("");
	                	bccEmails.add(email_address_to_1);
	                }
	            }

	            // To field fallback: send to yourself or system
	            helper.setTo(email_address);

	            if (!ccEmails.isEmpty()) {
	            	 //System.err.println("");
	            	helper.setCc(ccEmails.toArray(new String[0]));
	            }
	            if (!bccEmails.isEmpty()) {
	            	 //System.err.println("");
	            	helper.setBcc(bccEmails.toArray(new String[0]));
	            }

	            helper.setText(html.toString(), true);
	            helper.addInline("BA", new ClassPathResource("logo_full.png"));
	            //System.err.println("");
	            javaMailSender.send(msg);
	            //System.err.println("");
	            LOGGER.info("RTGS Notification Email Sent : " + rtgsTotal.getId());

	        }
	//  removed 17/6/25   } catch (Exception e) {
	//        LOGGER.error("Error while sending RTGS mismatch email", e);
	 //       System.err.println("");
	  //  }	
		
	}
	
		
	public void sendRtgsErrorEmail(String mail, String email_address, String email_address_to_1, String emailBody,  String emailSubject, RtgsTotal rtgsTotal) throws Exception {
			if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) return;
			
			MimeMessage msg = javaMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(msg, true);
			helper.setFrom(email_address);
			helper.setSubject(emailSubject);
			helper.setText(emailBody, true); // already passed as final HTML/text content
			
			if (email_address_to_1 != null) {
				if (email_address_to_1.contains(";")) {
				    helper.setBcc(email_address_to_1.split(";"));
				} else {
				    helper.setBcc(email_address_to_1);
				}
			}
			
			   javaMailSender.send(msg);
			   LOGGER.info("RTGS Error Email Sent: {}", rtgsTotal.getId());
			}
	
        
	public void sendEmailReminder(String mail,
		                              String email_address,
		                              String email_address_to,
		                              String email_address_to_1,
		                              String emailSubject,
		                              String adminOnly,
		                              String userFileOrg,
		                              String username,
		                              String emailBody) throws Exception {
		
		    if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) {
		        return;
		    }
		
		    if ("o".equalsIgnoreCase(adminOnly)) {
		        LOGGER.info("Preparing email notification for Admin only");
		        MimeMessage msg = javaMailSender.createMimeMessage();
		        MimeMessageHelper helper = new MimeMessageHelper(msg, true);
		        helper.setFrom(email_address);
		        helper.setSubject(emailSubject);
		
		        Set<String> bccRecipients = new HashSet<>();
		        if (email_address_to_1 != null) {
		            if (email_address_to_1.contains(";")) {
		                Collections.addAll(bccRecipients, email_address_to_1.split(";"));
		            } else {
		                bccRecipients.add(email_address_to_1);
		            }
		        }
		
		        if (!bccRecipients.isEmpty()) {
		            helper.setBcc(bccRecipients.toArray(new String[0]));
		        }
		
		        helper.setText(emailBody, true);
		        javaMailSender.send(msg);
		        LOGGER.info("Reminder Mail Sent to Admins Successfully");
		        return;
		    }
		
		    LOGGER.info("Preparing email notification reminder");
		    Set<String> ccEmails = new HashSet<>();
		    Set<String> bccEmails = new HashSet<>();
		
		    if (userFileOrg.contains("f")) {
		        Files file = fService.getFilesByCode("ALC"); // ALC = CodeDeclaration
		        if (file != null) {
		            Set<Mail_Bean> setEmail = file.getSetEmail();
		            ccEmails.addAll(setEmail.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
		        }
		    }
		
		    if (userFileOrg.contains("o")) {
		        Organisme org = oService.getOrganismeByUsernameNew(username);
		        if (org != null) {
		            Set<Mail_Bean> setEmailOrg = org.getSetEmailBA();
		            bccEmails.addAll(setEmailOrg.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
		        }
		    }
		
		    if (userFileOrg.contains("u")) {
		        User user = userService.getUserEmailsByUsername(username);
		        if (user != null) {
		            Set<Mail_Bean> setEmailUser = user.getSetEmail();
		            ccEmails.addAll(setEmailUser.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
		        }
		    }
		
		    // Static BCC
		    if (email_address_to_1 != null) {
		        if (email_address_to_1.contains(";")) {
		            Collections.addAll(bccEmails, email_address_to_1.split(";"));
		        } else {
		            bccEmails.add(email_address_to_1);
		        }
		    }
		
		    MimeMessage msg = javaMailSender.createMimeMessage();
		    MimeMessageHelper helper = new MimeMessageHelper(msg, true);
		    helper.setFrom(email_address);
		    helper.setSubject(emailSubject);
		    helper.setTo(email_address);
		
		    if (!ccEmails.isEmpty()) {
		        helper.setCc(ccEmails.toArray(new String[0]));
		    }
		    if (!bccEmails.isEmpty()) {
		        helper.setBcc(bccEmails.toArray(new String[0]));
		    }
		
		    helper.setText(emailBody, true);
		    helper.addInline("BA", new ClassPathResource("logo_full.png"));
		    javaMailSender.send(msg);
		    LOGGER.info("Reminder Email Sent for user: {}", username);
		}
	
	public void sendRtgsComparisonEmailForGroup(String mail,
            String email_address,
            String email_address_to,
            String email_address_to_1,
            String emailSubject,
            String adminOnly,
            String userFileOrg,
            List<Declaration> declarations,
            List<RtgsTotal> group,
            boolean match,
            BigDecimal sumDeclarations,String include ) throws Exception {
				if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) {
				return;
				}
				
				ObjectMapper objectMapper = new ObjectMapper();
				
				// ⚙️ On suppose que tout le groupe a le même BankCode et Date Effective
				String bankCode = group.get(0).getBankCode();
				LocalDate effectiveDate = group.get(0).getDateDeclarationReal() != null ?
				group.get(0).getDateDeclarationReal() :
				group.get(0).getDateDeclaration();
				
				StringBuilder body = new StringBuilder();
				
				body.append("Code banque: ").append(bankCode)
				.append("\nDate effective: ").append(effectiveDate)
				.append("\n\n")
				.append(match ? "✅ MONTANTS IDENTIQUES\n" : "❌ MONTANTS DIFFÉRENTS\n")
				.append("\nSomme Déclarations: ").append(sumDeclarations)
				.append("\n\nRTGS du groupe:\n");
				
				for (RtgsTotal rtgs : group) {
				body.append("- RTGS ID: ").append(rtgs.getId())
				.append(" | Montant: ").append(rtgs.getTotalAmount())
				.append("\nDate Flag: ").append(rtgs.getDateRealFlag())
				.append("\n");
				}
				
				body.append("\nDéclaration(s) associée(s):\n");
				for (Declaration d : declarations) {
				body.append("- ID: ").append(d.getId())
				.append(" | Montant: ").append(d.getTotalContreValeur())
				.append(" | Utilisateur: ").append(d.getUsername())
				.append("\n");
				}
				
				Set<String> ccEmails = new HashSet<>();
				Set<String> bccEmails = new HashSet<>();
				
			//  Special RTGS case: Fetch all MAIL_BEAN with USES='rtgs'
		        if ("rtgs".equalsIgnoreCase(adminOnly)) {
		            List<Mail_Bean> rtgsEmails = mailBeanRepo.findByUses("rtgs");
		            if (rtgsEmails != null && !rtgsEmails.isEmpty()) {
		                rtgsEmails.forEach(mb -> bccEmails.add(mb.getEmailId()));
		            }
		        } else if ("o".equalsIgnoreCase(adminOnly)) {
						MimeMessage msg = javaMailSender.createMimeMessage();
						MimeMessageHelper helper = new MimeMessageHelper(msg, true);
						helper.setFrom(email_address);
						helper.setSubject(emailSubject);
						
						Set<String> bccRecipients = new HashSet<>();
						if (email_address_to_1 != null) {
						if (email_address_to_1.contains(";")) {
						Collections.addAll(bccRecipients, email_address_to_1.split(";"));
						} else {
						bccRecipients.add(email_address_to_1);
						}
						}
						if (!bccRecipients.isEmpty()) {
						helper.setBcc(bccRecipients.toArray(new String[0]));
						}
						
						helper.setText(body.toString(), false);
						javaMailSender.send(msg);
						LOGGER.info("Mail Sent Successfully to Admins Only");
				} else {
				// Envoi complet HTML version groupe
				StringBuilder html = new StringBuilder();
				html.append("<html><body>");
				html.append("<h3>Comparaison RTGS Groupe vs Déclarations</h3>");
				
				html.append("<p><strong>Code banque :</strong> ").append(bankCode).append("</p>");
				html.append("<p><strong>Date effective :</strong> ").append(effectiveDate).append("</p>");
				
				if (match) {
				html.append("<h4 style='color:green;'>✅ MONTANTS IDENTIQUES</h4>");
				} else {
				html.append("<h4 style='color:red;'>❌ MONTANTS DIFFÉRENTS</h4>");
				}
				
				html.append("<p><strong>Somme Déclarations :</strong> ").append(sumDeclarations).append("</p>");
				
				html.append("<h4>RTGS du Groupe :</h4><ul>");
				for (RtgsTotal rtgs : group) {
				html.append("<li>ID: ").append(rtgs.getId())
				.append(" | Montant: ").append(rtgs.getTotalAmount())
				.append("</li>");
				}
				html.append("</ul>");
				
				html.append("<h4>Déclaration(s) associée(s) :</h4><ul>");
				for (Declaration d : declarations) {
				html.append("<li>")
				.append("<strong>ID Déclaration:</strong> ").append(d.getId()).append("<br/>")
				.append("<strong>Montant :</strong> ").append(d.getTotalContreValeur()).append("<br/>")
				.append("<strong>Utilisateur:</strong> ").append(d.getUsername()).append("<br/>");
				
				String montantByMonnaie = d.getMontantByMonnaie();
				if (montantByMonnaie != null) {
				try {
				Map<String, Object> monnaies = objectMapper.readValue(montantByMonnaie, new TypeReference<Map<String, Object>>() {});
				html.append("<strong>Montants par Monnaie:</strong><ul>");
				for (Map.Entry<String, Object> entry : monnaies.entrySet()) {
				html.append("<li>").append(entry.getKey()).append(": ").append(entry.getValue()).append("</li>");
				}
				html.append("</ul>");
				} catch (Exception e) {
				LOGGER.info("Invalid JSON MontantByMonnaie for declaration id={}", d.getId(), e);
				}
				}
				
				html.append("</li><br/>");
				}
				html.append("</ul>");
				html.append("<p>Merci de vérifier les montants ou de contacter votre interlocuteur en cas de doute.</p>");
				html.append("</body></html>");
				
				
				
				for (Declaration declaration : declarations) {
				if (userFileOrg.contains("f")) {
				Files file = fService.getFilesByCode(declaration.getCodeDeclaration());
				if (file != null) {
				Set<Mail_Bean> setEmail = file.getSetEmail();
				// removed 25/7/25 ccEmails.addAll(setEmail.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
				
				      if (setEmail != null && !setEmail.isEmpty()) {
				    	  Set<String> filtered = setEmail.stream()
				    			  .map(Mail_Bean::getEmailId)
				    			  .filter(mailId -> {
				    			      if ("o".equalsIgnoreCase(include)) {
				    			          return true;
				    			      } else {
				    			          return mailId.endsWith("@bank-of-algeria.dz");
				    			      }
				    			  })
				    			  .collect(Collectors.toSet());
				    			  ccEmails.addAll(filtered);
				    	  
				      }
				
				}
				}
				
				if (userFileOrg.contains("o")) {
				Organisme org = oService.getOrganismeByUsernameNew(declaration.getUsername());
				if (org != null) {
				Set<Mail_Bean> setEmailOrg = org.getSetEmailBA();
				// removed 25/7/25 bccEmails.addAll(setEmailOrg.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
					if (setEmailOrg != null && !setEmailOrg.isEmpty()) {
						Set<String> filteredOrg = setEmailOrg.stream()
								.map(Mail_Bean::getEmailId)
								.filter(mailId -> {
								    if ("o".equalsIgnoreCase(include)) {
								        return true;
								    } else {
								        return mailId.endsWith("@bank-of-algeria.dz");
								    }
								})
								.collect(Collectors.toSet());
								bccEmails.addAll(filteredOrg);
					}
				
				}
				}
				
				if (userFileOrg.contains("u")) {
				User user = userService.getUserEmailsByUsername(declaration.getUsername());
				if (user != null) {
				Set<Mail_Bean> setEmailUser = user.getSetEmail();
				// removed 25/7/25 ccEmails.addAll(setEmailUser.stream().map(Mail_Bean::getEmailId).collect(Collectors.toSet()));
				    if(setEmailUser != null && !setEmailUser.isEmpty()) {
				    	Set<String> filteredUser = setEmailUser.stream()
				    			.map(Mail_Bean::getEmailId)
				    			.filter(mailId -> {
				    			    if ("o".equalsIgnoreCase(include)) {
				    			        return true;
				    			    } else {
				    			        return mailId.endsWith("@bank-of-algeria.dz");
				    			    }
				    			})
				    			.collect(Collectors.toSet());
				    			ccEmails.addAll(filteredUser);
				    }
				
				}
				}
				}
				
				MimeMessage msg = javaMailSender.createMimeMessage();
				MimeMessageHelper helper = new MimeMessageHelper(msg, true);
				helper.setFrom(email_address);
				helper.setSubject(emailSubject);
				helper.setTo(email_address);
				
				if (email_address_to_1 != null) {
				if (email_address_to_1.contains(";")) {
				Collections.addAll(bccEmails, email_address_to_1.split(";"));
				} else {
				bccEmails.add(email_address_to_1);
				}
				}
				
				if (!ccEmails.isEmpty()) {
				helper.setCc(ccEmails.toArray(new String[0]));
				}
				if (!bccEmails.isEmpty()) {
				helper.setBcc(bccEmails.toArray(new String[0]));
				}
				
				helper.setText(html.toString(), true);
				helper.addInline("BA", new ClassPathResource("logo_full.png"));
				javaMailSender.send(msg);
				LOGGER.info("RTGS Group Notification Email Sent");
				}
				}
	
	public void sendGlobalRtgsReportEmail(
	        String mail,
	        String email_address,
	        String email_address_to_1,
	        String emailSubject,
	        String adminOnly,
	        String htmlBody,
	        File pdfAttachment,Map<String, List<Declaration>> matchedDeclarations) throws Exception {

	    if (mail == null || mail.equalsIgnoreCase("n") || email_address == null) {
	        return;
	    }

	    Set<String> bccEmails = new HashSet<>();
	    Set<String> ccEmails = new HashSet<>();

	 // Normalize and split flags (e.g., "RTGS,a,ufo" → ["rtgs","a","ufo"])
	    Set<String> flags = Arrays.stream(
	            Optional.ofNullable(adminOnly).orElse("")
	                    .toLowerCase().split(","))
	            .map(String::trim)
	            .filter(f -> !f.isEmpty())
	            .collect(Collectors.toSet());

	    // ---- 1. Handle RTGS admin emails ----
	    if (flags.contains("rtgs")) {
	        List<Mail_Bean> rtgsEmails = mailBeanRepo.findByUses("rtgs");
	        if (rtgsEmails != null && !rtgsEmails.isEmpty()) {
	            rtgsEmails.forEach(mb -> bccEmails.add(mb.getEmailId()));
	        }
	    }

	    // ---- 2. Handle classical admin-only ("a") ----
	    if (flags.contains("a") && email_address_to_1 != null) {
	        if (email_address_to_1.contains(";")) {
	            Collections.addAll(bccEmails, email_address_to_1.split(";"));
	        } else {
	            bccEmails.add(email_address_to_1);
	        }
	    }

	    // Gather emails for all declarations in the matched groups _ old method - ---> we Correction — collecter d'abord, charger en une requête :  added 02/03/26
    	
    	// Collecter tous les identifiants en une seule passe
    	Set<String> usernames = matchedDeclarations.values().stream()
    	    .flatMap(List::stream)
    	    .map(Declaration::getUsername)
    	    .collect(Collectors.toSet());

    	Set<String> fileCodes = matchedDeclarations.values().stream()
    	    .flatMap(List::stream)
    	    .map(Declaration::getCodeDeclaration)
    	    .collect(Collectors.toSet());

    	// 1 requête pour les users, 1 pour les files, 1 pour les organismes
    	Map<String, User> userMap = userService.getUsersEmailsByUsernames(usernames)
    	    .stream().collect(Collectors.toMap(User::getUsername, u -> u));

    	Map<String, Files> fileMap = fService.getFilesByCodesWithEmail(fileCodes)
    	    .stream().collect(Collectors.toMap(Files::getCodeFile, f -> f));
    	
    	// Pour l'organisme : un username → un organisme
    	// On construit la map à partir du premier user trouvé dans setUsers
    	Map<String, Organisme> orgMap = new HashMap<>();
    	oService.getOrganismesByUsernames(usernames).forEach(o ->
    	    o.getSetUsers().forEach(u ->
    	        orgMap.putIfAbsent(u.getUsername(), o)
    	    )
    	);
	 // ---- 3. Handle combinations (u, f, ufo, uf) ----
	    if (flags.contains("u") || flags.contains("f") || flags.contains("ufo") || flags.contains("uf") || flags.contains("o")) {
	        for (List<Declaration> groupDecls : matchedDeclarations.values()) {
	            for (Declaration decl : groupDecls) {
	                
	            	 // Emails utilisateur (flag "u")
                    if (flags.contains("u") || flags.contains("ufo") || flags.contains("uf")) {
                        User u = userMap.get(decl.getUsername());
                        if (u != null && u.getSetEmail() != null) {
                            u.getSetEmail().stream()
                                .map(Mail_Bean::getEmailId)
                                .forEach(ccEmails::add);
                        }
                    }

                    // Emails fichier (flag "f")
                    if (flags.contains("f") || flags.contains("ufo") || flags.contains("uf")) {
                        Files f = fileMap.get(decl.getCodeDeclaration());
                        if (f != null && f.getSetEmail() != null) {
                            f.getSetEmail().stream()
                                .map(Mail_Bean::getEmailId)
                                .forEach(ccEmails::add);
                        }
                    }

                    // Emails organisme (flag "o")
                    if (flags.contains("ufo") || flags.contains("o")) {
                        Organisme o = orgMap.get(decl.getUsername());
                        if (o != null && o.getSetEmailBA() != null) {
                            o.getSetEmailBA().stream()
                                .map(Mail_Bean::getEmailId)
                                .forEach(bccEmails::add);
                        }
                    }
	            	
	            	// User emails            	
	            	if (flags.contains("u") || flags.contains("ufo") || flags.contains("uf")) {
	                   // removed 02/03/26  ccEmails.addAll(fetchUserEmails(decl));  // → 1 requête BD par déclaration
	                }
	                // File emails
	                if (flags.contains("f") || flags.contains("ufo") || flags.contains("uf")) {
	                  // removed 02/03/26   ccEmails.addAll(fetchFileEmails(decl));  // → 1 requête BD par déclaration
	                }
	                // Organisme emails
	                if (flags.contains("ufo") || flags.contains("o")) {
	                    // removed 02/03/26  bccEmails.addAll(fetchOrganismeEmails(decl));// → 1 requête BD par déclaration
	                }
	            }
	        }
	    }

	    MimeMessage msg = javaMailSender.createMimeMessage();
	    MimeMessageHelper helper = new MimeMessageHelper(msg, true);
	    helper.setFrom(email_address);
	    helper.setTo(email_address);
	    helper.setSubject(emailSubject);
	    helper.setText(htmlBody, true);

	    if (!bccEmails.isEmpty()) {
	        helper.setBcc(bccEmails.toArray(new String[0]));
	    }

	    if (pdfAttachment != null && pdfAttachment.exists()) {
	        helper.addAttachment(pdfAttachment.getName(), pdfAttachment);
	    }

	    javaMailSender.send(msg);
	    LOGGER.info("Global RTGS report email sent with PDF");
	}

	
	public void sendPdfEmail(
	        File pdf,  Map<String, List<Declaration>> matchedDeclarations, String mail, String emailAddress,  String emailAddressTo1,String emailSubject,  String adminOnly, String userFileOrg) {

	    Set<String> ccEmails = new HashSet<>();
	    Set<String> bccEmails = new HashSet<>();

	    try {
	        //  Special RTGS case: Fetch all MAIL_BEAN with USES='rtgs'
	        if ("rtgs".equalsIgnoreCase(adminOnly)) {
	            List<Mail_Bean> rtgsEmails = mailBeanRepo.findByUses("rtgs");
	            rtgsEmails.forEach(mb -> bccEmails.add(mb.getEmailId()));
	        } 
	        else if ("o".equalsIgnoreCase(adminOnly)) {
	            addRecipients(emailAddressTo1, bccEmails);  // Admin-only mode
	        } 
	        else {
	            // Gather emails for all declarations in the matched groups _ old method - ---> we Correction — collecter d'abord, charger en une requête :
	        		        	
	        	// Collecter tous les identifiants en une seule passe
	        	Set<String> usernames = matchedDeclarations.values().stream()
	        	    .flatMap(List::stream)
	        	    .map(Declaration::getUsername)
	        	    .collect(Collectors.toSet());

	        	Set<String> fileCodes = matchedDeclarations.values().stream()
	        	    .flatMap(List::stream)
	        	    .map(Declaration::getCodeDeclaration)
	        	    .collect(Collectors.toSet());

	        	// 1 requête pour les users, 1 pour les files, 1 pour les organismes
	        	Map<String, User> userMap = userService.getUsersEmailsByUsernames(usernames)
	        	    .stream().collect(Collectors.toMap(User::getUsername, u -> u));

	        	Map<String, Files> fileMap = fService.getFilesByCodesWithEmail(fileCodes)
	        	    .stream().collect(Collectors.toMap(Files::getCodeFile, f -> f));
	        	
	        	// Pour l'organisme : un username → un organisme
	        	// On construit la map à partir du premier user trouvé dans setUsers
	        	Map<String, Organisme> orgMap = new HashMap<>();
	        	oService.getOrganismesByUsernames(usernames).forEach(o ->
	        	    o.getSetUsers().forEach(u ->
	        	        orgMap.putIfAbsent(u.getUsername(), o)
	        	    )
	        	);
	   /*   DOC GOOD      	
	        	Point d'attention sur orgMap
	        	La construction o.getSetUsers() dans la boucle forEach est safe ici uniquement parce que setUsers dans Organisme est @OneToMany(mappedBy="organisme") — c'est une relation chargée séparément. Si elle est LAZY (ce qui est le cas par défaut pour @OneToMany), elle déclencherait un N+1.
	        	Pour éviter ce problème, il faut que la requête OrganismeRepo charge aussi setUsers :
         */
	      // removed less optimal  	Map<String, Organisme> orgMap1 = oService.getOrganismesByUsernames(usernames)  .stream().collect(Collectors.toMap( o -> o.getSetUsers().iterator().next().getUsername(), o -> o));
	        	
	            for (List<Declaration> declarations : matchedDeclarations.values()) {
	                for (Declaration decl : declarations) {
	                    String flags = userFileOrg != null ? userFileOrg.toLowerCase() : "";
	                    
	                    // Emails utilisateur (flag "u")
	                    if (flags.contains("u")) {
	                        User u = userMap.get(decl.getUsername());
	                        if (u != null && u.getSetEmail() != null) {
	                            u.getSetEmail().stream()
	                                .map(Mail_Bean::getEmailId)
	                                .forEach(ccEmails::add);
	                        }
	                    }

	                    // Emails fichier (flag "f")
	                    if (flags.contains("f")) {
	                        Files f = fileMap.get(decl.getCodeDeclaration());
	                        if (f != null && f.getSetEmail() != null) {
	                            f.getSetEmail().stream()
	                                .map(Mail_Bean::getEmailId)
	                                .forEach(ccEmails::add);
	                        }
	                    }

	                    // Emails organisme (flag "o")
	                    if (flags.contains("o")) {
	                        Organisme o = orgMap.get(decl.getUsername());
	                        if (o != null && o.getSetEmailBA() != null) {
	                            o.getSetEmailBA().stream()
	                                .map(Mail_Bean::getEmailId)
	                                .forEach(bccEmails::add);
	                        }
	                    }
	                
	                    
	                    
	                    if (flags.contains("u")) {
	                       // removed 02/03/26  ccEmails.addAll(fetchUserEmails(decl));// → 1 requête BD par déclaration
	                    }
	                    if (flags.contains("f")) {
	                    	// removed 02/03/26 ccEmails.addAll(fetchFileEmails(decl));// → 1 requête BD par déclaration
	                    }
	                    if (flags.contains("o")) {
	                    	// removed 02/03/26 bccEmails.addAll(fetchOrganismeEmails(decl));// → 1 requête BD par déclaration
	                    }
	                }
	            }
	            // Include admin recipients when 'o' is in flags
	            if (userFileOrg != null && userFileOrg.toLowerCase().contains("o")) {
	                addRecipients(emailAddressTo1, bccEmails);
	            }
	        }

	        // 🔹 Compose and send email
	        MimeMessage msg = javaMailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(msg, true);

	        helper.setFrom(mail);
	        helper.setTo(emailAddress);
	        helper.setSubject(emailSubject);
	        helper.setText("Veuillez trouver ci-joint le rapport RTGS.", false);

	        if (!ccEmails.isEmpty()) helper.setCc(ccEmails.toArray(new String[0]));
	        if (!bccEmails.isEmpty()) helper.setBcc(bccEmails.toArray(new String[0]));

	        // Attach the PDF
	        helper.addAttachment(pdf.getName(), pdf);

	        helper.addInline("BA", new ClassPathResource("logo_full.png"));

	        javaMailSender.send(msg);
	        LOGGER.info("RTGS PDF Email sent successfully. AdminOnly={}, UserFileOrg={}", adminOnly, userFileOrg);

	    } catch (Exception e) {
	        LOGGER.error("Failed to send RTGS PDF Email: {}", e.getMessage(), e);
	    }
	}
	
	//  Utility: Parse a semicolon-separated string of emails
	private void addRecipients(String emails, Set<String> target) {
	    if (emails != null && !emails.trim().isEmpty()) {
	        if (emails.contains(";")) {
	            Collections.addAll(target, emails.split(";"));
	        } else {
	            target.add(emails);
	        }
	    }
	}
	private Set<String> fetchUserEmails(Declaration declaration) {
	    User user = userService.getUserEmailsByUsername(declaration.getUsername());
	    return (user != null && user.getSetEmail() != null)
	            ? user.getSetEmail().stream()
	                  .map(Mail_Bean::getEmailId)
	                  .collect(Collectors.toSet())
	            : Collections.emptySet(); //Set.of();
	}

	//  Fetch file emails for flag "f"
	private Set<String> fetchFileEmails(Declaration declaration) {
	    Files file = fService.getFilesByCode(declaration.getCodeDeclaration());
	    return (file != null && file.getSetEmail() != null)
	            ? file.getSetEmail().stream()
	                  .map(Mail_Bean::getEmailId)
	                  .collect(Collectors.toSet())
	            : Collections.emptySet(); //Set.of();
	}

	//  Fetch organisme emails for flag "o"
	private Set<String> fetchOrganismeEmails(Declaration declaration) {
	    Organisme org = oService.getOrganismeByUsernameNew(declaration.getUsername());
	    return (org != null && org.getSetEmailBA() != null)
	            ? org.getSetEmailBA().stream()
	                  .map(Mail_Bean::getEmailId)
	                  .collect(Collectors.toSet())
	            : Collections.emptySet(); //Set.of();
	}

	//  utilise mailExecutor — pas uploadExecutor
	@Async("mailExecutor")
	public void sendValidationNotificationAsync_old_PROD(TableUpload tUp, String validation, 
            String messageAfter, String messageObjet,
            String code_File_Event, String emailFrom,
            String emailBcc, String emailValiderSender,
            String mailParam, String cachedBank,String userName) {


        if (mailParam == null || mailParam.equalsIgnoreCase("n") || emailFrom == null) return;

        try {
            MimeMessage msg = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
            helper.setFrom(emailFrom);
          // REMOVED 07/06/26   helper.setSubject(tUp.getBank()+" -- "+cachedBank + " -- "+userName+ " -- " + LocalDate.now() + "-- " + messageObjet);
            helper.setSubject(
                    tUp.getBank()                                    // code banque (001)
                    + " — " + (cachedBank != null ? cachedBank : "") // nom banque
                    + " — " + (userName != null ? userName : "")     // utilisateur
                    + " — " + LocalDate.now()
                    + " — " + messageObjet
                );

         // removed 27/04/26    if (emailBcc != null) helper.setBcc(emailBcc);
         // ─── BCC fixe (emailBcc) ──────────────────────────────────────
            Set<String> bccEmails = new HashSet<>();
            if (emailBcc != null && !emailBcc.trim().isEmpty()) {
                bccEmails.addAll(splitEmails(emailBcc));
            }

            // emails fichier
			/*
			 * Files f1 = fService.getFilesByCode(code_File_Event); if (f1 != null &&
			 * !f1.getSetEmail().isEmpty()) { String[] bcc = f1.getSetEmail().stream()
			 * .map(Mail_Bean::getEmailId).toArray(String[]::new); helper.setBcc(bcc); }
			 */
            // ─── BCC fichier (remplace fService.getFilesByCode + getSetEmail) ──
            Set<String> fileEmails = getEmailsByFile(code_File_Event);
            bccEmails.addAll(fileEmails);
            LOGGER.info("Validation mail FILE BCC count: {}", fileEmails.size());

            // email organisme
            // ─── BCC organisme (remplace oService.getOrganismeByUsernameNew) ──
            Set<String> orgEmails = getEmailsByOrg(tUp.getUsername());
            bccEmails.addAll(orgEmails);
            LOGGER.info("Validation mail ORG BCC count: {}", orgEmails.size());

            if (!bccEmails.isEmpty()) {
                helper.setBcc(bccEmails.toArray(new String[0]));
            }
            
			/*
			 * Organisme o1 = oService.getOrganismeByUsernameNew(tUp.getUsername()); if (o1
			 * != null && !o1.getSetEmailBA().isEmpty()) { String[] bcc =
			 * o1.getSetEmailBA().stream()
			 * .map(Mail_Bean::getEmailId).toArray(String[]::new); helper.setBcc(bcc); }
			 */

            // email user (validation ou rejet)
         // ─── TO + CC user (validation ou rejet) ──────────────────────
            boolean sendToUser = ("o".equalsIgnoreCase(validation)
                                  && "o".equalsIgnoreCase(emailValiderSender))
                              || "r".equalsIgnoreCase(validation);

            if (sendToUser) {
                // TO : email direct de l'utilisateur via JdbcTemplate
                String userEmail = getUserDirectEmail(tUp.getUsername());
                if (userEmail != null && !userEmail.equalsIgnoreCase("n")) {
                    String[] to = userEmail.contains(";")
                        ? userEmail.split(";")
                        : new String[]{userEmail};
                    helper.setTo(to);
                }
                // CC : emails liés à l'utilisateur (table email_user)
                Set<String> userCcEmails = getEmailsByUser(tUp.getUsername());
                if (!userCcEmails.isEmpty()) {
                    helper.setCc(userCcEmails.toArray(new String[0]));
                    LOGGER.info("Validation mail USER CC count: {}", userCcEmails.size());
                }
            }
			/*
			 * if ("o".equalsIgnoreCase(validation) &&
			 * "o".equalsIgnoreCase(emailValiderSender) || "r".equalsIgnoreCase(validation))
			 * { User u1 = userService.getUserEmailsByUsername(tUp.getUsername()); if (u1 !=
			 * null && u1.getEmail1() != null && !u1.getEmail1().equalsIgnoreCase("n")) {
			 * String[] to = u1.getEmail1().contains(";") ? u1.getEmail1().split(";") : new
			 * String[]{u1.getEmail1()}; helper.setTo(to); if (!u1.getSetEmail().isEmpty())
			 * { String[] cc = u1.getSetEmail().stream()
			 * .map(Mail_Bean::getEmailId).toArray(String[]::new); helper.setCc(cc); } } }
			 */

            // removed 17/03/26 helper.setText("<img src='cid:BA'/><h2>le fichier : " + tUp.getFilename()+ " envoyé le : " + tUp.getDateUpload()+ " a généré un message : " + messageAfter, true);
            
            String emailBody;
            if ("green".equals(tUp.getEtatUpload())) {
                emailBody = buildValidationEmailBody(tUp, messageAfter, "Traité", "#0F6E56", "#E1F5EE", false);
            } else if ("red".equals(tUp.getEtatUpload())) {
                emailBody = buildValidationEmailBody(tUp, messageAfter, "Rejeté", "#993C1D", "#FAECE7", true);
            } else {
                emailBody = buildValidationEmailBody(tUp, messageAfter, "Téléversé", "#185FA5", "#E6F1FB", false);
            }

            helper.setText(emailBody, true);
            
            helper.addInline("BA", new ClassPathResource("logo_full.png"));

            javaMailSender.send(msg);
            LOGGER.info("Mail sent for {} validation={}", tUp.getFilename(), validation);

        } catch (Exception e) {
            LOGGER.error("Mail error for {}: {}", tUp.getFilename(), e.getLocalizedMessage());
        }
    
	}
	
	
	@Async("mailExecutor")
	
	/*
	 * @Retryable( retryFor = { MailException.class, RuntimeException.class }, //
	 * only retry real send failures, removed Exception retryFor = { Exception.class
	 * }, maxAttempts = 3, backoff = @Backoff(delay = 2000, multiplier = 2.0) )
	 */
	public void sendValidationNotificationAsync_last_before_Retryable(
	        TableUpload tUp,
	        String validation,
	        String messageAfter,
	        String messageObjet,
	        String code_File_Event,
	        String emailFrom,
	        String emailBcc,
	        String emailValiderSender,
	        String mailParam,
	        String cachedBank,
	        String userName) {   // removed 09/06/26 throws Exception
	 
	    LOGGER.info("VALIDATION MAIL START user={} validation={} file={}",
	            userName, validation,
	            tUp != null ? tUp.getFilename() : "NULL");
	 
	    // ── 1. Guard: tUp null ───────────────────────────────────────────────
	    if (tUp == null) {
	        LOGGER.error("VALIDATION MAIL SKIP - tUp is null. user={}", userName);
	        return;
	    }
	 
	    // ── 2. Guard: mail flag disabled ─────────────────────────────────────
	    if (mailParam == null || "n".equalsIgnoreCase(mailParam)) {
	        LOGGER.info("VALIDATION MAIL SKIP - mail flag disabled. user={} file={}",
	                userName, tUp.getFilename());
	        return;
	    }
	 
	    // ── 3. Guard: From address presence ──────────────────────────────────
	    if (emailFrom == null || emailFrom.trim().isEmpty()) {
	        LOGGER.warn("VALIDATION MAIL SKIP - sender address missing. user={} file={}",
	                userName, tUp.getFilename());
	        return;
	    }
	 
	    // ── 4. Guard: From address format ────────────────────────────────────
	    String fromAddress = emailFrom.trim();
	    if (!isValidEmail(fromAddress)) {
	        LOGGER.error("VALIDATION MAIL SKIP - invalid sender address [{}]. user={} file={}",
	                fromAddress, userName, tUp.getFilename());
	        return;
	    }
	 
	   try {
	 
	        // ── 5. Null-safe subject parts ───────────────────────────────────
	        String bankCode  = tUp.getBank()    != null ? tUp.getBank()    : "";
	        String bankName  = cachedBank       != null ? cachedBank        : "";
	        String userPart  = userName         != null ? userName          : "";
	        String objetPart = messageObjet     != null ? messageObjet      : "(sans objet)";
	        if (messageObjet == null || messageObjet.trim().isEmpty()) {
	            LOGGER.warn("VALIDATION MAIL - messageObjet null/empty, fallback used. user={}", userName);
	        }
	 
	        String subject = bankCode
	                + " \u2014 " + bankName
	                + " \u2014 " + userPart
	                + " \u2014 " + LocalDate.now()
	                + " \u2014 " + objetPart;
	 
	        // ── 6. Null-safe body input ──────────────────────────────────────
	        String safeMessageAfter = (messageAfter != null) ? messageAfter : "";
	 
	        // ── 7. Build MIME message ────────────────────────────────────────
	        
	        MimeMessage       msg    = javaMailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
	 
	        helper.setFrom(fromAddress);
	        helper.setSubject(subject);
	 
	        // ── 8. BCC: fixed address + file emails + org emails ─────────────
	        Set<String> bccRaw = new HashSet<>();
	 
	        if (emailBcc != null && !emailBcc.trim().isEmpty()) {
	            bccRaw.addAll(splitEmails(emailBcc));
	        }
	 
	        Set<String> fileEmails = getEmailsByFile(code_File_Event);
	        bccRaw.addAll(fileEmails);
	        LOGGER.info("VALIDATION MAIL FILE BCC count={} file={}", fileEmails.size(), tUp.getFilename());
	 
	        Set<String> orgEmails = getEmailsByOrg(tUp.getUsername());
	        bccRaw.addAll(orgEmails);
	        LOGGER.info("VALIDATION MAIL ORG BCC count={} user={}", orgEmails.size(), tUp.getUsername());
	 
	        String[] bcc = sanitizeAddresses(bccRaw, "BCC", null);
	        if (bcc.length > 0) {
	            helper.setBcc(bcc);
	        } else {
	            LOGGER.warn("VALIDATION MAIL - BCC list is empty after sanitize. file={}", tUp.getFilename());
	        }
	 
	        // ── 9. TO + CC: only for validation/rejection sent to user ───────
	        String[] toRecipients = new String[0];
	 
	        boolean sendToUser = ("o".equalsIgnoreCase(validation)
	                                && "o".equalsIgnoreCase(emailValiderSender))
	                          || "r".equalsIgnoreCase(validation);
	 
	        if (sendToUser) {
	 
	            // TO: direct user email from USERS.EMAIL1
	            String userEmail = getUserDirectEmail(tUp.getUsername());
	 
	            if (userEmail != null && !"n".equalsIgnoreCase(userEmail.trim())) {
	                toRecipients = sanitizeAddresses(
	                        Arrays.asList(userEmail.split(";")), "TO", null);
	 
	                if (toRecipients.length > 0) {
	                    helper.setTo(toRecipients);
	                    LOGGER.info("VALIDATION MAIL TO set: {} user={}",
	                            Arrays.toString(toRecipients), tUp.getUsername());
	                } else {
	                    LOGGER.warn("VALIDATION MAIL TO - userEmail present but no valid address. "
	                            + "userEmail=[{}] user={}", userEmail, tUp.getUsername());
	                }
	            } else {
	                LOGGER.info("VALIDATION MAIL TO skipped (null or 'n'). user={}", tUp.getUsername());
	            }
	 
	            // CC: emails linked to user in EMAIL_USER table
	            Set<String> userCcRaw = getEmailsByUser(tUp.getUsername());
	            String[] cc = sanitizeAddresses(userCcRaw, "CC", null);
	            if (cc.length > 0) {
	                helper.setCc(cc);
	                LOGGER.info("VALIDATION MAIL CC count={} user={}", cc.length, tUp.getUsername());
	            }
	        }
	 
	        // ── 10. Final guard: at least one recipient ──────────────────────
	        if (toRecipients.length == 0 && bcc.length == 0) {
	            LOGGER.warn("VALIDATION MAIL SKIP - no valid recipient (TO/BCC both empty). "
	                    + "user={} file={}", userName, tUp.getFilename());
	            return;
	        }
	 
	        LOGGER.info("VALIDATION MAIL SEND TO={} BCC={} file={}",
	                Arrays.toString(toRecipients), Arrays.toString(bcc), tUp.getFilename());
	 
	        // ── 11. Body ─────────────────────────────────────────────────────
	        String emailBody;
	        if ("green".equals(tUp.getEtatUpload())) {
	            emailBody = buildValidationEmailBody(tUp, safeMessageAfter, "Traité",   "#0F6E56", "#E1F5EE", false);
	        } else if ("red".equals(tUp.getEtatUpload())) {
	            emailBody = buildValidationEmailBody(tUp, safeMessageAfter, "Rejeté",   "#993C1D", "#FAECE7", true);
	        } else {
	            emailBody = buildValidationEmailBody(tUp, safeMessageAfter, "Téléversé","#185FA5", "#E6F1FB", false);
	        }
	 
	        helper.setText(emailBody, true);
	 
	        // ── 12. Logo (non-fatal if missing) ──────────────────────────────
	        attachLogo(helper, tUp.getFilename());
	 
	        // ── 13. Send ─────────────────────────────────────────────────────
	        javaMailSender.send(msg);
	        LOGGER.info("VALIDATION MAIL DONE file={} validation={}", tUp.getFilename(), validation);
	
	 } catch (Exception e) {
	        // Full stack trace preserved — e passed as last arg
	        LOGGER.error("VALIDATION MAIL ERROR user={} file={}", userName, tUp.getFilename(), e);
	     }
	}
	
	
	@Async("mailExecutor")
	@Retryable(
	        value  = { MailException.class, RuntimeException.class },
	        maxAttempts = 3,
	        backoff   = @Backoff(delay = 2000, multiplier = 2.0)
	)
	public void sendValidationNotificationAsync(
	        TableUpload tUp,
	        String validation,
	        String messageAfter,
	        String messageObjet,
	        String code_File_Event,
	        String emailFrom,
	        String emailBcc,
	        String emailValiderSender,
	        String mailParam,
	        String cachedBank,
	        String userName) {
	 
	    LOGGER.info("VALIDATION MAIL START user={} validation={} file={}",
	            userName, validation,
	            tUp != null ? tUp.getFilename() : "NULL");
	 
	    // ── 1. SKIP guards — intentional exits, never retried ────────────────
	 
	    if (tUp == null) {
	        LOGGER.error("VALIDATION MAIL SKIP - tUp is null. user={}", userName);
	        return;
	    }
	 
	    if (mailParam == null || "n".equalsIgnoreCase(mailParam)) {
	        LOGGER.info("VALIDATION MAIL SKIP - mail flag disabled. user={} file={}",
	                userName, tUp.getFilename());
	        return;
	    }
	 
	    if (emailFrom == null || emailFrom.trim().isEmpty()) {
	        LOGGER.warn("VALIDATION MAIL SKIP - emil from address missing. user={} file={}",
	                userName, tUp.getFilename());
	        return;
	    }
	 
	    String fromAddress = emailFrom.trim();
	    if (!isValidEmail(fromAddress)) {
	        LOGGER.error("VALIDATION MAIL SKIP - invalid sender address [{}]. user={} file={}",
	                fromAddress, userName, tUp.getFilename());
	        return;
	    }
	 
	    // ── 2. Null-safe inputs — computed before try, used inside ───────────
	    String bankCode  = tUp.getBank() != null ? tUp.getBank() : "";
	    String bankName  = cachedBank    != null ? cachedBank     : "";
	    String userPart  = userName      != null ? userName       : "";
	    String objetPart = (messageObjet != null && !messageObjet.trim().isEmpty())
	                       ? messageObjet : "(sans objet)";
	 
	    if (messageObjet == null || messageObjet.trim().isEmpty()) {
	        LOGGER.warn("VALIDATION MAIL - messageObjet null/empty, fallback used. user={}", userName);
	    }
	 
	    String subject = bankCode
	            + " \u2014 " + bankName
	            + " \u2014 " + userPart
	            + " \u2014 " + LocalDate.now()
	            + " \u2014 " + objetPart;
	 
	    String safeMessageAfter = (messageAfter != null) ? messageAfter : "";
	 
	    // ── 3. ONE try/catch — wraps everything from message creation to send ─
	    try {
	 
	        MimeMessage       msg    = javaMailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
	 
	        helper.setFrom(fromAddress);
	        helper.setSubject(subject);
	 
	        // ── 4. BCC: fixed + file + org ───────────────────────────────────
	        Set<String> bccRaw = new HashSet<>();
	 
	        if (emailBcc != null && !emailBcc.trim().isEmpty()) {
	            bccRaw.addAll(splitEmails(emailBcc));
	        }
	 
	        Set<String> fileEmails = getEmailsByFile(code_File_Event);
	        bccRaw.addAll(fileEmails);
	        LOGGER.info("VALIDATION MAIL FILE BCC count={} file={}",
	                fileEmails.size(), tUp.getFilename());
	 
	        Set<String> orgEmails = getEmailsByOrg(tUp.getUsername());
	        bccRaw.addAll(orgEmails);
	        LOGGER.info("VALIDATION MAIL ORG BCC count={} user={}",
	                orgEmails.size(), tUp.getUsername());
	 
	        String[] bcc = sanitizeAddresses(bccRaw, "BCC", null);
	        if (bcc.length > 0) {
	            helper.setBcc(bcc);
	        } else {
	            LOGGER.warn("VALIDATION MAIL - BCC empty after sanitize. file={}", tUp.getFilename());
	        }
	 
	        // ── 5. TO + CC — only for validated/rejected sends to user ───────
	        String[] toRecipients = new String[0];
	 
	        boolean sendToUser = ("o".equalsIgnoreCase(validation)
	                                && "o".equalsIgnoreCase(emailValiderSender))
	                          || "r".equalsIgnoreCase(validation);
	 
	        if (sendToUser) {
	 
	            String userEmail = getUserDirectEmail(tUp.getUsername());
	 
	            if (userEmail != null && !"n".equalsIgnoreCase(userEmail.trim())) {
	                toRecipients = sanitizeAddresses(
	                        Arrays.asList(userEmail.split(";")), "TO", null);
	 
	                if (toRecipients.length > 0) {
	                    helper.setTo(toRecipients);
	                    LOGGER.info("VALIDATION MAIL TO set: {} user={}",
	                            Arrays.toString(toRecipients), tUp.getUsername());
	                } else {
	                    LOGGER.warn("VALIDATION MAIL TO - no valid address. userEmail=[{}] user={}",
	                            userEmail, tUp.getUsername());
	                }
	            } else {
	                LOGGER.info("VALIDATION MAIL TO skipped (null or 'n'). user={}", tUp.getUsername());
	            }
	 
	            String[] cc = sanitizeAddresses(
	                    getEmailsByUser(tUp.getUsername()), "CC", null);
	            if (cc.length > 0) {
	                helper.setCc(cc);
	                LOGGER.info("VALIDATION MAIL CC count={} user={}", cc.length, tUp.getUsername());
	            }
	        }
	 
	        // ── 6. Final recipient guard ──────────────────────────────────────
	        if (toRecipients.length == 0 && bcc.length == 0) {
	            LOGGER.warn("VALIDATION MAIL SKIP - no valid recipient (TO/BCC empty). user={} file={}",
	                    userName, tUp.getFilename());
	            return;  // ← clean exit inside try — safe, no exception, no retry
	        }
	 
	        LOGGER.info("VALIDATION MAIL SEND TO={} BCC={} file={}",
	                Arrays.toString(toRecipients), Arrays.toString(bcc), tUp.getFilename());
	 
	        // ── 7. Body ──────────────────────────────────────────────────────
	        String emailBody;
	        if ("green".equals(tUp.getEtatUpload())) {
	            emailBody = buildValidationEmailBody(tUp, safeMessageAfter,
	                    "Traité",    "#0F6E56", "#E1F5EE", false);
	        } else if ("red".equals(tUp.getEtatUpload())) {
	            emailBody = buildValidationEmailBody(tUp, safeMessageAfter,
	                    "Rejeté",   "#993C1D", "#FAECE7", true);
	        } else {
	            emailBody = buildValidationEmailBody(tUp, safeMessageAfter,
	                    "Téléversé","#185FA5", "#E6F1FB", false);
	        }
	 
	        helper.setText(emailBody, true);
	 
	        // ── 8. Logo (non-fatal if missing) ───────────────────────────────
	        attachLogo(helper, tUp.getFilename());
	 
	        // ── 9. Send ──────────────────────────────────────────────────────
	        javaMailSender.send(msg);  // MailException (unchecked) bubbles to @Retryable if it fails
	 
	        LOGGER.info("VALIDATION MAIL DONE file={} validation={}",
	                tUp.getFilename(), validation);
	 
	    } catch (MessagingException e) {
	        // MessagingException is checked — wrap it so @Retryable can retry it.
	        // Do NOT log here — @Recover logs after all retries are exhausted.
	        throw new RuntimeException("VALIDATION MAIL BUILD ERROR file=" + tUp.getFilename(), e);
	    }
	    // MailException from javaMailSender.send() is unchecked — NOT caught here,
	    // bubbles directly to @Retryable which retries it automatically.
	}
	 
	/**
	 * Called automatically by Spring after sendValidationNotificationAsync fails
	 * maxAttempts=3 times in a row. This is the terminal failure handler.
	 * Exception e = first param (required by Spring Retry matching).
	 * Remaining params must mirror sendValidationNotificationAsync exactly, in order.
	 */


	
	/**
     * This method is automatically called by Spring if sendValidationNotificationAsync 
     * fails 3 times in a row. It inherits your original catch-block logic.
     */
    @Recover
    public void recoverValidationMailFailure(
            Exception e,
            TableUpload tUp,
            String validation,
            String messageAfter,
            String messageObjet,
            String code_File_Event,
            String emailFrom,
            String emailBcc,
            String emailValiderSender,
            String mailParam,
            String cachedBank,
            String userName) {
        
        // This preserves your exact terminal log structure with the full stack trace as the final argument
        LOGGER.error("VALIDATION MAIL FATAL ERROR - All retries exhausted. user={} file={}", 
                userName, (tUp != null) ? tUp.getFilename() : "NULL", e);
    }
	
	
    
    @Async("mailExecutor")
    @Retryable(
            value  = { MailException.class, RuntimeException.class },
            maxAttempts = 3,
            backoff   = @Backoff(delay = 5000, multiplier = 2.0)
    )
    public void sendValidationNotificationAsyncDTO(MailValidationDTO dto)  {

        LOGGER.info("VALIDATION MAIL START user={} validation={} file={}",
                dto.getUserName(), dto.getValidation(),
                dto.getTup() != null ? dto.getTup().getFilename() : "NULL");

        // ── 1. SKIP guards — intentional exits, never retried ────────────────
        if (dto.getTup() == null) {
            LOGGER.error("VALIDATION MAIL SKIP - tUp is null. user={}", dto.getUserName());
            return;
        }

        if (dto.getMailParam() == null || "n".equalsIgnoreCase(dto.getMailParam())) {
            LOGGER.info("VALIDATION MAIL SKIP - mail flag disabled. user={} file={}",
                    dto.getUserName(), dto.getTup().getFilename());
            return;
        }

        if (dto.getEmailFrom() == null || dto.getEmailFrom().trim().isEmpty()) {
            LOGGER.warn("VALIDATION MAIL SKIP - sender address missing. user={} file={}",
                    dto.getUserName(), dto.getTup().getFilename());
            return;
        }

        String fromAddress = dto.getEmailFrom().trim();
        if (!isValidEmail(fromAddress)) {
            LOGGER.error("VALIDATION MAIL SKIP - invalid sender address [{}]. user={} file={}",
                    fromAddress, dto.getUserName(), dto.getTup().getFilename());
            return;
        }

        // ── 2. Null-safe inputs ───────────────────────────────────────────────
        String bankCode  = dto.getTup().getBank() != null ? dto.getTup().getBank() : "";
        String bankName  = dto.getCachedBank()    != null ? dto.getCachedBank()    : "";
        String userPart  = dto.getUserName()      != null ? dto.getUserName()      : "";
        String objetPart = (dto.getMessageObjet() != null && !dto.getMessageObjet().trim().isEmpty())
                           ? dto.getMessageObjet() : "(sans objet)";

        if (dto.getMessageObjet() == null || dto.getMessageObjet().trim().isEmpty()) {
            LOGGER.warn("VALIDATION MAIL - messageObjet null/empty, fallback used. user={}", dto.getUserName());
        }

        String subject = bankCode
                + " \u2014 " + bankName
                + " \u2014 " + userPart
                + " \u2014 " + LocalDate.now()
                + " \u2014 " + objetPart;

        String safeMessageAfter = (dto.getMessageAfter() != null) ? dto.getMessageAfter() : "";

        // ── 3. ONE try/catch — wraps everything from message creation to send ─
        try {
            MimeMessage       msg    = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");

            helper.setFrom(fromAddress);
            helper.setSubject(subject);

            // ── 4. BCC: fixed list + file emails + org emails ────────────────
            Set<String> bccRaw = new HashSet<>();
            bccRaw.addAll(dto.getEmailAddressTo1());
            bccRaw.addAll(dto.getFileEmails());
            bccRaw.addAll(dto.getOrgEmails());

            String[] bcc = sanitizeAddresses(bccRaw, "BCC", null);
            if (bcc.length > 0) {
                helper.setBcc(bcc);
                LOGGER.info("VALIDATION MAIL BCC mapped count={} file={}", bcc.length, dto.getTup().getFilename());
            } else {
                LOGGER.warn("VALIDATION MAIL - BCC empty after sanitize. file={}", dto.getTup().getFilename());
            }

            // ── 5. TO + CC — only for validated/rejected sends to user ───────
            String[] toRecipients = new String[0];
            String[] ccRecipients = new String[0];

            boolean sendToUser = ("o".equalsIgnoreCase(dto.getValidation()) 
                                    && "o".equalsIgnoreCase(dto.getEmailValiderSender()))
                              || "r".equalsIgnoreCase(dto.getValidation());

            if (sendToUser) {
                
                // TO Processing (uses userDirectEmail)
                String userEmail = dto.getUserDirectEmail();
                if (userEmail != null && !"n".equalsIgnoreCase(userEmail.trim())) {
                    toRecipients = sanitizeAddresses(Arrays.asList(userEmail.split(";")), "TO", null);
                    
                    if (toRecipients.length > 0) {
                        helper.setTo(toRecipients);
                        LOGGER.info("VALIDATION MAIL TO set: {} user={}", 
                                Arrays.toString(toRecipients), dto.getUserName());
                    } else {
                        LOGGER.warn("VALIDATION MAIL TO - DB email1 present but invalid. email=[{}] user={}", 
                                userEmail, dto.getUserName());
                    }
                } else {
                    LOGGER.info("VALIDATION MAIL TO skipped (null or 'n' in DB email1). user={}", dto.getUserName());
                }

                // CC Processing (uses getEmailsByUser)
                ccRecipients = sanitizeAddresses(dto.getUserEmails(), "CC", null);
                if (ccRecipients.length > 0) {
                    helper.setCc(ccRecipients);
                    LOGGER.info("VALIDATION MAIL CC mapped count={} user={}", ccRecipients.length, dto.getUserName());
                }
            }

            // ── 6. Final recipient guard ──────────────────────────────────────
            if (toRecipients.length == 0 && ccRecipients.length == 0 && bcc.length == 0) {
                LOGGER.warn("VALIDATION MAIL SKIP - no valid recipient (TO/CC/BCC all empty). user={} file={}",
                        dto.getUserName(), dto.getTup().getFilename());
                return;  // ← clean exit inside try — safe, no exception, no retry
            }

            LOGGER.info("VALIDATION MAIL SEND TO={} CC={} BCC={} file={}",
                    Arrays.toString(toRecipients), Arrays.toString(ccRecipients), 
                    Arrays.toString(bcc), dto.getTup().getFilename());

            // ── 7. Body ──────────────────────────────────────────────────────
            String emailBody;
            if ("green".equals(dto.getTup().getEtatUpload())) {
                emailBody = buildValidationEmailBody(dto.getTup(), safeMessageAfter,
                        "Traité",    "#0F6E56", "#E1F5EE", false);
            } else if ("red".equals(dto.getTup().getEtatUpload())) {
                emailBody = buildValidationEmailBody(dto.getTup(), safeMessageAfter,
                        "Rejeté",   "#993C1D", "#FAECE7", true);
            } else {
                emailBody = buildValidationEmailBody(dto.getTup(), safeMessageAfter,
                        "Téléversé","#185FA5", "#E6F1FB", false);
            }

            helper.setText(emailBody, true);

            // ── 8. Logo ──────────────────────────────────────────────────────
            attachLogo(helper, dto.getTup().getFilename());

            // ── 9. Send ──────────────────────────────────────────────────────
            javaMailSender.send(msg);

            LOGGER.info("VALIDATION MAIL DONE file={} validation={}",
                    dto.getTup().getFilename(), dto.getValidation());

        } catch (MessagingException e) {
            throw new RuntimeException("VALIDATION MAIL BUILD ERROR file=" + 
                    (dto.getTup() != null ? dto.getTup().getFilename() : "NULL"), e);
        }
    }

    /**
     * Terminal recovery handler. Note that the parameter list perfectly 
     * matches the @Retryable method signature (Exception + DTO).
     */
    @Recover
    public void recoverValidationMailFailure(Exception e, MailValidationDTO dto) {
        LOGGER.error("VALIDATION MAIL FATAL - all retries exhausted. user={} file={}",
                dto.getUserName(), 
                (dto.getTup() != null) ? dto.getTup().getFilename() : "NULL", 
                e);
    }
   
    
    
    
	/**
	 * Email direct (colonne email1) de l'utilisateur — JdbcTemplate, zéro entité JPA.
	 */
	public String getUserDirectEmail(String username) {
	    if (username == null || username.trim().isEmpty()) return null;
	    String p = prefix();
	    try {
	        String sql = "SELECT EMAIL1 FROM " + p + "USERS WHERE USERNAME = ?";
	        List<String> rows = jdbcTemplate.queryForList(sql, String.class, username);
	        return rows.isEmpty() ? null : rows.get(0);
	    } catch (Exception ex) {
	        LOGGER.error("getUserDirectEmail ERREUR username=[{}]: {}", username, ex.getMessage());
	        return null;
	    }
	}
	
	private String buildValidationEmailBody(TableUpload tUp, String messageAfter, String statusLabel, String statusColor, String statusBg, boolean showDescription) {

	    StringBuilder sb = new StringBuilder();
	    sb.append("<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>")
	      .append("<div style='background:#042C53;padding:20px 24px;border-radius:8px 8px 0 0;'>")
	      .append("<span style='color:#E6F1FB;font-weight:bold;font-size:15px;'>")
	      .append("Portail Banque d'Alg&eacute;rie &mdash; Notification</span></div>")
	      .append("<div style='padding:24px;border:1px solid #e0e0e0;border-top:none;")
	      .append("border-radius:0 0 8px 8px;background:#ffffff;'>")
	      .append("<div style='border-left:3px solid ").append(statusColor)
	      .append(";padding:10px 16px;background:").append(statusBg)
	      .append(";border-radius:0 6px 6px 0;margin-bottom:20px;'>")
	      .append("<p style='margin:0;font-weight:bold;color:").append(statusColor)
	      .append(";'>").append(messageAfter).append("</p></div>")
	      .append("<table style='width:100%;border-collapse:collapse;font-size:13px;'>")
	      .append("<tr style='border-bottom:1px solid #f0f0f0;'>")
	      .append("<td style='padding:10px 0;color:#888;width:40%;'>Fichier</td>")
	      .append("<td style='padding:10px 0;font-weight:bold;'>").append(tUp.getFilename()).append("</td></tr>")
	      .append("<tr style='border-bottom:1px solid #f0f0f0;'>")
	      .append("<td style='padding:10px 0;color:#888;'>Date de t&eacute;l&eacute;versement</td>")
	      .append("<td style='padding:10px 0;font-weight:bold;'>").append(tUp.getDateUpload()).append("</td></tr>")
	      .append("<tr style='border-bottom:1px solid #f0f0f0;'>")
	      .append("<td style='padding:10px 0;color:#888;'>Banque</td>")
	      .append("<td style='padding:10px 0;font-weight:bold;'>").append(tUp.getBank()).append("</td></tr>")
	      .append("<tr style='border-bottom:1px solid #f0f0f0;'>")
	      .append("<td style='padding:10px 0;color:#888;'>Statut</td>")
	      .append("<td style='padding:10px 0;'><span style='background:").append(statusBg)
	      .append(";color:").append(statusColor)
	      .append(";padding:3px 10px;border-radius:4px;font-size:12px;font-weight:bold;'>")
	      .append(statusLabel).append("</span></td></tr>");

	    // ← Q2 : ligne description uniquement si rejet et description non vide
	    if (showDescription && tUp.getDescription() != null  && !tUp.getDescription().trim().isEmpty()) {
	        sb.append("<tr style='border-bottom:1px solid #f0f0f0;'>")
	          .append("<td style='padding:10px 0;color:#888;'>Motif du rejet</td>")
	          .append("<td style='padding:10px 0;'>")
	          .append("<span style='background:#FAECE7;color:#993C1D;padding:3px 10px;")
	          .append("border-radius:4px;font-size:12px;font-weight:bold;'>")
	          .append(tUp.getDescription())
	          .append("</span></td></tr>");
	    }

	    sb.append("<tr><td style='padding:10px 0;color:#888;'>Date de traitement</td>")
	      .append("<td style='padding:10px 0;font-weight:bold;'>").append(LocalDate.now()).append("</td></tr>")
	      .append("</table>")
	      .append("<p style='margin:20px 0 0;font-size:11px;color:#aaa;border-top:1px solid #f0f0f0;padding-top:16px;'>")
	      .append("Ce message est g&eacute;n&eacute;r&eacute; automatiquement par le Portail Banque d'Alg&eacute;rie.</p>")
	      .append("</div></div>");

	    return sb.toString();
	}
	
	private String buildValidationEmailBody_old(TableUpload tUp, String messageAfter, String statusLabel, String statusColor, String statusBg) {
	    return "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
	        + "<div style='background:#042C53;padding:20px 24px;border-radius:8px 8px 0 0;'>"
	        + "<span style='color:#E6F1FB;font-weight:bold;font-size:15px;'>Portail Banque d'Alg&eacute;rie &mdash; Notification</span>"
	        + "</div>"
	        + "<div style='padding:24px;border:1px solid #e0e0e0;border-top:none;border-radius:0 0 8px 8px;background:#ffffff;'>"
	        + "<div style='border-left:3px solid " + statusColor + ";padding:10px 16px;background:" + statusBg + ";border-radius:0 6px 6px 0;margin-bottom:20px;'>"
	        + "<p style='margin:0;font-weight:bold;color:" + statusColor + ";'>" + messageAfter + "</p>"
	        + "</div>"
	        + "<table style='width:100%;border-collapse:collapse;font-size:13px;'>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;width:40%;'>Fichier</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + tUp.getFilename() + "</td>"
	        + "</tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Date de t&eacute;l&eacute;versement</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + tUp.getDateUpload() + "</td>"
	        + "</tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Banque</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + tUp.getBank() + "</td>"
	        + "</tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Statut</td>"
	        + "<td style='padding:10px 0;'>"
	        + "<span style='background:" + statusBg + ";color:" + statusColor + ";padding:3px 10px;border-radius:4px;font-size:12px;font-weight:bold;'>"
	        + statusLabel + "</span></td>"
	        + "</tr>"
	        + "<tr>"
	        + "<td style='padding:10px 0;color:#888;'>Date de traitement</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + LocalDate.now() + "</td>"
	        + "</tr>"
	        + "</table>"
	        + "<p style='margin:20px 0 0;font-size:11px;color:#aaa;border-top:1px solid #f0f0f0;padding-top:16px;'>"
	        + "Ce message est g&eacute;n&eacute;r&eacute; automatiquement par le Portail Banque d'Alg&eacute;rie.</p>"
	        + "</div></div>";
	}
	
	public void sendValidationNotification(
            TableUpload tUp, String validation, 
            String messageAfter, String messageObjet,
            String code_File_Event, String emailFrom,
            String emailBcc, String emailValiderSender,
            String mailParam) {

        if (mailParam == null || mailParam.equalsIgnoreCase("n") || emailFrom == null) return;

        try {
            MimeMessage msg = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
            helper.setFrom(emailFrom);
            helper.setSubject(tUp.getBank() + " --- " + LocalDate.now() + " --- " + messageObjet);

            if (emailBcc != null) helper.setBcc(emailBcc);

            // emails fichier
            Files f1 = fService.getFilesByCode(code_File_Event);
            if (f1 != null && !f1.getSetEmail().isEmpty()) {
                String[] bcc = f1.getSetEmail().stream()
                    .map(Mail_Bean::getEmailId).toArray(String[]::new);
                helper.setBcc(bcc);
            }

            // email organisme
            Organisme o1 = oService.getOrganismeByUsernameNew(tUp.getUsername());
            if (o1 != null && !o1.getSetEmailBA().isEmpty()) {
                String[] bcc = o1.getSetEmailBA().stream()
                    .map(Mail_Bean::getEmailId).toArray(String[]::new);
                helper.setBcc(bcc);
            }

            // email user (validation ou rejet)
            if ("o".equalsIgnoreCase(validation) && "o".equalsIgnoreCase(emailValiderSender)
                || "r".equalsIgnoreCase(validation)) {
                User u1 = userService.getUserEmailsByUsername(tUp.getUsername());
                if (u1 != null && u1.getEmail1() != null 
                    && !u1.getEmail1().equalsIgnoreCase("n")) {
                    String[] to = u1.getEmail1().contains(";") 
                        ? u1.getEmail1().split(";") 
                        : new String[]{u1.getEmail1()};
                    helper.setTo(to);
                    if (!u1.getSetEmail().isEmpty()) {
                        String[] cc = u1.getSetEmail().stream()
                            .map(Mail_Bean::getEmailId).toArray(String[]::new);
                        helper.setCc(cc);
                    }
                }
            }

                   
 // removed 17/03/26 helper.setText("<img src='cid:BA'/><h2>le fichier : " + tUp.getFilename()+ " envoyé le : " + tUp.getDateUpload()+ " a généré un message : " + messageAfter, true);
            
            String emailBody;
            if ("green".equals(tUp.getEtatUpload())) {
                emailBody = buildValidationEmailBody_old(tUp, messageAfter, "Traité", "#0F6E56", "#E1F5EE");
            } else if ("red".equals(tUp.getEtatUpload())) {
                emailBody = buildValidationEmailBody_old(tUp, messageAfter, "Rejeté", "#993C1D", "#FAECE7");
            } else {
                emailBody = buildValidationEmailBody_old(tUp, messageAfter, "Téléversé", "#185FA5", "#E6F1FB");
            }

            helper.setText(emailBody, true);
            helper.addInline("BA", new ClassPathResource("logo_full.png"));

            javaMailSender.send(msg);
            LOGGER.info("Mail sent for {} validation={}", tUp.getFilename(), validation);

        } catch (Exception e) {
            LOGGER.error("Mail error for {}: {}", tUp.getFilename(), e.getLocalizedMessage());
        }
    }
		    
	
	
	//  Email upload succès
	public static String buildUploadSuccessBody(
	        String filename, String currentUser, 
	        String orgAbreviation, LocalDate date) {
	    return //"<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
	        //+ "<div style='background:#042C53;padding:20px 24px;border-radius:8px 8px 0 0;'>"
	        //+ "<span style='color:#E6F1FB;font-weight:bold;font-size:15px;'>"
	        //+ "Portail Banque d'Alg&eacute;rie &mdash; Notification de t&eacute;l&eacute;versement</span>"
	        //+ "</div>"  Georgia, Palatino, \"Times New Roman\", serif;
    		// removed 05/06/26 "<div style='font-family: Arial,sans-serif;max-width:700px;margin:0 auto;'>"  // was: "<div style='font-family:Arial,sans-serif;max-width:700px;margin:0 auto;'>"
	    	"<div style='font-family: Georgia, Palatino, \"Times New Roman\", serif; max-width:700px; margin:0 auto;'>"
            // ✅ Ligne 2 modifiée — ajout display:flex et img  F3EFE5  was background: #042C53
            + "<div style='background:#F3EFE5;padding:20px 24px;border-radius:8px 8px 0 0;display:flex;align-items:center;gap:12px;'>"
            + "<img src='cid:BA' alt='BA' style='height:36px;width:auto;'/>"
            + "<span style='color:#123663;font-size:15px;'>"   // was  #E6F1FB and removed :font-weight:bold;
            + "Portail Banque d'Alg&eacute;rie &mdash; Notification de t&eacute;l&eacute;versement</span>"
            + "</div>"
	        + "<div style='padding:24px;border:1px solid #e0e0e0;border-top:none;border-radius:0 0 8px 8px;background:#ffffff;'>"
	        + "<div style='border-left:3px solid #1D9E75;padding:10px 16px;background:#E1F5EE;border-radius:0 6px 6px 0;margin-bottom:20px;'>"
	        + "<p style='margin:0;font-weight:bold;color:#085041;'>Fichier t&eacute;l&eacute;vers&eacute; avec succ&egrave;s</p>"
	        + "</div>"
	        + "<table style='width:100%;border-collapse:collapse;font-size:13px;'>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;width:40%;'>Fichier</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + filename + "</td></tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Organisme</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + orgAbreviation + "</td></tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Utilisateur</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + currentUser + "</td></tr>"
	        + "<tr><td style='padding:10px 0;color:#888;'>Date</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + date + "</td></tr>"
	        + "</table>"
	        + "<div style='margin-top:16px;padding:12px 16px;background:#f7f7f7;border-radius:6px;font-size:12px;color:#666;'>"
	        + "L'exploitation donnera lieu &eacute;ventuellement &agrave; une demande de compl&eacute;ment ou de modification."
	        + "</div>"
	        + "<p style='margin:16px 0 0;font-size:11px;color:#aaa;border-top:1px solid #f0f0f0;padding-top:16px;'>"
	        + "Message g&eacute;n&eacute;r&eacute; automatiquement &mdash; ne pas r&eacute;pondre.</p>"
	        + "</div></div>";
	}

	//  Email erreur admin BELATTAR
	public static String buildErrorNotificationBody(
	        String currentUser, String orgAbreviation,
	        String filename, String errorMessage, 
	        String cause, LocalDate date) {
	    return
	    	//"<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
	        //+ "<div style='background:#042C53;padding:20px 24px;border-radius:8px 8px 0 0;'>"
	        //+ "<span style='color:#E6F1FB;font-weight:bold;font-size:15px;'>"
	        //+ "Portail Banque d'Alg&eacute;rie &mdash; Erreur syst&egrave;me</span>"
	        //+ "</div>"
	    	"<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;'>"
	        + "<div style='background:#042C53;padding:20px 24px;border-radius:8px 8px 0 0;display:flex;align-items:center;gap:12px;'>"
	        + "<img src='cid:BA' alt='BA' style='height:36px;width:auto;'/>"
	        + "<span style='color:#E6F1FB;font-weight:bold;font-size:15px;'>"
	        + "Portail Banque d'Alg&eacute;rie &mdash; Erreur syst&egrave;me</span>"
	        + "</div>"
	        + "<div style='padding:24px;border:1px solid #e0e0e0;border-top:none;border-radius:0 0 8px 8px;background:#ffffff;'>"
	        + "<div style='border-left:3px solid #A32D2D;padding:10px 16px;background:#FCEBEB;border-radius:0 6px 6px 0;margin-bottom:20px;'>"
	        + "<p style='margin:0;font-weight:bold;color:#A32D2D;'>Une erreur est survenue lors du t&eacute;l&eacute;versement</p>"
	        + "</div>"
	        + "<table style='width:100%;border-collapse:collapse;font-size:13px;'>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;width:40%;'>Utilisateur</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + currentUser + "</td></tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Organisme</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + orgAbreviation + "</td></tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Fichier</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + filename + "</td></tr>"
	        + "<tr style='border-bottom:1px solid #f0f0f0;'>"
	        + "<td style='padding:10px 0;color:#888;'>Date</td>"
	        + "<td style='padding:10px 0;font-weight:bold;'>" + date + "</td></tr>"
	        + "<tr><td style='padding:10px 0;color:#888;vertical-align:top;'>Erreur</td>"
	        + "<td style='padding:10px 0;color:#A32D2D;font-family:monospace;font-size:12px;'>"
	        + (errorMessage != null ? errorMessage : "N/A")
	        + (cause != null ? "<br/>Cause : " + cause : "")
	        + "</td></tr>"
	        + "</table>"
	        + "<p style='margin:16px 0 0;font-size:11px;color:#aaa;border-top:1px solid #f0f0f0;padding-top:16px;'>"
	        + "Message g&eacute;n&eacute;r&eacute; automatiquement &mdash; ne pas r&eacute;pondre.</p>"
	        + "</div></div>";
	}
	
	
	@Async("mailExecutor")
	@Retryable(value = Exception.class, maxAttempts = 3,
	           backoff = @Backoff(delay = 5000, multiplier = 2))
	public void sendRemboursementReport(String codeOrg, String subject, String htmlBody, String pdfPath) {
	    try {
	        //MDC.put("BankName", codeOrg);
	        LOGGER.info("RALC sendRemboursementReport — destinataire org={}", codeOrg);

	        // Récupère la liste des destinataires selon ton mécanisme existant
	        // (adapte selon ta logique : table parametre, emailParameterCache, etc.)
			/*
			 * String recipients = emailParameterCache.getParam("mailBARemboursement"); if
			 * (recipients == null || recipients.trim().isEmpty()) { LOGGER.
			 * warn("RALC sendRemboursementReport: param mailBARemboursement absent — email non envoyé"
			 * ); return; }
			 */

	        MimeMessage message = javaMailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

	      //  helper.setFrom(emailParameterCache.getParam("mailFrom"));
	      //  helper.setTo(recipients.split(","));
	        helper.setSubject(subject);
	        helper.setText(htmlBody, true); // true = HTML

	        // Pièce jointe PDF si disponible
	        if (pdfPath != null) {
	            File pdfFile = new File(pdfPath);
	            if (pdfFile.exists() && pdfFile.isFile()) {
	                helper.addAttachment(pdfFile.getName(),
	                        new org.springframework.core.io.FileSystemResource(pdfFile));
	                LOGGER.info("RALC email: PDF joint = {}", pdfFile.getName());
	            } else {
	                LOGGER.warn("RALC email: PDF introuvable à {}", pdfPath);
	            }
	        }

	        javaMailSender.send(message);
	        LOGGER.info("RALC email envoyé OK — sujet: {}", subject);

	    } catch (Exception e) {
	        LOGGER.error("RALC sendRemboursementReport EXCEPTION: {}", e.getMessage(), e);
	        throw new RuntimeException("sendRemboursementReport failed", e);
	        // RuntimeException pour déclencher @Retryable
	    } finally {
	       // MDC.remove("BankName");
	    }
	}
	
	
	@Async("mailExecutor")
    public void sendSecurityAlertAsync(String subject, String body, Set<String> userEmails) {
        try {
            LOGGER.info("Préparation de l'alerte sécurité (Captcha)");

            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                       
         // 1. Expéditeur (From)
            String fromEmail = emailParameterCache.get("mailFrom");
            if (isValidEmail(fromEmail)) {
                helper.setFrom(fromEmail.trim());
            } else {
                helper.setFrom("baportal@bank-of-algeria.dz");
            }

            // 2. Destinataires Admin (TO) avec sanitization et fallback
            String adminEmailStr = emailParameterCache.get("email_address_to_1");
            String[] toRecipients = new String[0];

            if (adminEmailStr != null && !adminEmailStr.trim().isEmpty()) {
                List<String> rawAdminList = Arrays.asList(adminEmailStr.split("[;,\\s]+"));
                toRecipients = sanitizeAddresses(rawAdminList, "TO", null); //trackingId is null
            }

            if (toRecipients.length > 0) {
                helper.setTo(toRecipients);
                LOGGER.info("MAIL TO set: {} trackingId={}", Arrays.toString(toRecipients), null); // trackingId is null
            } else {
                String fallbackAdmin = "belattar@bank-of-algeria.dz";
                helper.setTo(fallbackAdmin);
                LOGGER.warn("MAIL TO: Default fallback applied [{}] trackingId={}", fallbackAdmin, null);  // trackingId is null
            }

            // 3. Destinataires Utilisateurs (BCC) avec sanitization
            List<String> rawUserEmails = new ArrayList<>();
            if (userEmails != null && !userEmails.isEmpty()) {
                for (String emailStr : userEmails) {
                    if (emailStr != null && !emailStr.trim().isEmpty()) {
                        rawUserEmails.addAll(Arrays.asList(emailStr.split("[;,\\s]+")));
                    }
                }
            }

            String[] bccRecipients = sanitizeAddresses(rawUserEmails, "BCC", null); // trackingId is null
            if (bccRecipients.length > 0) {
                helper.setBcc(bccRecipients);
                LOGGER.info("MAIL BCC set: {} ", Arrays.toString(bccRecipients)); //trackingId is null
            } else {
                LOGGER.info("MAIL BCC skipped (no valid user addresses found) ");  //trackingId is null
            }
            
                       helper.setSubject(subject);
            helper.setText(body, true); // HTML true

            javaMailSender.send(message);
            LOGGER.info("Alerte sécurité envoyée OK — sujet: {}", subject);

        } catch (Exception e) {
            LOGGER.error("Erreur lors de l'envoi de l'alerte sécurité: {}", e.getMessage(), e);
        }
    }
   
}

