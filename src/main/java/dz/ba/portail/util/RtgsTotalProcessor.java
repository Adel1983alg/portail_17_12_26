package dz.ba.portail.util;

import java.math.BigDecimal;
//import java.sql.ResultSet;
import java.time.LocalDateTime;
//import java.util.Collections;
//import java.util.HashMap;
import java.util.List;
//import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

//import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;

import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.RtgsTotal;
import dz.ba.portail.repo.DeclarationRepository;
import dz.ba.portail.repo.RtgsTotalRepository;
import dz.ba.portail.service.MailService;

// removed 18/6/25 @Component
public class RtgsTotalProcessor {
	private static final Logger LOGGER = LoggerFactory.getLogger(RtgsTotalProcessor.class);
	
    private final RtgsTotalRepository rtgsRepo;
    private final DeclarationRepository decRepo;
    private final MailService mailService;
    private final EmailParameterCache emailParameterCache;
    //@Autowired
	//JdbcTemplate jdbcTemplate;
   
    
    public RtgsTotalProcessor(RtgsTotalRepository rtgsRepo, DeclarationRepository decRepo, MailService mailService, EmailParameterCache emailParameterCache) {
        this.rtgsRepo = rtgsRepo;
        this.decRepo = decRepo;
        this.mailService=mailService;
        this.emailParameterCache = emailParameterCache;
    }

   // removed 18/6/25  @Scheduled(fixedDelayString = "${scheduler.rtgs-delay-ms}")  //  @Scheduled(fixedDelay = 60000) // Every minute
    
    //@Transactional
    public void processNewRtgsTotals() {
        //List<RtgsTotal> entries = rtgsRepo.findAll(); // add filter to avoid duplicates
    	System.err.println("inside process");
    	LOGGER.info("RTGS scheduler triggered at {}", LocalDateTime.now());
    	LOGGER.info("inside RTGS");
    	List<RtgsTotal> entries = rtgsRepo.findTop100ByProcessedOrderByDateDeclarationAsc("n");
    	
    	if (entries.isEmpty()) {
            LOGGER.info("No new RTGS totals to process at {}", LocalDateTime.now());
            return;
        }
    	
    	LOGGER.info("Found {} unprocessed RTGS total(s) to handle.", entries.size());
                for (RtgsTotal rtgs : entries) {
		            //List<Declaration> matching = decRepo.findByCodeBankAndDateDeclaration(rtgs.getBankCode(), rtgs.getDateDeclaration());
		        	 List<Declaration> matching;
		        	 //String emailSubject = "Comparaison RTGS vs Déclarations – " + status;
		        	 LOGGER.info("Processing RTGS entry: id={}, codeBanque={}, date={}", rtgs.getId(), rtgs.getBankCode(), rtgs.getDateDeclaration());
		             try {
		                 matching = decRepo.findByCodeBankAndDateDeclaration(rtgs.getBankCode(), rtgs.getDateDeclaration());
		             } catch (Exception ex) {
		                 LOGGER.info("Error fetching declarations for RTGS id={}", rtgs.getId(), ex);
		                 String errorMessage="Erreur lors de la récupération des déclarations : " + ex.getMessage();
		                 String body = "Erreur lors du traitement du RTGS:\n\n"
		                         + "Code banque: " + rtgs.getBankCode() + "\n"
		                         + "Date: " + rtgs.getDateDeclaration() + "\n"
		                         + "Message: " + errorMessage;
		                 sendErrorEmail(rtgs, body);
		                 //markRtgsAsProcessedWithStatus(rtgs, "ERROR", "Erreur SQL ou exception.");
		                 continue;
		             }
		            
		            if (matching.isEmpty()) {
		                System.out.printf("No declarations found for %s - %s%n", rtgs.getBankCode(), rtgs.getDateDeclaration());
		                LOGGER.info("No declaration found for RTGS entry: " + rtgs.getId());
		                String errorMessage="No declaration found for RTGS entry: " + rtgs.getId();
		                 String body = "Empty traitement du RTGS:\n\n"
		                         + "Code banque: " + rtgs.getBankCode() + "\n"
		                         + "Date: " + rtgs.getDateDeclaration() + "\n"
		                         + "Message: " + errorMessage;
		                sendErrorEmail(rtgs,body);
		                //markRtgsAsProcessedWithStatus(rtgs, "NO_DECLARATION", "Aucune déclaration trouvée.");
		                continue;
		            }
		            
		            if (matching.size() > 1) {
		                LOGGER.info("Multiple declarations found for RTGS entry: " + rtgs.getId() + " → Bank: " + rtgs.getBankCode() + ", Date: " + rtgs.getDateDeclaration());
		                String errorMessage="Multiple declarations found for RTGS entry: " + rtgs.getId() + " → Bank: " + rtgs.getBankCode() + ", Date: " + rtgs.getDateDeclaration();
		                 String body = "Multiple traitement du RTGS:\n\n"
		                         + "Code banque: " + rtgs.getBankCode() + "\n"
		                         + "Date: " + rtgs.getDateDeclaration() + "\n"
		                         + "Message: " + errorMessage;
		                sendErrorEmail(rtgs,body);
		                continue; // or handle duplicates if needed
		            }
		
				
		            BigDecimal sum = matching.stream()
		                    .map(Declaration::getTotalContreValeur)
		                    .filter(Objects::nonNull)
		                    .reduce(BigDecimal.ZERO, BigDecimal::add);
		            String joinedIds = matching.stream()
		            	    .map(Declaration::getId)
		            	    .filter(Objects::nonNull)
		            	    .map(String::valueOf)
		            	    .collect(Collectors.joining(","));
		
		            boolean match = rtgs.getTotalAmount().compareTo(sum) == 0;
		            String status = match ? "MATCHED" : "MISMATCH";
		            String description = "Somme déclaration: " + sum + " | RTGS: " + rtgs.getTotalAmount();
		
		            LOGGER.info("Comparison result for RTGS id={}: Status={}, Description={}", rtgs.getId(), status, description);
		            rtgs.setStatus(status);
		            rtgs.setDescription(description);
		            rtgs.setRelatedDeclarationIds(joinedIds);
		            rtgs.setProcessedAt(LocalDateTime.now());
		            rtgs.markAsProcessed();
		            rtgsRepo.save(rtgs);
		            
		            LOGGER.info("RTGS id={} marked as processed and saved with status {}", rtgs.getId(), status);
		            
		         // Prepare email
		            String emailSubject = "Comparaison RTGS vs Déclarations – " + status;
		         // Fetch mail parameters
		            LOGGER.info("Fetching email parameters from DB for RTGS id={}", rtgs.getId());
		            // Use parameters from cache
		            String mail = emailParameterCache.get("mail");
		            LOGGER.info("Mail parameter: "+mail);
		            String emailAddress = emailParameterCache.get("email_address");
		            LOGGER.info("email_address parameter: "+emailAddress);
		            // String emailTo = emailParameterCache.get("email_address_to");
		            String emailTo1 = emailParameterCache.get("email_address_to_1");
		            LOGGER.info("email_address_To_1 parameter: "+emailTo1);
					/*
					 * String sql = "SELECT idparametre, valparametre FROM portail.parametre " +
					 * "WHERE idparametre IN ('mail', 'email_address', 'email_address_to', 'email_address_to_1')"
					 * ; Map<String, String> results = new HashMap<>(); try { //Map<String, String>
					 * results = new HashMap<>(); jdbcTemplate.query(sql, (ResultSet rs) -> { while
					 * (rs.next()) { results.put(rs.getString("idparametre"),
					 * rs.getString("valparametre")); } return results; }); } catch (Exception ex) {
					 * LOGGER.info("Failed to fetch email parameters for RTGS id={}", rtgs.getId(),
					 * ex); sendErrorEmail(rtgs,
					 * "Erreur lors de la récupération des paramètres email : " + ex.getMessage());
					 * continue; }
					 * 
					 * LOGGER.info("Sending RTGS comparison email for RTGS id={}, status={}",
					 * rtgs.getId(), status);
					 * 
					 * String mail = results.get("mail"); String emailAddress =
					 * results.get("email_address"); //String emailTo =
					 * results.get("email_address_to"); String emailTo1 =
					 * results.get("email_address_to_1");
					 */
		       
		      
		        try {     
		            mailService.sendRtgsComparisonEmail(mail, emailAddress, null,emailTo1, null, emailSubject, "n", "uf", matching, rtgs, match, sum);
		            LOGGER.info("Email sent successfully for RTGS id={}", rtgs.getId());
                } catch (Exception ex) {
                    LOGGER.info("Failed to send email for RTGS id={}", rtgs.getId(), ex);
                    String body ="Failed to send email for RTGS id : "+ rtgs.getId()+", Exception : " +ex;
                    sendErrorEmail(rtgs, body);
                }     
		            
            }
        }
    
    private void sendErrorEmail(RtgsTotal rtgs, String body) {
        String subject = "⚠️ Erreur Traitement RTGS – " + rtgs.getDateDeclaration();
		/*  removed  17/6/25
		 * String body = "Erreur lors du traitement du RTGS:\n\n" + "Code banque: " +
		 * rtgs.getBankCode() + "\n" + "Date: " + rtgs.getDateDeclaration() + "\n" +
		 * "Message: " + errorMessage;
		 */

        try {
			mailService.sendRtgsComparisonEmail("o",  "baportal@bank-of-algeria.dz",   "belattar@bank-of-algeria.dz",  null, body,subject, "o","o", null, rtgs, false, null );
			 LOGGER.info("Email Error sent successfully to admin for RTGS id={}", rtgs.getId());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			 LOGGER.info("Failed to send email Error to Admin for RTGS id={}", rtgs.getId(), e);
			//e.printStackTrace();
		}
    }
    
}

