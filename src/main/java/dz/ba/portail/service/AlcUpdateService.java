package dz.ba.portail.service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfReader;

import dz.ba.portail.bean.SessionMB;
import dz.ba.portail.model.Agence;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.BeneficiaireDiffPayload;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.DeclarationUpdate;
import dz.ba.portail.model.Detail;
import dz.ba.portail.model.Tuteur;
import dz.ba.portail.repo.DeclarationUpdateRepo;
import dz.ba.portail.util.BeneficiaireMatchResult;
import dz.ba.portail.util.BeneficiaryValidationResult;
import dz.ba.portail.util.DeclarationUpdateHelper;
import dz.ba.portail.util.EmailParameterCache;
import dz.ba.portail.util.UpdateValidationResult;

@Service
@Transactional
public class AlcUpdateService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AlcUpdateService.class);
    private final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final ALCService aLCService; // your existing service with saveBenef, saveDeclarationWithoutFlush, etc.
    private final DeclarationUpdateRepo declarationUpdateRepository; // or use aLCService.saveDeclarationUpdate if you have it
    private final MailService mailService;
    private final AlcCentralUpdateNotifier alcCentralUpdateNotifier;
    private final EmailParameterCache emailParameterCache;

    //@Autowired
    public AlcUpdateService(ALCService aLCService,DeclarationUpdateRepo declarationUpdateRepository, MailService mailService, AlcCentralUpdateNotifier alcCentralUpdateNotifier,EmailParameterCache emailParameterCache) {
        this.aLCService = aLCService;
        this.declarationUpdateRepository = declarationUpdateRepository;
        this.mailService = mailService;
        this.alcCentralUpdateNotifier=alcCentralUpdateNotifier;
        this.emailParameterCache=emailParameterCache;
    }

    /**
     * Apply selected matches for the given file context.
     * This method preserves your original logic, but:
     *  - keeps one DeclarationUpdate row per Beneficiaire
     *  - generates a single merged PDF containing all diffs (using iText2 PdfCopy)
     *  - sends one notification email after processing
     */
    public void applyMatchesForFile(
            List<BeneficiaireMatchResult> resultBenef,
            UpdateValidationResult validationResult,
            dz.ba.portail.model.Files fuzzyFileSelected,
            SessionMB sessionMB,
            String filename,
            String newFileName,
            String path_in_dest,
            String pathAll,
            String mail,
            String email_address,
            String email_address_to_1,
            String destinationFallback // optional, if you want to pass a fallback destination
    ) {
        MDC.put("BankName", sessionMB.getOrg_abreviation());
        MDC.put("UserName", sessionMB.getCurrentUser());

        Declaration declaration = null;
        Declaration dUP = null;

        List<BeneficiaireDiffPayload> successfulDiffs = new ArrayList<>();
        List<String> applyErrors = new ArrayList<>();
        // Keep track of saved DeclarationUpdate entities so we can update pdfFileName later
        List<DeclarationUpdate> savedDeclarationUpdates = new ArrayList<>();
        // Keep generated per-benef PDF bytes (for merging afterwards)
        List<byte[]> perBenefPdfBytes = new ArrayList<>();

        try {
            boolean anySelectionMade = resultBenef.stream()
                    .anyMatch(match -> match.getSelectedMatchId() != null || match.isUserConfirmedNew());
            if (!anySelectionMade) {
                FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Aucune action",
                        "Aucun bénéficiaire sélectionné ou confirmé. Veuillez en choisir au moins un.");
                FacesContext.getCurrentInstance().addMessage("msgs", msg);
                return;
            }

            String destination = pathAll; // will be adjusted per your switch logic later
            for (BeneficiaireMatchResult match : resultBenef) {
                try {
                    // Create local OBJECT_MAPPER per method is fine (we have one above)
                    Beneficiaire selected = match.getSelectedMatch();
                    Long selectedId = match.getSelectedMatchId();

                    // If an explicit selectedId was provided, ensure selectedMatchB is set
                    if (selectedId != null) {
                        Beneficiaire selected1 = match.getDbMatches().stream()
                                .filter(b -> selectedId.equals(b.getIdBenef()))
                                .findFirst().orElse(null);
                        match.setSelectedMatchB(selected1);
                    }

                    // Handle new confirmed beneficiary
                    if (match.isUserConfirmedNew()) {
                        Beneficiaire newBenef = match.getXmlBeneficiaire();
                        Beneficiaire saved = aLCService.saveBenef(newBenef);
                        LOGGER.info("New Beneficiaire saved: {}", saved.getNomBeneficiaire());
                        // for new benefs, we may still want a DeclarationUpdate row (optionally) — keep current behaviour:
                        // we continue to next iteration if you don't want a DeclarationUpdate for new beneficiaries.
                    }

                    if (selected != null) {
                        // 1) backup shallow copy for diff
                        Beneficiaire oldCopy = DeclarationUpdateHelper.shallowCopyBeneficiaire(selected);
                        LOGGER.info("Before update: {}", oldCopy);

                        // 2) apply xml updates on selected (in-memory)
                        Beneficiaire xml = match.getXmlBeneficiaire();
                        DeclarationUpdateHelper.applyBeneficiaireUpdates(selected, xml);
                        selected.setStatusBenef("UP");
                        selected.setColorBenef("purple");
                        selected.setStatusBenefDesc(aLCService.appendToStatusDesc(selected.getStatusBenefDesc(), "Updated via XML"));
                        Tuteur resolved = xml.getTuteur() != null ? aLCService.findOrCreateTuteur(xml.getTuteur()) : null;
                        DeclarationUpdateHelper.updateIfChanged(selected::setTuteur, selected.getTuteur(), resolved);

                        LOGGER.info("After update before save: {}", selected);

                        // 3) handle agence code changes
                        Agence agence = selected.getAgence();
                        String codeAgenceXML = xml.getCode_agence_use();
                        boolean agenceBankXML = false;
                        if (codeAgenceXML != null) {
                            agenceBankXML = aLCService.validateAgenceBanqueDB(codeAgenceXML);
                        } else {
                            codeAgenceXML = "000000";
                        }

                        if (agence != null && agence.getDetail() != null && agence.getDetail().getDeclaration() != null) {
                            declaration = agence.getDetail().getDeclaration();
                            Detail detail = agence.getDetail();

                            if (agenceBankXML) {
                                String codeAgence = agence.getCodeAgence();
                                if (!Objects.equals(codeAgence, codeAgenceXML)) {
                                    LOGGER.info("Ancien code Agence: {}, different du XML code Agence: {}", codeAgence, codeAgenceXML);
                                    Agence newAgence = new Agence();
                                    newAgence.setCodeAgence(codeAgenceXML);
                                    Agence savedAgence = aLCService.saveAgence(newAgence);
                                    if (savedAgence != null) {
                                        savedAgence.setDetail(detail);
                                        selected.setAgence(savedAgence);
                                        LOGGER.info("Saved and attached new agence: {}", savedAgence.getCodeAgence());
                                    }
                                }
                            }
                        }

                        // 4) apply declaration-level updates based on beneficiary changes
                        if (declaration != null) {
                            LOGGER.info("Declaration from selected beneficiaire is not null (id={})", declaration.getId());
                            if (match.isDeclarationMismatch()) {
                                LOGGER.info("Selected match has declaration mismatch -> change declaration of selected to use the declaration XML");
                            } else {
                                LOGGER.info("Selected match has not declaration mismatch -> use declaration of selected");
                            }
                            DeclarationUpdateHelper.applyBeneficiaireUpdateToDeclaration(declaration, oldCopy, selected, sessionMB.getOrg_abreviation(), sessionMB.getCurrentUser());
                        }

                        // 5) persist beneficiary & declaration (your aLCService methods)
                        Beneficiaire savedBenef = aLCService.saveBenef(selected);
                        LOGGER.info("After Update and save Beneficiare: {}", savedBenef);

                        dUP = aLCService.saveDeclarationWithoutFlush(declaration);
                        if (dUP != null) {
                            LOGGER.info("After Update and save Declaration not null: {}", dUP.getId());
                        } else {
                            LOGGER.info("After Update and save Declaration is NULL");
                        }

                        // 6) validation checks before declarationUpdate creation
                       // removed 28/09/25  String diff = 
                        		Map<String, Object> diffs = DeclarationUpdateHelper.generateBeneficiaireDiffJson(oldCopy, selected);
                        		String diffJson = OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(Collections.singletonMap("changes", diffs));
					            LOGGER.info("diff JSON OldCopy and Selected : " + diffJson);
                        boolean noChanges = diffJson.equals("{}") || diffJson.trim().isEmpty();
                        BeneficiaryValidationResult vr = validationResult.getResultsByBenef().get(match);
                        boolean hasDocRequirement = vr != null && !vr.getFieldsRequiringDocs().isEmpty();
                        boolean docUploaded = match.getJustificatifUploadId() != null;

                        if (vr != null && vr.isBlockUpdate()) {
                            applyErrors.add("Bénéficiaire " + match.getXmlBeneficiaire().getNinBeneficiaire() + " bloqué : " + String.join(", ", vr.getViolationMessages()));
                            LOGGER.info("Benef bloqué: {} : {}", match.getXmlBeneficiaire().getNinBeneficiaire(), String.join(", ", vr.getViolationMessages()));
                            continue; // do not update this benef further
                        }

                        // 7) Find existing DeclarationUpdate for this declaration/benef if present
                        DeclarationUpdate up = null;
                        if (dUP == null) {
                            // fallback: create a synthetic id or continue with skip - but preserve original logic
                            throw new IllegalStateException("Declaration (dUP) is null for beneficiary: " + selected.getIdBenef());
                        }

                        String pdfFileName = newFileName.substring(0, newFileName.lastIndexOf(".")) + "_DECL_UP_" + dUP.getId() + ".pdf";
                        if (noChanges) {
                            LOGGER.info("No changes for benef, search for Declaration Update in DB");
                            up = aLCService.findDeclarationUpdate(dUP.getId(), match.getSelectedMatchId());
                        }

                        if (up == null) {
                            LOGGER.info("DeclarationUpdate is null -> create new one");
                            up = new DeclarationUpdate();
                            up.setDeclarationId(dUP.getId());
                            up.setDiffDescription(diffJson);
                            up.setDateUpdate(LocalDate.now());
                            up.setDateTimeUpdate(LocalDateTime.now());
                            up.setUsername(sessionMB.getCurrentUser());
                            up.setNewFileName(newFileName);
                            up.setFileName(filename);
                            up.setCodeBank(sessionMB.getCode_organisme());
                            // We'll set pdfFileName later once we generate merged PDF
                            up.setPdfFileName(pdfFileName); // temporary, will override with merged PDF name
                            up.setIdBenef(selected.getIdBenef());
                            up.setNinBeneficiaire(match.getXmlBeneficiaire().getNinBeneficiaire());
                            up.setNumeroPassport(match.getXmlBeneficiaire().getNumeroPassport());
                            up.setOrganisme(sessionMB.getOrg_abreviation());
                        } else {
                            // update existing up fields if needed
                            up.setDiffDescription(diffJson);
                            up.setDateUpdate(LocalDate.now());
                            up.setDateTimeUpdate(LocalDateTime.now());
                            up.setUsername(sessionMB.getCurrentUser());
                        }

                        // 8) Build commentsJson (merge existing comments if any)
                        ObjectNode commentsJson;
                        try {
                            if (up.getComments() != null && !up.getComments().trim().isEmpty()) {
                                commentsJson = (ObjectNode) OBJECT_MAPPER.readTree(up.getComments());
                            } else {
                                commentsJson = OBJECT_MAPPER.createObjectNode();
                            }
                        } catch (Exception e) {
                            commentsJson = OBJECT_MAPPER.createObjectNode();
                        }

                        if (hasDocRequirement && !docUploaded) {
                            up.setStatus("PENDING");
                            commentsJson.put("Reason", "Champs modifiés nécessitant un justificatif non fourni");
                            commentsJson.put("FieldsRequiringDocs", vr.getFieldsRequiringDocs().toString());
                        } else {
                            up.setStatus("DONE");
                        }

                        if (xml != null) {
                            commentsJson.put("NIN", xml.getNinBeneficiaire());
                            commentsJson.put("Pass", xml.getNumeroPassport());
                            commentsJson.put("Nom", xml.getNomBeneficiaire());
                            commentsJson.put("Prenom", xml.getPrenomBeneficiaire());
                        }
                        if (hasDocRequirement) {
                            commentsJson.put("RequireDocsFor", vr.getFieldsRequiringDocs().toString());
                        }
                        if (docUploaded) {
                            commentsJson.put("JustifOrig", match.getJustificatifOriginalName());
                            commentsJson.put("JustifRenomme", match.getJustificatifRenamed());
                            commentsJson.put("JustifID", match.getJustificatifUploadId());
                        }

                        String commentStr = commentsJson.toString();
                        if (commentStr.length() > 3500) {
                            commentStr = commentStr.substring(0, 3500) + "...";
                        }
                        up.setComments(commentStr);

                        // 9) Save DeclarationUpdate now so up has an id (you used up1 previously)
                        DeclarationUpdate upSaved = aLCService.saveDeclarationUpdate(up);
                        if (upSaved != null) {
                            LOGGER.info("Saved DeclarationUpdate id: {}", upSaved.getId());
                        }
                        savedDeclarationUpdates.add(upSaved);
                     // === 4 Add payload for successful updates ===
                        BeneficiaireDiffPayload payload = new BeneficiaireDiffPayload();
                        payload.setIdBeneficiaire(selected.getIdBenef());
                        payload.setNinBeneficiaire(selected.getNinBeneficiaire());
                        payload.setNumeroPassport(selected.getNumeroPassport());
                        payload.setNom(selected.getNomBeneficiaire());
                        payload.setPrenom(selected.getPrenomBeneficiaire());
                        payload.setAgenceCode(selected.getAgence() != null ? selected.getAgence().getOriginCodeAgence() : null);
                        payload.setChanges(diffs); // JSON diff as-is
                        payload.setUpdateTime(LocalDateTime.now());
                        successfulDiffs.add(payload);
                        // 10) Generate per-benef diff PDF bytes using your existing helper (but DO NOT persist to destination yet)
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        try {
                            Map<String, Map<String, Object>> fullDiff = DeclarationUpdateHelper.generateFullDiffMapForPdf(oldCopy, selected);
                            DeclarationUpdateHelper.generateDiffPdfFromFullMap(fullDiff, baos, sessionMB.getImage_small(), upSaved, validationResult);
                         
                            perBenefPdfBytes.add(baos.toByteArray());
                            LOGGER.info("Generated per-benef PDF bytes for up id {}", upSaved.getId());
                        } catch (Exception ePdf) {
                            LOGGER.error("PDF generation error for up id {}", upSaved != null ? upSaved.getId() : "null", ePdf);
                            applyErrors.add("Erreur PDF pour NIN=" + match.getXmlBeneficiaire().getNinBeneficiaire() + " : " + ePdf.getMessage());
                        }

                        // 11) determine destination path once (first time)
                        if (destination == null) destination = pathAll;
                        if (path_in_dest != null) {
                            switch (path_in_dest) {
                                case "in":
                                    destination = pathAll + "IN/";
                                    break;
                                case "dest":
                                    destination = pathAll + fuzzyFileSelected.getIdDirection().getIddirection() + "/";
                                    break;
                                case "cat":
                                    destination = pathAll + fuzzyFileSelected.getNatureDocument().getAbreviation() + "/";
                                    break;
                                default:
                                    if (path_in_dest.contains(";")) {
                                        String[] destt = path_in_dest.split(";");
                                        if (destt.length == 2) {
                                            destination = pathAll + "IN/";
                                        }
                                        // optional secondary dest
                                    } else {
                                        destination = pathAll;
                                    }
                                    break;
                            }
                        }
                        if (fuzzyFileSelected.getPathEnvoi() != null) {
                            LOGGER.info("File Selected has Specific Path");
                            destination = fuzzyFileSelected.getPathEnvoi();
                        }
                    } // end if selected != null

                    // Handle cases where selection is required but missing
                    if (selected == null && match.isSelectionRequired()) {
                        FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN, "Aucune sélection", "Vous devez sélectionner un bénéficiaire correspondant.");
                        FacesContext.getCurrentInstance().addMessage("msgs", msg);
                        return; // abort whole process as original code did
                    }

                    if (selected == null && !match.isSelectionRequired()) {
                        match.setNewBeneficiaire(true);
                    }

                    if (selected == null) {
                        applyErrors.add("Aucun match sélectionné pour le bénéficiaire XML NIN=" + match.getXmlBeneficiaire().getNinBeneficiaire()
                                + " | Num Passeport= " + match.getXmlBeneficiaire().getNumeroPassport());
                        LOGGER.info("Aucun match sélectionné pour le bénéficiaire XML NIN={} | Num Passeport={}", match.getXmlBeneficiaire().getNinBeneficiaire(), match.getXmlBeneficiaire().getNumeroPassport());
                        continue;
                    }

                } catch (Exception perBenefEx) {
                    String nin = "unknown";
                    try { nin = match.getXmlBeneficiaire() != null ? match.getXmlBeneficiaire().getNinBeneficiaire() : "unknown"; } catch (Exception ignore) {}
                    applyErrors.add("Erreur lors du traitement du bénéficiaire NIN=" + nin + " : " + perBenefEx.getMessage());
                    LOGGER.error("Erreur pour benef {}", nin, perBenefEx);
                    String errorNotificationBody = "UPDATE Erreur lors du traitement du bénéficiaire NIN=" + nin + " : " + perBenefEx.getMessage();
                    String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString() + " --- Apply Selected ";
                    try {
                        mailService.sendEmailNotification(mail, email_address, email_address_to_1, fuzzyFileSelected, sessionMB, errorNotificationBody, emailSubject, "o", "uf");
                    } catch (Exception mailEx) {
                        LOGGER.error("Error sending per-benef error notification email", mailEx);
                    }
                }
            } // end for resultBenef
            
         // === 5️ After all matches processed ===
            LOGGER.info("Updated {} beneficiaries successfully, {} failed", successfulDiffs.size(), applyErrors.size());

            // Send only the successful ones
            if (!successfulDiffs.isEmpty()) {
                String sendAPICall= emailParameterCache.get("alc_update_api_call");
                if("o".equalsIgnoreCase(sendAPICall)) {
            	     alcCentralUpdateNotifier.notifyCentralSystem(successfulDiffs);
                }
            } else {
                LOGGER.info("No successful updates to send to central system.");
            }

            // After processing all beneficiaries:
            // Merge per-benef PDFs bytes (if any) into one PDF file and write to destination
            if (!perBenefPdfBytes.isEmpty()) {
                String mergedPdfFileName = newFileName.substring(0, newFileName.lastIndexOf(".")) + "_DECL_UP_" + (dUP != null ? dUP.getId() : "0") + "_ALL.pdf";
                Path mergedPdfPath = Paths.get(destination != null ? destination : pathAll, mergedPdfFileName);
                try {
                    mergePdfBytesWithItext(perBenefPdfBytes, mergedPdfPath);
                    LOGGER.info("Merged PDF saved to: {}", mergedPdfPath);

                    // Update all DeclarationUpdate rows saved earlier with the merged PDF filename and persist
                    for (DeclarationUpdate du : savedDeclarationUpdates) {
                        du.setPdfFileName(mergedPdfFileName);
                        aLCService.saveDeclarationUpdate(du); // save again (you used aLCService earlier)
                    }

                    // put idDecUP if you want (keep previous behaviour: store last one)
                    if (!savedDeclarationUpdates.isEmpty()) {
                        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("idDecUP", savedDeclarationUpdates.get(0).getId());
                    }
                } catch (Exception mergeEx) {
                    LOGGER.error("Error merging/writing merged PDF", mergeEx);
                    applyErrors.add("Erreur lors de la génération du PDF global : " + mergeEx.getMessage());
                }
            }

            // Final global feedback + single email for the whole process
            if (!applyErrors.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, "Certains bénéficiaires n’ont pas pu être mis à jour", String.join("\n", applyErrors)));
                LOGGER.error("Certains bénéficiaires n’ont pas pu être mis à jour: {}", String.join("\n", applyErrors));
                String uploadNotificationBody = "Certains bénéficiaires n’ont pas pu être mis à jour : " + String.join("\n", applyErrors);
                String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString() + " --- ";
                mailService.sendEmailNotification(mail, email_address, email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody, emailSubject, "n", "uf");
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "GOOD", "Correspondances appliquées avec succès."));
                String uploadNotificationBody = "Correspondances appliquées avec succès.";
                String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString() + " --- ";
                mailService.sendEmailNotification(mail, email_address, email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody, emailSubject, "n", "uf");
            }

        } catch (Exception e) {
            LOGGER.error("Apply exception", e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur", "Erreur interne durant l'application des correspondances."));
            String uploadNotificationBody = "Apply exception, Certains bénéficiaires n’ont pas pu être mis à jour : " + e;
            String emailSubject = "UPDATE --- " + sessionMB.getOrg_abreviation() + " --- " + LocalDate.now().toString() + " --- EXCEPTION ";
            try {
                mailService.sendEmailNotification(mail, email_address, email_address_to_1, fuzzyFileSelected, sessionMB, uploadNotificationBody, emailSubject, "o", "uf");
            } catch (Exception mailEx) {
                LOGGER.error("Error sending exception notification", mailEx);
            }
        } finally {
            MDC.remove("BankName");
            MDC.remove("UserName");
        }
    }

    /**
     * Merge several PDF byte arrays into a single PDF file using iText2 (PdfCopy).
     */
    private void mergePdfBytesWithItext(List<byte[]> pdfBytesList, Path outputPath) throws Exception {
        // Using iText (2.x or compatible). Imports:
        // com.itextpdf.text.Document
        // com.itextpdf.text.pdf.PdfReader
        // com.itextpdf.text.pdf.PdfCopy
        Document document = null;
        PdfCopy copy = null;
        try {
            document = new Document();
            Files.createDirectories(outputPath.getParent());
            OutputStream out = Files.newOutputStream(outputPath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            copy = new PdfCopy(document, out);
            document.open();
            for (byte[] bytes : pdfBytesList) {
                PdfReader reader = new PdfReader(bytes);
                int n = reader.getNumberOfPages();
                for (int page = 1; page <= n; page++) {
                    copy.addPage(copy.getImportedPage(reader, page));
                }
                copy.freeReader(reader);
                reader.close();
            }
        } finally {
            if (document != null && document.isOpen()) document.close();
            if (copy != null) copy.close();
        }
    }
}
