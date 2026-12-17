package dz.ba.portail.service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Nullable;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

import dz.ba.portail.model.Agence;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.RtgsTotal;
import dz.ba.portail.repo.DeclarationRepository;
import dz.ba.portail.repo.MailBeanRepo;
import dz.ba.portail.repo.RtgsTotalRepository;
import dz.ba.portail.util.EmailParameterCache;

@Service
public class RtgsTotalProcessorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RtgsTotalProcessorService.class);
    private static final int STATUS_DESC_MAX_LENGTH = 2500; // Max column size
    private final RtgsTotalRepository rtgsRepo;
    private final DeclarationRepository decRepo;
    private final MailService mailService;
    private final EmailParameterCache emailParameterCache;
    private final BeneficiaireService beneficiaireService;
    private final MailBeanRepo mailBeanRepo;
    //private final 

    

    public RtgsTotalProcessorService(RtgsTotalRepository rtgsRepo, DeclarationRepository decRepo,
                                     MailService mailService, EmailParameterCache emailParameterCache,BeneficiaireService beneficiaireService,MailBeanRepo mailBeanRepo) {
        this.rtgsRepo = rtgsRepo;
        this.decRepo = decRepo;
        this.mailService = mailService;
        this.emailParameterCache = emailParameterCache;
        this.beneficiaireService=beneficiaireService;
        this.mailBeanRepo=mailBeanRepo;
    }

    @Transactional
    public void processNewRtgsTotals() {
        LOGGER.info("RTGS process manually or scheduled triggered at {}", LocalDateTime.now());
        emailParameterCache.reload(); // added 26/09/25
        
        String activate = emailParameterCache.get("alc_rtgs_logic");
        String dynamicTime = emailParameterCache.get("alc_rtgs_time");
       // System.err.println("rtgs activate: "+activate);
        if (!"o".equalsIgnoreCase(activate)) {
            LOGGER.info("RTGS logic is deactivated via PARAMETRE.");
            return;
        }
        
        if(dynamicTime!=null) {
        	try {
        		LocalTime now = LocalTime.now();
                LocalTime target = LocalTime.parse(dynamicTime);

                if (now.getHour() == target.getHour() && now.getMinute() == target.getMinute()) {
                   LOGGER.info("Dynamic RTGS time matched: {}", target);
                } else {
                   LOGGER.info("Dynamic RTGS time not match: now={}, expected={}", now, target);
                   //return;
                }
			} catch (Exception e) {
				// TODO: handle exception
				LOGGER.info("exception para alc_rtgs_time: "+e);
			}
        	
        	
        }
        
        
        List<RtgsTotal> unprocessed  = rtgsRepo.findTop100ByProcessedOrderByDateDeclarationAsc("n");
        if (unprocessed.isEmpty()) {
        	 LOGGER.info("No new RTGS totals to process at {}", LocalDateTime.now());
            return;
        }
        
     // STEP 2: Collect unique banks and declaration dates
        Set<LocalDate> allDates = unprocessed.stream()
                .map(rtgs -> rtgs.getDateDeclarationReal() != null ? rtgs.getDateDeclarationReal() : rtgs.getDateDeclaration())
                .collect(Collectors.toSet());

        Set<String> allBanks = unprocessed.stream()
                .map(RtgsTotal::getBankCode)
                .collect(Collectors.toSet());

        LOGGER.info("Found {} unprocessed totals for banks={} and dates={}", unprocessed.size(), allBanks, allDates);
        
     // STEP 3: Fetch *all* entries (processed and unprocessed) for those dates/banks
        List<RtgsTotal> entries = rtgsRepo.findAllByBankCodeInAndDateDeclarationIn(allBanks, allDates);

        LOGGER.info("Total RTGS entries considered (including previously processed): {}", entries.size());
        
        String mail = emailParameterCache.get("mail");
        String emailAddress = emailParameterCache.get("email_address");
        String emailTo1 = emailParameterCache.get("email_address_to_1");
        
        
     //  GROUP BY bank + effective date
        Map<String, List<RtgsTotal>> grouped = entries.stream()
                .collect(Collectors.groupingBy(rtgs ->
                        rtgs.getBankCode() + "|" +
                        (rtgs.getDateDeclarationReal() != null ? rtgs.getDateDeclarationReal() : rtgs.getDateDeclaration())
                ));
        Map<String, List<Declaration>> matchedDeclarationsMap = new HashMap<>();
        List<RtgsComparisonResult> allComparisons = new ArrayList<>();
        
        for (Map.Entry<String, List<RtgsTotal>> group : grouped.entrySet()) {
            String[] parts = group.getKey().split("\\|");
            String bankCode = parts[0];
            LocalDate effectiveDate = LocalDate.parse(parts[1]);
            
            List<Declaration> matching = decRepo.findByCodeBankAndDateDeclaration(bankCode, effectiveDate);  // added 22/09/25
            matchedDeclarationsMap.put(group.getKey(), matching);  // added 22/09/25
            
            RtgsComparisonResult result =    processSingleRtgsGroup(bankCode, effectiveDate, group.getValue());
            if (result != null) {
                allComparisons.add(result);
            }
        }
        
        if (allComparisons.isEmpty()) {
            LOGGER.info("Aucun groupe RTGS valide trouvé. PDF et email non générés.");
            return;
        }
        
        String genFlag = emailParameterCache.get("alc_rtgs_pdf_gen");
        if ("o".equalsIgnoreCase(genFlag)) {
        	File pdf = null;
        	// removed 05/10/2025 try {
               // File pdf = generateRtgsPdf(LocalDate.now(), grouped, matchedDeclarationsMap);
               try { 
            	 pdf =generateCombinedRtgsPdf_Version(LocalDate.now(), allComparisons); // removed but valid   generateCombinedRtgsPdf(LocalDate.now(), allComparisons);
	            } catch (Exception e) {
	                LOGGER.error("RTGS Error generating RTGS PDF", e);
	                e.printStackTrace();
	            }
                // Copy to all paths
               if (pdf != null) {
                    String paths = emailParameterCache.get("alc_rtgs_pdf_path");
	                if (paths != null && !paths.trim().isEmpty()) {
	                    for (String rawPath : paths.split(";")) {
	                    	Path target = null;
	                    	try { 
		                    	target = Paths.get(rawPath.trim(), pdf.getName());
		                        Files.copy(pdf.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
		                        LOGGER.info("PDF copied successfully to {}", target);
		                    } catch (IOException ioEx) {
		                    	LOGGER.error("Failed to copy PDF to {}", target != null ? target : rawPath, ioEx);
		                    }
	                    }
	                }else {
	                    LOGGER.info("No RTGS PDF path configured in 'alc_rtgs_pdf_path'");
	                }
	        	} else {
	                LOGGER.info("PDF generation failed, skipping copy step.");
	            }

                // Send email with PDF attached if enabled
                String pdfMailFlag = emailParameterCache.get("alc_rtgs_pdf_email");
                //System.err.println("RTGS GLOBAL pdfMailFlag: "+pdfMailFlag);
                if ("o".equalsIgnoreCase(pdfMailFlag)) {
                	try {
		                	String adminOnly = emailParameterCache.get("alc_rtgs_email_admin"); // can be "a", "ufo", "rtgs"
		                	//System.err.println("RTGS GLOBAL admin only: "+adminOnly);
		                	String emailSubject = "Rapport RTGS du " + LocalDate.now();
		                	String htmlBody = buildGlobalEmailHtml(allComparisons);
		                	//mailService.sendPdfEmail(pdf, matchedDeclarationsMap,  mail, emailAddress, emailTo1, emailSubject, adminOnly, "n");
		                	mailService.sendGlobalRtgsReportEmail(mail,emailAddress,emailTo1,emailSubject,adminOnly,htmlBody,pdf,matchedDeclarationsMap);
                	} catch (Exception e) {
                        LOGGER.error("Error sending RTGS global email", e);
                        e.printStackTrace();
                    }
                }else {
                    LOGGER.info("RTGS global email sending disabled (alc_rtgs_pdf_email != 'o').");
                }
        /*    } catch (Exception e) {
                System.err.println("genFlag error");
            	LOGGER.error("Error generating RTGS PDF", e);
            	e.printStackTrace();
            }*/
        }

        
       // for (RtgsTotal rtgs : entries) {
           // try {
              // removed  25/7/25  processSingleRtgs(rtgs,null);
          //  } catch (Exception ex) {
           //     LOGGER.info("Exception during processing RTGS ID={}", rtgs.getId(), ex);
               // removed 25/7/25  sendErrorEmail(rtgs, "Erreur critique: " + ex.getMessage(),mail,emailAddress,emailTo1);
          //  }
      //  }
    }
    
    private RtgsComparisonResult  processSingleRtgsGroup(String bankCode, LocalDate effectiveDate, List<RtgsTotal> group) {
        LOGGER.info("Processing RTGS group for bank={} date={}", bankCode, effectiveDate);

        if (group == null || group.isEmpty()) {
            LOGGER.info("RTGS group is null or empty for bank={} date={}", bankCode, effectiveDate);
            return null;
        }
        BigDecimal totalRtgsAmount = group.stream()
                .map(RtgsTotal::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LOGGER.info("Total RTGS amount for group = {}", totalRtgsAmount);

        List<Declaration> matching;
        try {
            matching = decRepo.findByCodeBankAndDateDeclaration(bankCode, effectiveDate);
        } catch (Exception ex) {
            LOGGER.info("Error fetching declarations for Bank={} Date={}", bankCode, effectiveDate, ex);
            String errorMessage="Erreur lors de la récupération des déclarations : " + ex.getMessage();
            String body = "Erreur lors du traitement du RTGS:\n\n"
                    + "Code banque: " + bankCode + "\n"
                    + "Date: " + effectiveDate + "\n"
                    + "Message: " + errorMessage;
            //sendErrorEmail(rtgs, body,mail,emailAddress,emailTo1);
            return null;
        }

        if (matching == null || matching.isEmpty()) {
            LOGGER.info("No declaration found for Bank={} Date={}", bankCode, effectiveDate);
            return null;
        }

        BigDecimal sumDeclarations = matching.stream()
                .map(Declaration::getTotalContreValeur)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Long> ids = matching.stream()
                .map(Declaration::getId)
                .collect(Collectors.toList());

        BigDecimal sumBeneficiaires = beneficiaireService.getTotalContreValeurForDeclarations(ids);
        if (sumBeneficiaires == null) sumBeneficiaires = BigDecimal.ZERO;

        LOGGER.info("Declaration SUM = {}, Beneficiaire SUM = {}", sumDeclarations, sumBeneficiaires);

        boolean match = totalRtgsAmount.compareTo(sumDeclarations) == 0;
        String status = match ? "MATCHED" : "MISMATCH";

        String description = "Declarations: " + sumDeclarations
                + " | Beneficiaires: " + sumBeneficiaires
                + " | RTGS total: " + totalRtgsAmount;

        String joinedIds = matching.stream()
                .map(Declaration::getId)
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        for (RtgsTotal rtgs : group) {
            rtgs.setStatus(status);
            rtgs.setDescription(description);
            rtgs.setRelatedDeclarationIds(joinedIds);
            rtgs.setProcessedAt(LocalDateTime.now());
            rtgs.markAsProcessed();
            if (rtgs.getDateDeclarationReal() != null && !rtgs.getDateDeclarationReal().equals(rtgs.getDateDeclaration())) {
                rtgs.setDateRealFlag("real");
            } else {
                rtgs.setDateRealFlag("base");
            }
            rtgsRepo.save(rtgs);
        }

        String mail = emailParameterCache.get("mail");
        String emailAddress = emailParameterCache.get("email_address");
        String emailTo1 = emailParameterCache.get("email_address_to_1");
        String mail_byBank=emailParameterCache.get("alc_rtgs_mail_byBank");
        String subject = "Comparaison RTGS Group vs Déclarations – " + status;
        
       String includeEmailDomain = emailParameterCache.get("includeEmailDomain");  // ← ton flag: "o" ou "n"
       //System.err.println("include domain: "+includeEmailDomain);

        try {
			//mailService.sendRtgsComparisonEmail(mail, emailAddress, null, emailTo1, null, subject, "n", "uf", matching, null, match, sumDeclarations);
			
        	if("o".equalsIgnoreCase(mail_byBank)) {
        		LOGGER.info("Send EMAIl RTGS By Bank is ACTIVATED");
        		mailService.sendRtgsComparisonEmailForGroup(
    			        mail,
    			        emailAddress,
    			        null,         // Pas utile pour To direct, tu as déjà emailAddress
    			        emailTo1,
    			        subject,
    			        "n",          // ou "o" si tu veux Admin Only
    			        "uf",         // ton userFileOrg
    			        matching,     // la liste des Déclarations associées
    			        group,        // la liste de tous les RTGS du groupe
    			        match,
    			        sumDeclarations,includeEmailDomain
    			    );
        	}
        	
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        
        return new RtgsComparisonResult(bankCode, effectiveDate, match,
                sumDeclarations, sumBeneficiaires, totalRtgsAmount, group, matching);
    }


    private RtgsTotal processSingleRtgs(RtgsTotal rtgs, @Nullable Declaration forcedDeclaration) {
        LOGGER.info("Processing RTGS ID={} for bank={} on date={}", rtgs.getId(), rtgs.getBankCode(), rtgs.getDateDeclaration());
        String mail = emailParameterCache.get("mail");
        String emailAddress = emailParameterCache.get("email_address");
        String emailTo1 = emailParameterCache.get("email_address_to_1");
        List<Declaration> matching;
        RtgsTotal processedRtgs = null;
        if (forcedDeclaration != null) {
            matching = Collections.singletonList(forcedDeclaration);//List.of(forcedDeclaration);
        } else {
           // matching = decRepo.findByCodeBankAndDateDeclaration(rtgs.getBankCode(), rtgs.getDateDeclaration());
        	 try {
                 matching = decRepo.findByCodeBankAndDateDeclaration(rtgs.getBankCode(), rtgs.getDateDeclaration());
             } catch (Exception ex) {
            	 LOGGER.info("Error fetching declarations for RTGS id={}", rtgs.getId(), ex);
                 String errorMessage="Erreur lors de la récupération des déclarations : " + ex.getMessage();
                 String body = "Erreur lors du traitement du RTGS:\n\n"
                         + "Code banque: " + rtgs.getBankCode() + "\n"
                         + "Date: " + rtgs.getDateDeclaration() + "\n"
                         + "Message: " + errorMessage;
                 sendErrorEmail(rtgs, body,mail,emailAddress,emailTo1);
                 return null;
             }
        }
        
		/*
		 * try { matching = decRepo.findByCodeBankAndDateDeclaration(rtgs.getBankCode(),
		 * rtgs.getDateDeclaration()); } catch (Exception ex) { sendErrorEmail(rtgs,
		 * "Erreur SQL lors du fetch des déclarations: " + ex.getMessage()); return; }
		 */

        if (matching.isEmpty()) {
        	//System.out.printf("No declarations found for %s - %s%n", rtgs.getBankCode(), rtgs.getDateDeclaration());
            LOGGER.info("No declaration found for RTGS entry: " + rtgs.getId());
            String errorMessage="No declaration found for RTGS entry: " + rtgs.getId();
             String body = "Empty traitement du RTGS:\n\n"
                     + "Code banque: " + rtgs.getBankCode() + "\n"
                     + "Date: " + rtgs.getDateDeclaration() + "\n"
                     + "Message: " + errorMessage;
            //  removed  18/6/25                                 ************************************************            sendErrorEmail(rtgs,body);
            return null;
        }

        if (matching.size() > 1) {
        	LOGGER.info("Multiple declarations found for RTGS entry: " + rtgs.getId() + " → Bank: " + rtgs.getBankCode() + ", Date: " + rtgs.getDateDeclaration());
            String errorMessage="Multiple declarations found for RTGS entry: " + rtgs.getId() + " → Bank: " + rtgs.getBankCode() + ", Date: " + rtgs.getDateDeclaration();
             String body = "Multiple traitement du RTGS:\n\n"
                     + "Code banque: " + rtgs.getBankCode() + "\n"
                     + "Date: " + rtgs.getDateDeclaration() + "\n"
                     + "Message: " + errorMessage;
            sendErrorEmail(rtgs,body,mail,emailAddress,emailTo1);
        	//sendErrorEmail(rtgs, "Plusieurs déclarations trouvées.")
           // continue;
        }

        BigDecimal sum = matching.stream()
                .map(Declaration::getTotalContreValeur)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String joinedIds = matching.stream()
                .map(Declaration::getId)
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        
        List<Long> ids = matching.stream()
        	    .map(Declaration::getId)
        	    .collect(Collectors.toList());

        	BigDecimal sumBenefContreValeur = beneficiaireService.getTotalContreValeurForDeclarations(ids);

        	if (sumBenefContreValeur == null) {
        	    sumBenefContreValeur = BigDecimal.ZERO;
        	}

        	LOGGER.info("RTGS Check sums → Declaration TotalContreValeur SUM={} vs Beneficiaire ContreValeur SUM={}", sum, sumBenefContreValeur);
        
     // Defensive check, although sum is guaranteed not null due to reduce(BigDecimal.ZERO, ...)
        if (sum == null) {
            LOGGER.info("Sum of declaration TotalContreValeur is null for RTGS ID={}", rtgs.getId());
            String body = "Erreur: somme des contre-valeurs des déclarations est nulle ou introuvable\n\n"
                        + "Code banque: " + rtgs.getBankCode() + "\n"
                        + "Date: " + rtgs.getDateDeclaration() + "\n"
                        + "Message: Somme null pour RTGS id=" + rtgs.getId();
            sendErrorEmail(rtgs, body, mail, emailAddress, emailTo1);
            return null;
        }
        
     // Check for null before comparing
        if (rtgs.getTotalAmount() == null) {
            LOGGER.info("RTGS totalAmount is null for ID={}", rtgs.getId());
            String errorMessage = "RTGS totalAmount is null for ID=" + rtgs.getId();
            String body = "Erreur: montant total RTGS manquant\n\n"
                        + "Code banque: " + rtgs.getBankCode() + "\n"
                        + "Date: " + rtgs.getDateDeclaration() + "\n"
                        + "Message: " + errorMessage;
            sendErrorEmail(rtgs, body, mail, emailAddress, emailTo1);
            return null;
        }
        
        if (sum.compareTo(sumBenefContreValeur) != 0) {
            LOGGER.warn("❗ RTGS Incohérence détectée : La somme des contre-valeurs Bénéficiaires ({}) " + "| La somme TotalContreValeur des Déclarations ({})",  sumBenefContreValeur, sum);
        } else {
        	LOGGER.info("✔️ RTGS Vérification Déclarations vs Bénéficiaires OK : "+ "Somme Bénéficiaires = {} == Somme Déclarations = {}",  sumBenefContreValeur, sum);
        }

        boolean match = rtgs.getTotalAmount().compareTo(sum) == 0;
        String status = match ? "MATCHED" : "MISMATCH";
        rtgs.setStatus(status);
        String description = "Total Contre Valeur déclaration: " + sum
        	    + " | Total Contre Valeur bénéficiaires: " + sumBenefContreValeur
        	    + " | Total amount RTGS: " + rtgs.getTotalAmount();

        	rtgs.setDescription(description);

        //rtgs.setDescription("Total Contre Valeur déclaration: " + sum + " | RTGS: " + rtgs.getTotalAmount());
        rtgs.setRelatedDeclarationIds(joinedIds);
        rtgs.setProcessedAt(LocalDateTime.now());
        rtgs.markAsProcessed();
        

        try {
            String emailSubject = "Comparaison RTGS vs Déclarations – " + status;
			/*
			 * String mail = emailParameterCache.get("mail"); String emailAddress =
			 * emailParameterCache.get("email_address"); String emailTo1 =
			 * emailParameterCache.get("email_address_to_1");
			 */

            mailService.sendRtgsComparisonEmail(mail, emailAddress, null, emailTo1, null,emailSubject, "n", "uf", matching, rtgs, match, sum);
            processedRtgs =    rtgsRepo.save(rtgs);
           // System.err.println("after save single rtgs: "+processedRtgs);
            LOGGER.info("after save single rtgs: "+processedRtgs);
            
        } catch (Exception e) {
            sendErrorEmail(rtgs, "Erreur d'envoi d'email : " + e.getMessage(),mail,emailAddress,emailTo1);
            LOGGER.info("Erreur d'envoi d'email RTGS: " + e.getMessage());
        }
        
        return processedRtgs;
    }

    
    /**
     * Called immediately after a new Declaration is saved (with the full object)
     */
    @Transactional
    public RtgsTotal processRtgsForDeclaration(Declaration declaration) {
    	LOGGER.info("Processing RTGS for declaration");
    	emailParameterCache.reload(); // added 26/09/25
    	
    try {	
    	String mail = emailParameterCache.get("mail");
        String emailAddress = emailParameterCache.get("email_address");
        String emailTo1 = emailParameterCache.get("email_address_to_1");
        
        if (declaration == null) {
            LOGGER.info("Processing RTGS from UPLOAD for declaration, but declaration is null");
            return null;
        }

    	
        	LOGGER.info("Processing RTGS from UPLOAD for declaration: {}",declaration.getId());
        	
        	List<RtgsTotal> rtgsList = rtgsRepo.findByBankCodeAndDateDeclarationAndProcessed(declaration.getCodeBank(), declaration.getDateDeclaration(), "n");

            if (rtgsList.isEmpty()) {
                LOGGER.info("No RTGS entries from UPLOAD found for declaration date={}", declaration.getDateDeclaration());
                return null;
            }

            if (rtgsList.size() > 1) {
                LOGGER.info("Multiple RTGS entries found from UPLOAD for declaration date={}, bank={}", declaration.getDateDeclaration(), declaration.getCodeBank());
                for (RtgsTotal rtgs : rtgsList) {
                    sendErrorEmail(rtgs, "⚠️ Plusieurs entrées RTGS non traitées from UPLOAD pour cette date: "  + declaration.getDateDeclaration(),mail,emailAddress,emailTo1);
                }
                return null;
            }

            RtgsTotal processedRtgs =    processSingleRtgs(rtgsList.get(0), declaration);  // we already have the declaration
            
            return processedRtgs;
            
    } catch (Exception ex) {   //  added  19/6/25 ****************************************************************************************
        LOGGER.error("Erreur interne dans processRtgsForDeclaration pour déclaration ID: " + declaration.getId(), ex);
        return null;
    }
    	   	
    }

  //  sendRtgsErrorEmail(String mail,  String email_address, String email_address_to_1,  String emailBody, String emailSubject, RtgsTotal rtgsTotal)
    private void sendErrorEmail(RtgsTotal rtgs, String body,String mail,String emailAddress,String emailTo1) {
        String subject = "⚠️ Erreur Traitement RTGS – " + rtgs.getDateDeclaration();
        try {
            
        	//mailService.sendRtgsComparisonEmail(mail, emailAddress, null, emailTo1, body,subject, "o", "o", null, rtgs, false, null);
        	mailService.sendRtgsErrorEmail(mail, emailAddress, emailTo1, body, subject, rtgs);
        } catch (Exception e) {
            LOGGER.info("Impossible d'envoyer l'email d'erreur pour RTGS id={}", rtgs.getId(), e);
        }
    }
    
    @Transactional
    public void processExpiringBeneficiaires() {
        LOGGER.info("Checking beneficiaires with invalid status and past/today DateAllez...");
        emailParameterCache.reload(); // added 26/09/25
        //System.err.println("Checking beneficiaires with invalid status and past/today DateAllez...");
      try {
        
        String activate = emailParameterCache.get("alc_update_logic");
        String alc_use_reminder = emailParameterCache.get("alc_use_reminder");
        String mail = emailParameterCache.get("mail");
        String emailAddress = emailParameterCache.get("email_address");
        String emailTo1 = emailParameterCache.get("email_address_to_1");
        String rawValue = emailParameterCache.get("alc_update_status");
        LOGGER.info("Raw alc_update_status value: '{}'", rawValue);
        //System.err.println("raw alc update : "+rawValue);
        int updateDays = parseIntParameter(rawValue, 1);

    	//int updateDays = parseIntParameter(emailParameterCache.get("alc_update_status"), 1); // default: 1
        String rawNotif = emailParameterCache.get("alc_before_reminder");
        LOGGER.info("Raw alc_before_reminder value: '{}'", rawNotif);
        //System.err.println("raw alc reminder : "+rawNotif);
        int notifyDays = parseIntParameter(rawNotif, 3);
        //int notifyDays = parseIntParameter(emailParameterCache.get("alc_before_reminder"), 3);      // default: 3
        String reminderType = emailParameterCache.get("alc_reminder_type");
        String adminOnly = emailParameterCache.get("alc_adminOnly");
        String userFileOrg = emailParameterCache.get("alc_userFileOrg");
       // System.err.println("activate: "+activate); System.err.println("alc_use_reminder: "+alc_use_reminder);System.err.println("updateDays: "+updateDays); System.err.println("notifyDays: "+notifyDays);
        //System.err.println("reminderType: "+reminderType); System.err.println("adminOnly: "+adminOnly);System.err.println("userFileOrg: "+userFileOrg); System.err.println("adminOnly: "+adminOnly);
        LocalDate now = LocalDate.now();
        if(reminderType ==null) {
        	reminderType="=";
        }
        
        if ("o".equalsIgnoreCase(activate)) {
            LOGGER.info("Beneficiaire Update Status before Date Allez logic is activated via PARAMETRE.");
            //return;
        //}
        
          //  List<Beneficiaire> toUpdate = beneficiaireRepository.findInvalidStatusWithPastOrTodayAllezDate();
        	
            //System.err.println("update day: "+updateDays); System.err.println("notify day: "+notifyDays); System.err.println("reminder type: "+reminderType);
           
            LocalDate updateDate = now.plusDays(updateDays);
            //LocalDate tomorrow = LocalDate.now().plusDays(1);
            List<Beneficiaire> toUpdate = beneficiaireService.findExpiringInvalidStatusBeneficiaires(updateDate, updateDate);
            if (toUpdate.isEmpty()) {
                LOGGER.info("No beneficiaires to update for UPSERV status.");
                return;
            }

            int count = 0;
            //StringBuilder messageBuilder = new StringBuilder();
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String newMessage="Mise à jour auto à la date " + now.format(dateFormatter); // "Mise à jour auto (dateAllez = " ;//+ b.getDateAllez() + ")";
            
            for (Beneficiaire b : toUpdate) {
            	LOGGER.info("Updating NIN {} from status {} to UPSERV", b.getNinBeneficiaire(), b.getStatusBenef());
                b.setStatusBenef("UPSERV");
                //b.setStatusBenefDesc("Mise à jour auto (dateAllez = " + b.getDateAllez() + ")");
                //messageBuilder.append(newMessage).append("b.getDateAllez()");
               // removed 24/6/25  String fullMessage = newMessage + b.getDateAllez() + ")";
                b.setStatusBenefDesc(appendToStatusDesc(b.getStatusBenefDesc(), newMessage));
                count++;
            }

            //beneficiaireRepository.saveAll(toUpdate);
            beneficiaireService.updateBeneficiaires(toUpdate);
            LOGGER.info("Successfully updated {} beneficiaires to status UPSERV.", count);
   
            // Optional: notify by email
            
         // === 2. Group by bank and agency
            Map<String, Map<String, List<Beneficiaire>>> groupedByBankThenAgencyUp = toUpdate.stream()
                .collect(Collectors.groupingBy(
                    Beneficiaire::getCode_org_real,
                    Collectors.groupingBy(Beneficiaire::getCode_agence_use)
                ));

            // === 3. Loop per agency → build + send HTML email
            for (Map.Entry<String, Map<String, List<Beneficiaire>>> bankEntry : groupedByBankThenAgencyUp.entrySet()) {
                String bankCode = bankEntry.getKey();
                Map<String, List<Beneficiaire>> agencyMap = bankEntry.getValue();

                for (Map.Entry<String, List<Beneficiaire>> agencyEntry : agencyMap.entrySet()) {
                    String agencyCode = agencyEntry.getKey();
                    List<Beneficiaire> agencyBenefs = agencyEntry.getValue();

                    if (agencyBenefs.isEmpty()) continue;

                    Beneficiaire first = agencyBenefs.get(0);
                    String username = null;
                    Declaration declaration = null;
                    LocalDate dateDeclaration = null;
                    Long declarationId = null;

                    try {
                        Agence agence = first.getAgence();
                        if (agence != null && agence.getDetail() != null && agence.getDetail().getDeclaration() != null) {
                            declaration = agence.getDetail().getDeclaration();
                            username = declaration.getUsername();
                            dateDeclaration = declaration.getDateDeclaration();
                            declarationId = declaration.getId();
                        }
                    } catch (Exception e) {
                        LOGGER.warn("Unable to resolve declaration for agence '{}', skipping email", agencyCode, e);
                        continue;
                    }

                    // === HTML Body
                    StringBuilder body = new StringBuilder();
                    body.append("<html><body>");
                    body.append("<p>Bonjour,</p>");

                    body.append(String.format(
                        "<p>Les bénéficiaires suivants ont été <strong>mis à jour automatiquement</strong> vers le statut <strong>UPSERV</strong> (départ prévu le <strong>%s</strong>).</p>",
                        updateDate.format(dateFormatter)
                    ));

                    body.append("<p><strong>Déclaration:</strong><br>");
                    body.append("• ID: ").append(declarationId).append("<br>");
                    body.append("• Date: ").append(dateDeclaration != null ? dateDeclaration.format(dateFormatter) : "N/A").append("<br>");
                    body.append("• Agence: ").append(agencyCode).append("<br>");
                    body.append("• Banque: ").append(bankCode).append("</p>");

                    body.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse: collapse;'>");
                    body.append("<thead><tr>")
                        .append("<th>Prénom</th>")
                        .append("<th>Nom</th>")
                        .append("<th>NIN</th>")
                        .append("<th>Date Allez</th>")
                        .append("<th>Date Octroi Change</th>")
                        .append("</tr></thead><tbody>");

                    for (Beneficiaire b : agencyBenefs) {
                        body.append("<tr>")
                            .append("<td>").append(b.getPrenomBeneficiaire()).append("</td>")
                            .append("<td>").append(b.getNomBeneficiaire()).append("</td>")
                            .append("<td>").append(b.getNinBeneficiaire()).append("</td>")
                            .append("<td>").append(b.getDateAllez() != null ? b.getDateAllez().format(dateFormatter) : "N/A").append("</td>")
                            .append("<td>").append(b.getDateOctroiChange() != null ? b.getDateOctroiChange().format(dateFormatter) : "N/A").append("</td>")
                            .append("</tr>");
                    }

                    body.append("</tbody></table>");
                    body.append("<p style='margin-top:20px;'>Cordialement,<br><strong>Portail ALC</strong></p>");
                    body.append("</body></html>");

                    // === Subject
                    String subject = String.format("Mise à jour automatique - Départ prévu le %s", updateDate.format(dateFormatter));

                    // === Send mail
                    try {
                        mailService.sendEmailReminder(
                            mail,
                            emailAddress,
                            emailTo1,
                            emailTo1,
                            subject,
                            adminOnly,
                            userFileOrg,
                            username,
                            body.toString()
                        );
                        LOGGER.info("Email sent for declaration ID {} and agency {}", declarationId, agencyCode);
                    } catch (Exception e) {
                        LOGGER.error("Erreur lors de l’envoi du mail pour agence {}, utilisateur {}", agencyCode, username, e);
                    }
                }
            }
        }   
        /* use reminder or not */
	         if("o".equalsIgnoreCase(alc_use_reminder)) {
	        	 // removed 12/06/26 System.err.println("use reminder");
	        	    // === STEP 2: Notify for those flying in x days ===
	             // Reminder logic
	                LocalDate startDate;
	                LocalDate endDate;

	                if ("=".equals(reminderType)) {
	                    startDate = now.plusDays(notifyDays);
	                    endDate = startDate;
	                } else if ("<=".equals(reminderType)) {
	                    startDate = now.plusDays(1);
	                    endDate = now.plusDays(notifyDays);
	                } else {
	                    LOGGER.warn("Unknown reminder_type '{}'. Skipping reminder logic.", reminderType);
	                    return;
	                }
	                //LocalDate notifyDate = LocalDate.now().plusDays(notifyDays);
	                //LocalDate inThreeDays = LocalDate.now().plusDays(3);
	                List<Beneficiaire> toNotify = beneficiaireService.findExpiringInvalidStatusBeneficiaires(startDate, endDate);//(notifyDate, notifyDate);

	                if (toNotify.isEmpty()) {
	                    LOGGER.info("No beneficiaries to notify between {} and {}", startDate, endDate);
	                    return;
	                }

	                // Group by bank then agency
	                Map<String, Map<String, List<Beneficiaire>>> groupedByBankThenAgency =
	                    toNotify.stream().collect(Collectors.groupingBy(
	                        Beneficiaire::getCode_org_real,
	                        Collectors.groupingBy(Beneficiaire::getCode_agence_use)
	                    ));

	                for (Map.Entry<String, Map<String, List<Beneficiaire>>> bankEntry : groupedByBankThenAgency.entrySet()) {
	                    String bankCode = bankEntry.getKey();
	                    Map<String, List<Beneficiaire>> agencyMap = bankEntry.getValue();

	                    //String to = emailParameterCache.get("bank_email_" + bankCode.toLowerCase());
						/*
						 * if (to == null || to.isEmpty()) {
						 * LOGGER.warn("No email configured for bank '{}', skipping.", bankCode);
						 * continue; }
						 */

	                    //String subject = String.format("Rappel: Bénéficiaires à notifier (%s → %s)",   startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),     endDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

	                   /* StringBuilder body = new StringBuilder();
	                    body.append("Bonjour,\n\n");
	                    body.append("Voici les bénéficiaires à notifier, classés par agence :\n\n");*/

	                    for (Map.Entry<String, List<Beneficiaire>> agencyEntry : agencyMap.entrySet()) {
	                        String agencyCode = agencyEntry.getKey();
	                        List<Beneficiaire> agencyBenefs = agencyEntry.getValue();

	                        if (agencyBenefs.isEmpty()) continue;

	                        // Récupération du username à partir du premier beneficiaire de cette agence
	                        Beneficiaire first = agencyBenefs.get(0);
	                        String username = null;
	                        Declaration declaration=null;
	                        LocalDate dateDeclaration=null;
	                        Long declarationId =null;
	                        try {
	                        	Agence agence = first.getAgence();
	                            if (agence != null && agence.getDetail() != null && agence.getDetail().getDeclaration() != null) {
	                          
	                             declaration = agence.getDetail().getDeclaration();
	                             username = declaration.getUsername();
	                             //System.err.println("usernamle: "+username);
	                             dateDeclaration = declaration.getDateDeclaration();
	                             declarationId = declaration.getId();
	                            }
	                        	
	                        } catch (Exception e) {
	                            LOGGER.warn("Unable to resolve username for agence {}, skipping email", agencyCode);
	                            //System.err.println("Unable to resolve username for agence: "+agencyCode);
	                            continue;
	                        }
	                     // Génère le corps du mail
	                        StringBuilder body = new StringBuilder();
	                        body.append("<html><body>");
	                        body.append("<p>Bonjour,</p>");
	                        body.append("<p><strong>Déclaration ID:</strong> ").append(declarationId).append("<br>");
	                        body.append("<strong>Date Déclaration:</strong> ")
	                            .append(dateDeclaration != null ? dateDeclaration.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "N/A")
	                            .append("<br>");
	                        body.append("<p>Voici les bénéficiaires à notifier pour l'agence <strong>")
	                            .append(agencyCode)
	                            .append("</strong> :</p>");

	                        body.append("<table border='1' cellpadding='5' cellspacing='0' style='border-collapse: collapse;'>");
	                        body.append("<thead><tr>")
	                            .append("<th>Prénom</th>")
	                            .append("<th>Nom</th>")
	                            .append("<th>NIN</th>")
	                            .append("<th>Départ dans (jours)</th>")
	                            .append("<th>Date de départ</th>")
	                            .append("<th>Date Octroi Change</th>")
	                            .append("</tr></thead>");
	                        body.append("<tbody>");

	                        for (Beneficiaire b : agencyBenefs) {
	                            long daysRemaining = ChronoUnit.DAYS.between(LocalDate.now(), b.getDateAllez());

	                            body.append("<tr>")
	                                .append("<td>").append(b.getPrenomBeneficiaire()).append("</td>")
	                                .append("<td>").append(b.getNomBeneficiaire()).append("</td>")
	                                .append("<td>").append(b.getNinBeneficiaire()).append("</td>")
	                                .append("<td>").append(daysRemaining).append("</td>")
	                                .append("<td>").append(b.getDateAllez().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("</td>")
	                                .append("<td>").append(
	                                        b.getDateOctroiChange() != null ?
	                                        b.getDateOctroiChange().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "N/A"
	                                    ).append("</td>")
	                                .append("</tr>");
	                        }

	                        body.append("</tbody></table>");

	                        body.append("<p style='margin-top:20px;'>Cordialement,<br><strong>Portail ALC</strong></p>");
	                        body.append("</body></html>");


	                        String subject = String.format("Rappel ALC - Bénéficiaires à notifier (Départ entre %s → %s)",
	                            startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
	                            endDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

	                    // Send email
	                        try {
	                            mailService.sendEmailReminder(
	                                mail,
	                                emailAddress,
	                                emailTo1,
	                                emailTo1,
	                                subject,
	                                adminOnly,
	                                userFileOrg,
	                                username,
	                                body.toString()
	                            );
	                        } catch (Exception e) {
	                            LOGGER.error("Erreur lors de l’envoi du mail de rappel pour l’agence {}, utilisateur {}", agencyCode, username, e);
	                        }
	                }
	              } /* end  Root MAP */
	         }
        
            
        } catch (Exception e) {
            LOGGER.error("Error during UPSERV status update process", e);
        }
    }
    
    private int parseIntParameter(String key, int defaultValue) {
    	LOGGER.info("parseIntParameter called with: '{}'", key);
    	try {
            if (key == null || key.trim().isEmpty()) {
                LOGGER.warn("parseIntParameter - Null or empty, using default {}", defaultValue);
                return defaultValue;
            }
            return Integer.parseInt(key.trim());
        } catch (NumberFormatException e) {
            LOGGER.warn("parseIntParameter - Invalid value '{}', using default {}", key, defaultValue);
            return defaultValue;
        }
    }

 // Helper method to append text safely
 		private String appendToStatusDesc(String existingDesc, String newMessage) {
 		    if (existingDesc == null || existingDesc.isEmpty()) {
 		    	return newMessage.length() > STATUS_DESC_MAX_LENGTH
 		               ? newMessage.substring(0, STATUS_DESC_MAX_LENGTH - 3) + "..."
 		               : newMessage;
 		    }
 		    
 		    // Avoid adding duplicate messages
 		    if (existingDesc.contains(newMessage)) {
 		        return existingDesc; // Return as-is if the message already exists
 		    }
 		    // Append newMessage if it fits within 3000 chars
 		   StringBuilder sb = new StringBuilder(existingDesc);
 		    sb.append(" | ").append(newMessage);

 		    if (sb.length() > STATUS_DESC_MAX_LENGTH) {
 		        return sb.substring(0, STATUS_DESC_MAX_LENGTH - 3) + "...";
 		    }

 		    return sb.toString();
 		}
 		
 		
 		private File generateRtgsPdf(LocalDate processDate, Map<String, List<RtgsTotal>> grouped,  Map<String, List<Declaration>> matchedDeclarations) throws Exception {
				// Create a temp PDF file
				File tempPdf = File.createTempFile("RTGS_Report_" + processDate, ".pdf");
				
				Document document = new Document(PageSize.A4.rotate(), 36, 36, 54, 36); // Landscape A4
				PdfWriter.getInstance(document, new FileOutputStream(tempPdf));
				document.open();
				
				Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, Color.BLUE);
				Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
				Font normalFont = new Font(Font.HELVETICA, 10);
				
				document.add(new Paragraph("RTGS Comparison Report", titleFont));
				document.add(new Paragraph("Processing Date: " + processDate, normalFont));
				document.add(Chunk.NEWLINE);
				
				for (Map.Entry<String, List<RtgsTotal>> group : grouped.entrySet()) {
				String[] parts = group.getKey().split("\\|");
				String bankCode = parts[0];
				LocalDate effectiveDate = LocalDate.parse(parts[1]);
				
				document.add(new Paragraph("Bank: " + bankCode + " | Date: " + effectiveDate, headerFont));
				document.add(Chunk.NEWLINE);
				
				// Table for RTGS totals
				PdfPTable rtgsTable = new PdfPTable(3);
				rtgsTable.setWidthPercentage(100);
				rtgsTable.addCell(new PdfPCell(new Phrase("RTGS ID", headerFont)));
				rtgsTable.addCell(new PdfPCell(new Phrase("Amount", headerFont)));
				rtgsTable.addCell(new PdfPCell(new Phrase("Date Flag", headerFont)));
				
				for (RtgsTotal rtgs : group.getValue()) {
				rtgsTable.addCell(new Phrase(String.valueOf(rtgs.getId()), normalFont));
				rtgsTable.addCell(new Phrase(rtgs.getTotalAmount().toPlainString(), normalFont));
				rtgsTable.addCell(new Phrase(rtgs.getDateRealFlag(), normalFont));
				}
				
				document.add(rtgsTable);
				document.add(Chunk.NEWLINE);
				
				// Table for matching declarations
				List<Declaration> declarations = matchedDeclarations.get(group.getKey());
				if (declarations != null && !declarations.isEmpty()) {
				PdfPTable declTable = new PdfPTable(3);
				declTable.setWidthPercentage(100);
				declTable.addCell(new PdfPCell(new Phrase("Declaration ID", headerFont)));
				declTable.addCell(new PdfPCell(new Phrase("Amount", headerFont)));
				declTable.addCell(new PdfPCell(new Phrase("User", headerFont)));
				
				for (Declaration d : declarations) {
				   declTable.addCell(new Phrase(String.valueOf(d.getId()), normalFont));
				   declTable.addCell(new Phrase(String.valueOf(d.getTotalContreValeur()), normalFont));
				   declTable.addCell(new Phrase(d.getUsername(), normalFont));
				}
				
				document.add(declTable);
				}
				
				document.add(Chunk.NEWLINE);
				document.add(new LineSeparator());
				document.add(Chunk.NEWLINE);
				}
				
				document.close();
				return tempPdf;
				}
 		
 		
 		public static class RtgsComparisonResult {
 		    private final String bankCode;
 		    private final LocalDate effectiveDate;
 		    private final boolean match;
 		    private final BigDecimal sumDeclarations;
 		    private final BigDecimal sumBeneficiaires;
 		    private final BigDecimal totalRtgsAmount;
 		    private final List<RtgsTotal> rtgsList;
 		    private final List<Declaration> declarations;

 		    public RtgsComparisonResult(String bankCode, LocalDate effectiveDate,
 		                                boolean match, BigDecimal sumDeclarations, BigDecimal sumBeneficiaires,
 		                                BigDecimal totalRtgsAmount, List<RtgsTotal> rtgsList, List<Declaration> declarations) {
 		        this.bankCode = bankCode;
 		        this.effectiveDate = effectiveDate;
 		        this.match = match;
 		        this.sumDeclarations = sumDeclarations;
 		        this.sumBeneficiaires = sumBeneficiaires;
 		        this.totalRtgsAmount = totalRtgsAmount;
 		        this.rtgsList = rtgsList;
 		        this.declarations = declarations;
 		    }

			public String getBankCode() {
				return bankCode;
			}

			public LocalDate getEffectiveDate() {
				return effectiveDate;
			}

			public boolean isMatch() {
				return match;
			}

			public BigDecimal getSumDeclarations() {
				return sumDeclarations;
			}

			public BigDecimal getSumBeneficiaires() {
				return sumBeneficiaires;
			}

			public BigDecimal getTotalRtgsAmount() {
				return totalRtgsAmount;
			}

			public List<RtgsTotal> getRtgsList() {
				return rtgsList;
			}

			public List<Declaration> getDeclarations() {
				return declarations;
			}

 		    // getters
 		}
 		
 		private File generateCombinedRtgsPdf_1(LocalDate processDate, List<RtgsComparisonResult> comparisons) throws Exception {
 		    File tempPdf = File.createTempFile("RTGS_Report_" + processDate, ".pdf");
 		    Document document = new Document();
 		    PdfWriter.getInstance(document, new FileOutputStream(tempPdf));
 		    document.open();
 		    document.add(new Paragraph("Rapport RTGS global du " + processDate));
 		    document.add(new Paragraph("====================================="));
 		    
 		    for (RtgsComparisonResult c : comparisons) {
 		        document.add(new Paragraph("Banque: " + c.getBankCode() + 
 		            " | Date: " + c.getEffectiveDate() + 
 		            " | Statut: " + (c.isMatch() ? "✅ MATCHED" : "❌ MISMATCH")));
 		        document.add(new Paragraph("Somme Déclarations: " + c.getSumDeclarations() + 
 		            " | Bénéficiaires: " + c.getSumBeneficiaires() + 
 		            " | RTGS Total: " + c.getTotalRtgsAmount()));
 		        document.add(new Paragraph("RTGS IDs: " + c.getRtgsList().stream()
 		            .map(rtgs -> rtgs.getId().toString())
 		            .collect(Collectors.joining(", "))));
 		        document.add(new Paragraph("Déclarations IDs: " + c.getDeclarations().stream()
 		            .map(d -> d.getId().toString())
 		            .collect(Collectors.joining(", "))));
 		        document.add(new Paragraph("-------------------------------------"));
 		    }
 		    document.close();
 		    return tempPdf;
 		}
 		
 		private File generateCombinedRtgsPdf(LocalDate processDate, List<RtgsComparisonResult> comparisons) throws Exception {
 		    File outputFile = File.createTempFile("RTGS_Report_" + processDate, ".pdf");

 		    Document document = new Document(PageSize.A4, 36, 36, 54, 36);
 		    PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(outputFile));
 		    document.open();

 		    // --- Fonts ---
 		    Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
 		    Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
 		    Font normalFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
 		    Font matchedFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(0, 128, 0)); // green
 		    Font statusFont = new Font(Font.HELVETICA, 11, Font.BOLD, Color.WHITE);
 		    Font errorFont = new Font(Font.HELVETICA, 10, Font.ITALIC, Color.ORANGE);

 		    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

 		    // --- Title ---
 		    String formattedDate = processDate.format(dateFormatter);
 		    Paragraph title = new Paragraph("Rapport RTGS global du " + formattedDate, titleFont);
 		    title.setAlignment(Element.ALIGN_CENTER);
 		    title.setSpacingAfter(20);
 		    document.add(title);

 		    for (RtgsComparisonResult result : comparisons) {
 		        try {
 		            // --- Format date safely ---
 		            String dateStr = "N/A";
 		            if (result.getEffectiveDate() != null) {
 		                //LocalDate localDate = result.getEffectiveDate()        .toInstant().atZone(ZoneId.systemDefault()) .toLocalDate();
 		            	dateStr = result.getEffectiveDate().format(dateFormatter); //dateStr = localDate.format(dateFormatter);
 		            }

 		            // --- Bank header ---
 		            Paragraph header = new Paragraph(
 		                    "Banque: " + safe(result.getBankCode()) + " | Date: " + dateStr,
 		                    headerFont
 		            );
 		            header.setSpacingBefore(10);
 		            header.setSpacingAfter(5);
 		            document.add(header);

 		        // --- Status (Match / Mismatch) ---
 		            if (result.isMatch()) {
 		                Paragraph statusP = new Paragraph("✅ MONTANTS IDENTIQUES", matchedFont);
 		                statusP.setSpacingAfter(8);
 		                document.add(statusP);
 		            } else {
 		                PdfPTable statusTable = new PdfPTable(1);
 		                statusTable.setWidthPercentage(100);

 		                PdfPCell cell = new PdfPCell(new Phrase("❌ MONTANTS DIFFÉRENTS", statusFont));
 		                cell.setBackgroundColor(Color.RED);
 		                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
 		                cell.setPadding(6f);
 		                cell.setBorder(Rectangle.NO_BORDER);
 		                statusTable.addCell(cell);
 		                statusTable.setSpacingAfter(8);
 		                document.add(statusTable);
 		            }

 		            // --- Info section ---
 		        // RTGS and Declarations IDs
 		           String rtgsIds = result.getRtgsList() != null && !result.getRtgsList().isEmpty()
 		                   ? result.getRtgsList().stream()
 		                           .map(r -> String.valueOf(r.getId()))
 		                           .collect(Collectors.joining(", "))
 		                   : "N/A";

 		           String decIds = result.getDeclarations() != null && !result.getDeclarations().isEmpty()
 		                   ? result.getDeclarations().stream()
 		                           .map(d -> String.valueOf(d.getId()))
 		                           .collect(Collectors.joining(", "))
 		                   : "N/A";
 		            String infoText =
 		                    "Somme Déclarations: " + safe(result.getSumDeclarations()) +"\n" +
 		                    "Bénéficiaires: " + safe(result.getSumBeneficiaires()) +"\n" +
 		                    "RTGS Total: " + safe(result.getTotalRtgsAmount()) + "\n" +
 		                    "RTGS IDs: " + rtgsIds+ "\n"+  //safe(joinIds(result.getRtgsList())) + "\n" +
 		                    "Déclarations IDs: " + decIds; //safe(joinIds(result.getDeclarations()));

 		            Paragraph info = new Paragraph(infoText, normalFont);
 		            info.setSpacingAfter(10);
 		            document.add(info);

 		            // --- Separator line ---
 		            Paragraph separator = new Paragraph("-------------------------------------", normalFont);
 		            separator.setSpacingAfter(10);
 		            document.add(separator);

 		        } catch (Exception e) {
 		            Paragraph error = new Paragraph(
 		                    "Erreur lors du traitement d’un résultat: " + e.getMessage(),  errorFont);
 		            error.setSpacingAfter(10);
 		            document.add(error);
 		        }
 		    }

 		    document.close();
 		    writer.close();

 		    return outputFile;
 		}
 		
 		private File generateCombinedRtgsPdf_Version(LocalDate processDate, List<RtgsComparisonResult> comparisons) throws Exception {
 		    File tempPdf = File.createTempFile("RTGS_Report_" + processDate, ".pdf");

 		    Document document = new Document(PageSize.A4, 36, 36, 54, 36);
 		    PdfWriter.getInstance(document, new FileOutputStream(tempPdf));
 		    document.open();

 		    Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
 		    Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD);
 		    Font normalFont = new Font(Font.HELVETICA, 11, Font.NORMAL);
 		    Font greenFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(0, 128, 0));
 		    Font redFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(200, 0, 0));

 		    // Title
 		    Paragraph title = new Paragraph("Rapport RTGS global du " + processDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), titleFont);
 		    title.setAlignment(Element.ALIGN_CENTER);
 		    title.setSpacingAfter(15f);
 		    document.add(title);

 		    // Line separator
 		    document.add(new Paragraph("=====================================\n", headerFont));

 		    for (RtgsComparisonResult result : comparisons) {
 		        String bankCode = safe(result.getBankCode());
 		        String dateStr = (result.getEffectiveDate() != null)
 		                ? result.getEffectiveDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
 		                : "N/A";

 		        // Bank + Date line
 		        Paragraph bankInfo = new Paragraph("Banque: " + bankCode + " | Date: " + dateStr, headerFont);
 		        document.add(bankInfo);

 		        // Status (MATCHED / NOT MATCHED)
 		        String statusText = result.isMatch() ? "MATCHED" : "NOT MATCHED";
 		        Font statusFont = result.isMatch() ? greenFont : redFont;
 		        Paragraph statusPara = new Paragraph("Statut: " + statusText, statusFont);
 		        document.add(statusPara);

 		        // Summary line
 		        document.add(new Paragraph(
 		                "Somme Déclarations: " + safe(result.getSumDeclarations()) +
 		                " | Bénéficiaires: " + safe(result.getSumBeneficiaires()) +
 		                " | RTGS Total: " + safe(result.getTotalRtgsAmount()), normalFont));

 		        // RTGS and Declarations IDs
 		        String rtgsIds = result.getRtgsList() != null && !result.getRtgsList().isEmpty()
 		                ? result.getRtgsList().stream()
 		                        .map(r -> String.valueOf(r.getId()))
 		                        .collect(Collectors.joining(", "))
 		                : "N/A";

 		        String decIds = result.getDeclarations() != null && !result.getDeclarations().isEmpty()
 		                ? result.getDeclarations().stream()
 		                        .map(d -> String.valueOf(d.getId()))
 		                        .collect(Collectors.joining(", "))
 		                : "N/A";

 		        document.add(new Paragraph("RTGS IDs: " + rtgsIds, normalFont));
 		        document.add(new Paragraph("Déclarations IDs: " + decIds, normalFont));

 		        // Separator line
 		        Paragraph separator = new Paragraph("-------------------------------------\n", headerFont);
 		        separator.setSpacingAfter(10f);
 		        document.add(separator);
 		    }

 		    document.close();
 		    return tempPdf;
 		}
 		
 		private File generateCombinedRtgsPdf_Table_version(LocalDate processDate, List<RtgsComparisonResult> comparisons) throws Exception {
 		    File tempPdf = File.createTempFile("RTGS_Report_" + processDate, ".pdf");

 		    Document document = new Document(PageSize.A4.rotate(), 36, 36, 54, 36); // landscape for wider table
 		    PdfWriter.getInstance(document, new FileOutputStream(tempPdf));
 		    document.open();

 		    // Fonts
 		    Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
 		    Font headerFont = new Font(Font.HELVETICA, 11, Font.BOLD);
 		    Font normalFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
 		    Font greenFont = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(0, 128, 0));
 		    Font redFont = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(200, 0, 0));

 		    // Title
 		    Paragraph title = new Paragraph("Rapport RTGS global du " + processDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), titleFont);
 		    title.setAlignment(Element.ALIGN_CENTER);
 		    title.setSpacingAfter(15f);
 		    document.add(title);

 		    // Table setup
 		    PdfPTable table = new PdfPTable(7);
 		    table.setWidthPercentage(100);
 		    table.setSpacingBefore(10f);
 		    table.setSpacingAfter(10f);
 		    table.setWidths(new float[]{10f, 12f, 10f, 15f, 15f, 20f, 20f});

 		    // Header row
 		    addHeaderCell(table, "Banque", headerFont);
 		    addHeaderCell(table, "Date", headerFont);
 		    addHeaderCell(table, "Statut", headerFont);
 		    addHeaderCell(table, "Somme Déclarations", headerFont);
 		    addHeaderCell(table, "RTGS Total", headerFont);
 		    addHeaderCell(table, "RTGS IDs", headerFont);
 		    addHeaderCell(table, "Déclarations IDs", headerFont);

 		    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

 		    boolean alternate = false; // for alternating row color

 		    for (RtgsComparisonResult result : comparisons) {
 		        Color bgColor = alternate ? new Color(245, 245, 245) : Color.WHITE;
 		        alternate = !alternate;

 		        String bankCode = safe(result.getBankCode());
 		        String dateStr = (result.getEffectiveDate() != null)
 		                ? result.getEffectiveDate().format(dateFormatter)
 		                : "N/A";

 		        String statusText = result.isMatch() ? "MATCHED" : "NOT MATCHED";
 		        Font statusFont = result.isMatch() ? greenFont : redFont;

 		        String rtgsIds = result.getRtgsList() != null && !result.getRtgsList().isEmpty()
 		                ? result.getRtgsList().stream().map(r -> String.valueOf(r.getId())).collect(Collectors.joining(", "))
 		                : "N/A";

 		        String decIds = result.getDeclarations() != null && !result.getDeclarations().isEmpty()
 		                ? result.getDeclarations().stream().map(d -> String.valueOf(d.getId())).collect(Collectors.joining(", "))
 		                : "N/A";

 		        addCell(table, bankCode, normalFont, bgColor);
 		        addCell(table, dateStr, normalFont, bgColor);
 		        addCell(table, statusText, statusFont, bgColor);
 		        addCell(table, safe(result.getSumDeclarations()), normalFont, bgColor);
 		        addCell(table, safe(result.getTotalRtgsAmount()), normalFont, bgColor);
 		        addCell(table, rtgsIds, normalFont, bgColor);
 		        addCell(table, decIds, normalFont, bgColor);
 		    }

 		    document.add(table);
 		    document.close();
 		    return tempPdf;
 		}

 		// ---------- Helper methods ----------

 		private static void addHeaderCell(PdfPTable table, String text, Font font) {
 		    PdfPCell cell = new PdfPCell(new Phrase(text, font));
 		    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
 		    cell.setBackgroundColor(new Color(200, 200, 200));
 		    cell.setPadding(5f);
 		    table.addCell(cell);
 		}

 		private static void addCell(PdfPTable table, String text, Font font, Color bgColor) {
 		    PdfPCell cell = new PdfPCell(new Phrase(text, font));
 		    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
 		    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
 		    cell.setBackgroundColor(bgColor);
 		    cell.setPadding(4f);
 		    table.addCell(cell);
 		}

 	 		// --- Helper methods ---
 		private static String safe(Object o) {
 		    return (o == null) ? "N/A" : o.toString();
 		}

 		private static String joinIds(List<?> list) {
 		    if (list == null || list.isEmpty()) return "N/A";
 		    StringBuilder sb = new StringBuilder();
 		    for (Object o : list) {
 		        if (sb.length() > 0) sb.append(", ");
 		        sb.append(o);
 		    }
 		    return sb.toString();
 		}
 		
 		private String buildGlobalEmailHtml(List<RtgsComparisonResult> comparisons) {
 		    StringBuilder html = new StringBuilder("<html><body>");
 		    html.append("<h3>Comparaison RTGS vs Déclarations – Global</h3>");
 		    for (RtgsComparisonResult c : comparisons) {
 		        html.append("<h4>Banque: ").append(c.getBankCode())
 		            .append(" | Date: ").append(c.getEffectiveDate()).append("</h4>");
 		        html.append(c.isMatch() ? "<p style='color:green'>✅ MONTANTS IDENTIQUES</p>"
 		                                : "<p style='color:red'>❌ MONTANTS DIFFÉRENTS</p>");
 		        html.append("<p>Somme Déclarations: ").append(c.getSumDeclarations())
 		            .append("<br/>Bénéficiaires: ").append(c.getSumBeneficiaires())
 		            .append("<br/>RTGS Total: ").append(c.getTotalRtgsAmount()).append("</p>");
 		    }
 		    html.append("</body></html>");
 		    return html.toString();
 		}


 		@Transactional
 		public void processRtgsTotals(String processedFlag, String bankCode, LocalDate startDate, LocalDate endDate) {
 		    LOGGER.info("RTGS process started manually or scheduled using PARAM BANK and date Range at {}", LocalDateTime.now());
 		    emailParameterCache.reload();

 		    String activate = emailParameterCache.get("alc_rtgs_logic");
 		    if (!"o".equalsIgnoreCase(activate)) {
 		        LOGGER.info("RTGS logic is deactivated via PARAMETRE.");
 		        return;
 		    }

 		    // === 1️ Load entries based on mode ===
 		    List<RtgsTotal> entries;

 		    if (processedFlag == null && bankCode == null && startDate == null && endDate == null) {
 		        // Normal mode — daily run (unprocessed only, limited to 100)
 		        entries = rtgsRepo.findTop100ByProcessedOrderByDateDeclarationAsc("n");
 		        LOGGER.info("Running scheduled RTGS job, Normal mode — daily run (unprocessed only, limited to 100) ({} unprocessed entries).", entries.size());
 		    } else {
 		        //  Manual mode — reprocessing with parameters
 		        entries = rtgsRepo.findRtgsTotalsFlexible(processedFlag, bankCode, startDate, endDate);
 		        LOGGER.info("Running manual RTGS reprocess with filters: processed={}, bank={}, start={}, end={}",
 		                processedFlag, bankCode, startDate, endDate);
 		    }

 		    if (entries.isEmpty()) {
 		        LOGGER.info("No RTGS totals found for processing at {}", LocalDateTime.now());
 		        return;
 		    }

 		    // === 2️⃣ Group entries by bank + date ===
 		    Set<LocalDate> allDates = entries.stream()
 		            .map(rtgs -> rtgs.getDateDeclarationReal() != null ? rtgs.getDateDeclarationReal() : rtgs.getDateDeclaration())
 		            .collect(Collectors.toSet());

 		    Set<String> allBanks = entries.stream()
 		            .map(RtgsTotal::getBankCode)
 		            .collect(Collectors.toSet());

 		    LOGGER.info("Processing totals for banks={} and dates={}", allBanks, allDates);

 		    Map<String, List<RtgsTotal>> grouped = entries.stream()
 		            .collect(Collectors.groupingBy(rtgs ->
 		                    rtgs.getBankCode() + "|" +
 		                    (rtgs.getDateDeclarationReal() != null ? rtgs.getDateDeclarationReal() : rtgs.getDateDeclaration())
 		            ));

 		    Map<String, List<Declaration>> matchedDeclarationsMap = new HashMap<>();
 		    List<RtgsComparisonResult> allComparisons = new ArrayList<>();

 		    // === 3️⃣ Process each group ===
 		    for (Map.Entry<String, List<RtgsTotal>> group : grouped.entrySet()) {
 		        String[] parts = group.getKey().split("\\|");
 		        String bank = parts[0];
 		        LocalDate date = LocalDate.parse(parts[1]);

 		        List<Declaration> decls = decRepo.findByCodeBankAndDateDeclaration(bank, date);
 		        matchedDeclarationsMap.put(group.getKey(), decls);

 		        RtgsComparisonResult result = processSingleRtgsGroup(bank, date, group.getValue());
 		        if (result != null) allComparisons.add(result);
 		    }

 		    if (allComparisons.isEmpty()) {
 		        LOGGER.info("Aucun groupe RTGS valide trouvé. PDF et email non générés.");
 		        return;
 		    }

 		    // === 4️⃣ Generate PDF and send email ===
 		    String genFlag = emailParameterCache.get("alc_rtgs_pdf_gen");
 		    if (!"o".equalsIgnoreCase(genFlag)) {
 		        LOGGER.info("PDF generation disabled (alc_rtgs_pdf_gen != 'o')");
 		        return;
 		    }

 		    File pdf = null;
 		    try {
 		        pdf = generateCombinedRtgsPdf_Version(LocalDate.now(), allComparisons);
 		    } catch (Exception e) {
 		        LOGGER.error("Error generating RTGS PDF", e);
 		    }

 		    if (pdf == null) {
 		        LOGGER.warn("PDF generation failed. Skipping copy and email.");
 		        return;
 		    }
 		   // Copy to all paths
            if (pdf != null) {
                 String paths = emailParameterCache.get("alc_rtgs_pdf_path");
	                if (paths != null && !paths.trim().isEmpty()) {
	                    for (String rawPath : paths.split(";")) {
	                    	Path target = null;
	                    	try { 
		                    	target = Paths.get(rawPath.trim(), pdf.getName());
		                        Files.copy(pdf.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
		                        LOGGER.info("PDF copied successfully to {}", target);
		                    } catch (IOException ioEx) {
		                    	LOGGER.error("Failed to copy PDF to {}", target != null ? target : rawPath, ioEx);
		                    }
	                    }
	                }else {
	                    LOGGER.info("No RTGS PDF path configured in 'alc_rtgs_pdf_path'");
	                }
	        	} else {
	                LOGGER.info("PDF generation failed, skipping copy step.");
	            }
 		   // copyPdfToConfiguredPaths(pdf);

 		    String pdfMailFlag = emailParameterCache.get("alc_rtgs_pdf_email");
 		    if ("o".equalsIgnoreCase(pdfMailFlag)) {
 		        try {
 		            String adminOnly = emailParameterCache.get("alc_rtgs_email_admin");
 		            String emailSubject = "Rapport RTGS du " + LocalDate.now();
 		            String htmlBody = buildGlobalEmailHtml(allComparisons);
 		            mailService.sendGlobalRtgsReportEmail(
 		                    emailParameterCache.get("mail"),
 		                    emailParameterCache.get("email_address"),
 		                    emailParameterCache.get("email_address_to_1"),
 		                    emailSubject, adminOnly, htmlBody, pdf, matchedDeclarationsMap
 		            );
 		        } catch (Exception e) {
 		            LOGGER.error("Error sending RTGS email", e);
 		        }
 		    } else {
 		        LOGGER.info("RTGS global email sending disabled (alc_rtgs_pdf_email != 'o').");
 		    }
 		}

 		
 		
 		
}

