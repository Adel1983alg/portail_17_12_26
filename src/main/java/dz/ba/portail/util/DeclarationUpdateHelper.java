package dz.ba.portail.util;



import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfWriter;

import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.DeclarationUpdate;
import dz.ba.portail.model.Tuteur;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;

public class DeclarationUpdateHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeclarationUpdateHelper.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    // Liste des champs à ignorer globalement
    private static final Set<String> IGNORED_FIELDS = new HashSet<>(Arrays.asList(
            "id", "serialVersionUID"
    ));
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    
    private static final ModelMapper mapper = new ModelMapper();

    static {
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    }

    public static <T> T deepCopy(T source, Class<T> targetClass) {
        if (source == null) return null;
        return mapper.map(source, targetClass);
    }
    
    public static <T> T deepCopyJackson(Object source, Class<T> targetClass) {
        if (source == null) return null;
        try {
            byte[] json = OBJECT_MAPPER.writeValueAsBytes(source);
            return OBJECT_MAPPER.convertValue(source, targetClass);//OBJECT_MAPPER.readValue(json, targetClass);
        } catch (IOException e) {
            throw new RuntimeException("Deep copy failed", e);
        }
    }

    
    public static <T> T deepCopyJackson_old(T source, Class<T> targetClass) {
        if (source == null) return null;
        try {
            return OBJECT_MAPPER.readValue(OBJECT_MAPPER.writeValueAsBytes(source), targetClass);
        } catch (IOException e) {
            throw new RuntimeException("Deep copy failed", e);
        }
    }


    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void applyBeneficiaireUpdateToDeclaration(Declaration declaration, Beneficiaire oldBenef, Beneficiaire updatedBenef,String org_abreviation,String currentUser) {
       try { 
    	 MDC.put("BankName", org_abreviation);
         MDC.put("UserName", currentUser);
         
    	if (declaration == null || oldBenef == null || updatedBenef == null) {
            LOGGER.warn("Cannot update Declaration: missing values");
            return;
        }

        // 1. Update total contre valeur
        BigDecimal oldContreVal = defaultValue(oldBenef.getContreValeur());
        BigDecimal newContreVal = defaultValue(updatedBenef.getContreValeur());
        //System.err.println("old contre: "+oldContreVal); System.err.println("new contre: "+newContreVal);
LOGGER.info("Update contreValeur --> OldCopy contreValeur {}: ",oldContreVal);
LOGGER.info("Update contreValeur --> newContreVal contreValeur {}: ",newContreVal);
        if (oldContreVal.compareTo(newContreVal) != 0) {
            BigDecimal currentTotal = defaultValue(declaration.getTotalContreValeur());
            declaration.setTotalContreValeur(currentTotal.subtract(oldContreVal).add(newContreVal));
            LOGGER.info("Updated totalContreValeur: {} -> {}", currentTotal, declaration.getTotalContreValeur());
        }

        // 2. Update montant by monnaie
        updateMontantByMonnaie(declaration, oldBenef, updatedBenef);

        // 3. Update beneficiaires by agence
        updateBeneficiairesByAgence(declaration, oldBenef, updatedBenef);

        // 4. Status and version
        declaration.setVersion(declaration.getVersion() + 1);
        addStatusDec(declaration, "UP");
        declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "Updated via XML"));
        LOGGER.info("Declaration version incremented and marked as updated.");
        
       }catch (Exception e) {
		// TODO: handle exception
    	   System.err.println("exception");
    	   e.printStackTrace();
    	   throw new RuntimeException("Apply Beneficiaire Update To Declaration error");
    	   
	  }finally {
		MDC.clear();
	  }
    }

    private static void updateMontantByMonnaie(Declaration declaration, Beneficiaire oldBenef, Beneficiaire newBenef) {
        try {
            Map<String, BigDecimal> monnaieMap = new HashMap<>();
            String json = declaration.getMontantByMonnaie();
            if (json != null && !json.trim().isEmpty()) {
                monnaieMap = objectMapper.readValue(json, new TypeReference<Map<String, BigDecimal>>() {});
            }

            String oldMonnaie = oldBenef.getMonnaie();
            String newMonnaie = newBenef.getMonnaie();
            BigDecimal oldAmount = defaultValue(oldBenef.getMontant());
            BigDecimal newAmount = defaultValue(newBenef.getMontant());

            if (Objects.equals(oldMonnaie, newMonnaie)) {
                // Same monnaie code → adjust by the delta only if montant changed
                BigDecimal diff = newAmount.subtract(oldAmount);
                if (diff.compareTo(BigDecimal.ZERO) != 0) {
                    monnaieMap.put(newMonnaie, monnaieMap.getOrDefault(newMonnaie, BigDecimal.ZERO).add(diff));
                }
            } else {
                // Different monnaie code → adjust both old and new
                if (oldMonnaie != null) {
                    monnaieMap.put(oldMonnaie, monnaieMap.getOrDefault(oldMonnaie, BigDecimal.ZERO).subtract(oldAmount));
                }
                if (newMonnaie != null) {
                    monnaieMap.put(newMonnaie, monnaieMap.getOrDefault(newMonnaie, BigDecimal.ZERO).add(newAmount));
                }
            }

            // Remove any keys with zero
            monnaieMap.entrySet().removeIf(e -> e.getValue().compareTo(BigDecimal.ZERO) == 0);

            String updatedJson = objectMapper.writeValueAsString(monnaieMap);
            declaration.setMontantByMonnaie(updatedJson);
            LOGGER.info("Updated montantByMonnaie: {}", updatedJson);

        } catch (Exception e) {
            LOGGER.warn("Failed to update montantByMonnaie for declaration id={}", declaration.getId(), e);
        }
    }


    private static void updateBeneficiairesByAgence(Declaration declaration, Beneficiaire oldBenef, Beneficiaire newBenef) {
        try {
            Map<String, Integer> agenceMap = new HashMap<>();
            String json = declaration.getBeneficiairesByAgence();
            if (json != null && !json.trim().isEmpty()) {
                agenceMap = objectMapper.readValue(json, new TypeReference<Map<String, Integer>>() {});
            }

            String oldCode = oldBenef.getCode_agence_use()!=null ? oldBenef.getCode_agence_use():null;   // removed 3/7/25 oldBenef.getAgence() != null ? oldBenef.getAgence().getCodeAgence() : null;
            String newCode = newBenef.getCode_agence_use()!=null ? newBenef.getCode_agence_use():null;   // removed 3/7/25 newBenef.getAgence() != null ? newBenef.getAgence().getCodeAgence() : null;

            if (oldCode != null && !oldCode.equals(newCode)) {
                agenceMap.put(oldCode, agenceMap.getOrDefault(oldCode, 1) - 1);
                if (agenceMap.get(oldCode) <= 0) {
                    agenceMap.remove(oldCode);
                }
            }

            if (newCode != null && !newCode.equals(oldCode)) {
                agenceMap.put(newCode, agenceMap.getOrDefault(newCode, 0) + 1);
            }

            String updatedJson = objectMapper.writeValueAsString(agenceMap);
            int maxLength = 3500;
         // Store truncated version in VARCHAR2(2500)
            if (updatedJson.length() > maxLength) {
                declaration.setBeneficiairesByAgence(updatedJson.substring(0, maxLength));
            } else {
                declaration.setBeneficiairesByAgence(updatedJson);
            }
            //  removed 29/7/25 declaration.setBeneficiairesByAgence(updatedJson);
         // Store full version in new CLOB field
        // removed 30/7/25     declaration.setBeneficiairesByAgenceFull(updatedJson);
            LOGGER.info("Updated beneficiairesByAgence: {}", updatedJson);

        } catch (Exception e) {
            LOGGER.warn("Failed to update beneficiairesByAgence for declaration id={}", declaration.getId(), e);
        }
    }

    private static BigDecimal defaultValue(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }

    private static void addStatusDec(Declaration declaration, String newStatus) {
        if (declaration.getStatusDeclaration() == null || !declaration.getStatusDeclaration().contains(newStatus)) {
            declaration.setStatusDeclaration(
                (declaration.getStatusDeclaration() == null ? "" : declaration.getStatusDeclaration() + ", ") + newStatus
            );
        }
    }

    private static String appendToStatusDesc(String current, String add) {
        if (current == null || current.trim().isEmpty()) return add;
        if (current.contains(add)) return current;
        return current + " | " + add;
    }
    
    
    public static void generateBeneficiaireDiffPdf_1(Beneficiaire oldB, Beneficiaire newB, OutputStream output) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, output);
        document.open();

        Font green = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, new Color(0, 175, 0));
        Font red = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, new Color(255, 0, 0));

        addField(document, "NIN", oldB.getNinBeneficiaire(), newB.getNinBeneficiaire(), green, red);
        addField(document, "Nom", oldB.getNomBeneficiaire(), newB.getNomBeneficiaire(), green, red);
        // Repeat for each field you care about.

        document.close();
    }

    private static void addField(Document doc, String field, String oldVal, String newVal, Font green, Font red) throws DocumentException {
        boolean same = Objects.equals(oldVal, newVal);
        Font font = same ? green : red;
        doc.add(new Paragraph(field + ": old=" + oldVal + ", new=" + newVal, font));
    }
    
    /**
     * Generate JSON diff: changed fields with old/new.
     */
    public static String generateDiffJson_reflexion(Object oldObj, Object newObj) {
        Map<String, Object> diff = new LinkedHashMap<>();
        try {
            for (Field field : oldObj.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object oldVal = field.get(oldObj);
                Object newVal = field.get(newObj);
                if (!Objects.equals(oldVal, newVal)) {
                    Map<String, Object> pair = new HashMap<>();
                    pair.put("old", oldVal);
                    pair.put("new", newVal);
                    diff.put(field.getName(), pair);
                }
            }
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(diff);
        } catch (Exception e) {
            throw new RuntimeException("Diff generation failed", e);
        }
    }

    public static <T> boolean updateIfChanged(Consumer<T> setter, T oldValue, T newValue) {
        if (!Objects.equals(oldValue, newValue)) {
            setter.accept(newValue);
            return true;
        }
        return false;
    }
    
    /**
     * Apply update logic for all fields.
     * Example for Beneficiaire.
     */
    public static boolean applyBeneficiaireUpdates(Beneficiaire target, Beneficiaire sourceXml) {
        boolean changed = false;

        changed |= updateIfChanged(target::setNinBeneficiaire, target.getNinBeneficiaire(), sourceXml.getNinBeneficiaire());
        changed |= updateIfChanged(target::setDateOctroiChange, target.getDateOctroiChange(), sourceXml.getDateOctroiChange());
        changed |= updateIfChanged(target::setNumeroPassport, target.getNumeroPassport(), sourceXml.getNumeroPassport());
        changed |= updateIfChanged(target::setNomBeneficiaire, target.getNomBeneficiaire(), sourceXml.getNomBeneficiaire());
        changed |= updateIfChanged(target::setPrenomBeneficiaire, target.getPrenomBeneficiaire(), sourceXml.getPrenomBeneficiaire());
        changed |= updateIfChanged(target::setDateNaissanceBeneficiaire, target.getDateNaissanceBeneficiaire(), sourceXml.getDateNaissanceBeneficiaire());
        changed |= updateIfChanged(target::setCodeMoyenTransport, target.getCodeMoyenTransport(), sourceXml.getCodeMoyenTransport());
        changed |= updateIfChanged(target::setMoyenTransport, target.getMoyenTransport(), sourceXml.getMoyenTransport());
        changed |= updateIfChanged(target::setCodePostFrontalier, target.getCodePostFrontalier(), sourceXml.getCodePostFrontalier());
        changed |= updateIfChanged(target::setDesignationPosteFrontalier, target.getDesignationPosteFrontalier(), sourceXml.getDesignationPosteFrontalier());
        changed |= updateIfChanged(target::setDateAllez, target.getDateAllez(), sourceXml.getDateAllez());
        changed |= updateIfChanged(target::setDateRetour, target.getDateRetour(), sourceXml.getDateRetour());
        changed |= updateIfChanged(target::setCodePaysVisiter, target.getCodePaysVisiter(), sourceXml.getCodePaysVisiter());
        changed |= updateIfChanged(target::setDesignationPays, target.getDesignationPays(), sourceXml.getDesignationPays());
        changed |= updateIfChanged(target::setMonnaie, target.getMonnaie(), sourceXml.getMonnaie());
        changed |= updateIfChanged(target::setMontant, target.getMontant(), sourceXml.getMontant());
        changed |= updateIfChanged(target::setContreValeur, target.getContreValeur(), sourceXml.getContreValeur());
        changed |= updateIfChanged(target::setCode_agence_use, target.getCode_agence_use(), sourceXml.getCode_agence_use());
        if(sourceXml.getAgence()!=null) {
        	//String codeAgence=
        	changed |= updateIfChanged(target::setCode_agence_use, target.getCode_agence_use(), sourceXml.getAgence().getCodeAgence());
        }
        

		/*
		 * // Tuteur special if (sourceXml.getTuteur() != null) { if
		 * (!Objects.equals(target.getTuteur(), sourceXml.getTuteur())) {
		 * target.setTuteur(sourceXml.getTuteur()); changed = true; } } else { if
		 * (target.getTuteur() != null) { target.setTuteur(null); changed = true; } }
		 */

        return changed;
    }
    
    public static Map<String, Object> generateBeneficiaireDiffJson(Beneficiaire oldB, Beneficiaire newB) {
        Map<String, Object> diff = new LinkedHashMap<>();

        putIfChanged(diff, "ninBeneficiaire", oldB.getNinBeneficiaire(), newB.getNinBeneficiaire());
        putIfChanged(diff, "dateOctroiChange", oldB.getDateOctroiChange(), newB.getDateOctroiChange());
        putIfChanged(diff, "numeroPassport", oldB.getNumeroPassport(), newB.getNumeroPassport());
        putIfChanged(diff, "nomBeneficiaire", oldB.getNomBeneficiaire(), newB.getNomBeneficiaire());
        putIfChanged(diff, "prenomBeneficiaire", oldB.getPrenomBeneficiaire(), newB.getPrenomBeneficiaire());
        putIfChanged(diff, "dateNaissanceBeneficiaire", oldB.getDateNaissanceBeneficiaire(), newB.getDateNaissanceBeneficiaire());
        putIfChanged(diff, "codeMoyenTransport", oldB.getCodeMoyenTransport(), newB.getCodeMoyenTransport());
        putIfChanged(diff, "moyenTransport", oldB.getMoyenTransport(), newB.getMoyenTransport());
        putIfChanged(diff, "codePostFrontalier", oldB.getCodePostFrontalier(), newB.getCodePostFrontalier());
        putIfChanged(diff, "designationPosteFrontalier", oldB.getDesignationPosteFrontalier(), newB.getDesignationPosteFrontalier());
        putIfChanged(diff, "dateAllez", oldB.getDateAllez(), newB.getDateAllez());
        putIfChanged(diff, "dateRetour", oldB.getDateRetour(), newB.getDateRetour());
        putIfChanged(diff, "codePaysVisiter", oldB.getCodePaysVisiter(), newB.getCodePaysVisiter());
        putIfChanged(diff, "designationPays", oldB.getDesignationPays(), newB.getDesignationPays());
        putIfChanged(diff, "monnaie", oldB.getMonnaie(), newB.getMonnaie());
        putIfChanged(diff, "montant", oldB.getMontant(), newB.getMontant());
        putIfChanged(diff, "contreValeur", oldB.getContreValeur(), newB.getContreValeur());
        putIfChanged(diff, "codeAgenceUse", oldB.getCode_agence_use(), newB.getCode_agence_use());
        putIfChanged(diff, "cours", oldB.getCours(), newB.getCours());

        try {
           // removed 28/09/25  return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(diff);
        	return diff;
        } catch (Exception e) {
            throw new RuntimeException("Diff generation failed", e);
        }
    }

    private static void putIfChanged(Map<String, Object> diff, String field, Object oldVal, Object newVal) {
    	Object oldProcessed = processDateIfNeeded(oldVal);
        Object newProcessed = processDateIfNeeded(newVal);
    	
    	if (!Objects.equals(oldProcessed, newProcessed)) {  // removed 7/6/25 (oldVal, newVal)) {
            Map<String, Object> pair = new HashMap<>();
            pair.put("old", oldProcessed);//oldVal);
            pair.put("new", newProcessed);//newVal);
            diff.put(field, pair);
        }
    }
    
    private static Object processDateIfNeeded(Object val) {
        if (val instanceof LocalDate) {
        	DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return fmt.format((LocalDate) val);//return val.toString(); // yyyy-MM-dd
        }
        if (val instanceof BigDecimal) {   // added  22/8/25
            return ((BigDecimal) val).stripTrailingZeros().toPlainString();
        }
        return val;
    }

    
    public static Map<String, Map<String, Object>> generateFullDiffMapForPdf(Beneficiaire oldB, Beneficiaire newB) {
        Map<String, Map<String, Object>> fullDiff = new LinkedHashMap<>();

        addField(fullDiff, "CodeAgence", oldB.getCode_agence_use(), newB.getCode_agence_use());
        
        addField(fullDiff, "NINBeneficiaire", oldB.getNinBeneficiaire(), newB.getNinBeneficiaire());
        addField(fullDiff, "DateOctroiChange", oldB.getDateOctroiChange(), newB.getDateOctroiChange());
        
        addField(fullDiff, "NomBeneficiaire", oldB.getNomBeneficiaire(), newB.getNomBeneficiaire());
        addField(fullDiff, "PrenomBeneficiaire", oldB.getPrenomBeneficiaire(), newB.getPrenomBeneficiaire());
        addField(fullDiff, "NumeroPassport", oldB.getNumeroPassport(), newB.getNumeroPassport());
        addField(fullDiff, "DateNaissanceBeneficiaire", oldB.getDateNaissanceBeneficiaire(), newB.getDateNaissanceBeneficiaire());
        
        addField(fullDiff, "CodeMoyenTransport", oldB.getCodeMoyenTransport(), newB.getCodeMoyenTransport());
        addField(fullDiff, "MoyenTransport", oldB.getMoyenTransport(), newB.getMoyenTransport());
        addField(fullDiff, "CodePostFrontalier", oldB.getCodePostFrontalier(), newB.getCodePostFrontalier());
        addField(fullDiff, "DesignationPosteFrontalier", oldB.getDesignationPosteFrontalier(), newB.getDesignationPosteFrontalier());
        addField(fullDiff, "DateAllez", oldB.getDateAllez(), newB.getDateAllez());
        addField(fullDiff, "DateRetour", oldB.getDateRetour(), newB.getDateRetour());
        addField(fullDiff, "CodePaysVisiter", oldB.getCodePaysVisiter(), newB.getCodePaysVisiter());
        addField(fullDiff, "PaysVisiter", oldB.getDesignationPays(), newB.getDesignationPays());
        
        addField(fullDiff, "Monnaie", oldB.getMonnaie(), newB.getMonnaie());
        addField(fullDiff, "Montant", oldB.getMontant(), newB.getMontant());
        addField(fullDiff, "ContreValeur", oldB.getContreValeur(), newB.getContreValeur());
        addField(fullDiff, "Cours", oldB.getCours(), newB.getCours());
        // ➜ Ajoute les autres champs...
     // ➜ Traitement Tuteur
        if (oldB.getTuteur() != null || newB.getTuteur() != null) {
            String oldNin = oldB.getTuteur() != null ? oldB.getTuteur().getNinTuteur() : null;
            String newNin = newB.getTuteur() != null ? newB.getTuteur().getNinTuteur() : null;
            addField(fullDiff, "NinTuteur", oldNin, newNin);

            String oldNom = oldB.getTuteur() != null ? oldB.getTuteur().getNomTuteur() : null;
            String newNom = newB.getTuteur() != null ? newB.getTuteur().getNomTuteur() : null;
            addField(fullDiff, "NomTuteur", oldNom, newNom);

            String oldPrenom = oldB.getTuteur() != null ? oldB.getTuteur().getPrenomTuteur() : null;
            String newPrenom = newB.getTuteur() != null ? newB.getTuteur().getPrenomTuteur() : null;
            addField(fullDiff, "PrenomTuteur", oldPrenom, newPrenom);
        }


        return fullDiff;
    }

    private static void addField(Map<String, Map<String, Object>> map, String field, Object oldVal, Object newVal) {
        Object oldProcessed = processDateIfNeeded(oldVal);
        Object newProcessed = processDateIfNeeded(newVal);
        
        String oldStr = oldProcessed != null && !"null".equals(String.valueOf(oldProcessed))
                ? String.valueOf(oldProcessed)
                : "Manquante";

        String newStr = newProcessed != null && !"null".equals(String.valueOf(newProcessed))
                ? String.valueOf(newProcessed)
                : "Manquante";

		boolean same = Objects.equals(oldStr, newStr);
		
		Map<String, Object> data = new LinkedHashMap<>();
		data.put("old", oldStr);
		data.put("new", newStr);
		data.put("same", same);
		
		map.put(field, data);

		/*  removed 9/7/25
		 * boolean same = Objects.equals(oldProcessed, newProcessed);
		 * 
		 * Map<String, Object> data = new LinkedHashMap<>(); data.put("old",
		 * String.valueOf(oldProcessed)); data.put("new", String.valueOf(newProcessed));
		 * data.put("same", same);
		 * 
		 * map.put(field, data);
		 */
    }

  

    public static void generateDiffPdfFromFullMap(Map<String, Map<String, Object>> fullDiff, OutputStream out,String image_small, DeclarationUpdate update, UpdateValidationResult validationResult) throws Exception {
       
    	FacesContext context = FacesContext.getCurrentInstance();
        ExternalContext externalContext = context.getExternalContext();
        ServletContext servletContext = (ServletContext) externalContext.getContext();
        
    	Document document = new Document();
        //PdfWriter.getInstance(document, out);
        PdfWriter writer = PdfWriter.getInstance(document, out);
    	URL im = servletContext.getResource("/resources/images/banq/" + image_small + ".png"); // removed 7/6/25 sessionMB.getImage_small() + ".png");
        writer.setPageEvent(new PdfEventHandler(servletContext, im));
        document.open();

        Font blackFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, new Color(0, 0, 0));
        Font blackFontBold = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.BOLD, new Color(0, 0, 0));
        Font greenFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, new Color(0, 175, 0));
        Font redFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, new Color(255, 0, 0));
        document.add(new Paragraph(" "));
        //document.add(new Paragraph(" "));
        document.add(new Paragraph("ID: " + update.getId(), blackFont));
        document.add(new Paragraph("Déclaration ID: " + update.getDeclarationId(), blackFont));
        document.add(new Paragraph("Utilisateur: " + update.getUsername(), blackFont));
        document.add(new Paragraph("Fichier PDF: " + update.getPdfFileName(), blackFont));
        document.add(new Paragraph("Declaration XML MAJ: " + update.getFileName(), blackFont));
        //document.add(new Paragraph("Date Heure MAJ: " + update.getDateUpdate(), blackFont));
        document.add(new Paragraph("Date et Heure MAJ: " + update.getDateTimeUpdate(), blackFont));
      //  document.add(new Paragraph("Code Banque: " + update.getCodeBank(), blackFont));
        
        document.add(new Paragraph(" "));  
        document.add(new Paragraph(" "));

int x=1;
        for (Map.Entry<String, Map<String, Object>> e : fullDiff.entrySet()) {
            String name = e.getKey();
            Map<String, Object> data = e.getValue();

            String oldValue = String.valueOf(data.get("old"));
            String newValue = String.valueOf(data.get("new"));
            boolean same = Boolean.TRUE.equals(data.get("same"));

            document.add(new Paragraph(x+" - "+name + " :", blackFontBold));
            document.add(new Paragraph("Ancienne valeur : " + oldValue, blackFont));

            Font newFont = same ? greenFont : redFont;
            document.add(new Paragraph("Nouvelle valeur : " + newValue, newFont));
            x++;
        }
        
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Résumé des bénéficiaires bloqués :", blackFontBold));

        for (Map.Entry<BeneficiaireMatchResult, BeneficiaryValidationResult> entry :
                validationResult.getResultsByBenef().entrySet()) {

            BeneficiaireMatchResult match = entry.getKey();
            BeneficiaryValidationResult vr = entry.getValue();

            if (vr.isBlockUpdate()) {
                String nin = (match.getXmlBeneficiaire() != null)
                                ? match.getXmlBeneficiaire().getNinBeneficiaire()
                                : "??";
                document.add(new Paragraph(
                    "- Bénéficiaire " + nin + " bloqué → "
                    + String.join(", ", vr.getViolationMessages()),
                    redFont
                ));
            }
        }


        document.close();
    }

    public static void generateDiffPdfFromDiffMap(String diffJson, OutputStream out,String image_small) throws Exception {
        
    	FacesContext context = FacesContext.getCurrentInstance();
        ExternalContext externalContext = context.getExternalContext();
        ServletContext servletContext = (ServletContext) externalContext.getContext();
        
    	Document document = new Document();
        //PdfWriter.getInstance(document, out);
    	PdfWriter writer = PdfWriter.getInstance(document, out);
    	URL im = servletContext.getResource("/resources/images/banq/" + image_small + ".png"); // removed 7/6/25 sessionMB.getImage_small() + ".png");
        writer.setPageEvent(new PdfEventHandler(servletContext, im));
        document.open();

        Font fieldFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.BLACK);
        Font oldFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.BLACK);
        Font newFontSame = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, new Color(0, 175, 0));
        Font newFontDiff = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.RED);

        document.add(new Paragraph(" "));
        document.add(new Paragraph("=== DIFF Beneficiaire ===", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Map<String, Object>> diffMap = mapper.readValue(diffJson, new TypeReference<Map<String, Map<String, Object>>>() {});
int x=1;
        for (Map.Entry<String, Map<String, Object>> entry : diffMap.entrySet()) {
            String fieldName = entry.getKey();
            Object oldVal = entry.getValue().get("old");
            Object newVal = entry.getValue().get("new");

            boolean isSame = Objects.equals(oldVal, newVal);

            Phrase phrase = new Phrase();

            phrase.add(new Chunk(x+ "- "+fieldName + " : Ancienne valeur = [", fieldFont));
            phrase.add(new Chunk(String.valueOf(oldVal), oldFont));
            phrase.add(new Chunk("] | Nouvelle valeur = [", fieldFont));

            if (isSame) {
                phrase.add(new Chunk(String.valueOf(newVal), newFontSame));
            } else {
                phrase.add(new Chunk(String.valueOf(newVal), newFontDiff));
            }

            phrase.add(new Chunk("]", fieldFont));

            document.add(new Paragraph(phrase));
            x++;
        }

        document.close();
    }

    
    
    public static void generateDiffPdfFromDiffMap_OK_OLD(String diffJson, OutputStream out) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        Font changedFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, new Color(255, 0, 0)); // Rouge
        Font unchangedFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, new Color(0, 175, 0)); // Vert

        document.add(new Paragraph("=== DIFF Beneficiaire ===", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Map<String, Object>> diffMap = mapper.readValue(diffJson, new TypeReference<Map<String, Map<String, Object>>>() {});
        System.err.println("diffMap size: " + diffMap.size());

        for (Map.Entry<String, Map<String, Object>> entry : diffMap.entrySet()) {
            String fieldName = entry.getKey();
            Object oldVal = entry.getValue().get("old");
            Object newVal = entry.getValue().get("new");

            String line = String.format("%s : old = [%s] | new = [%s]", fieldName, oldVal, newVal);
            document.add(new Paragraph(line, changedFont));
        }

        document.close();
    }

    
    
    public static void generateDiffPdf(Object oldObj, Object newObj, OutputStream out) throws Exception {
        try {
		    	
        	System.err.println("inside generate diff pdf ");
        	Document document = new Document();
		        PdfWriter.getInstance(document, out);
		        document.open();
		
		        Font unchangedFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, new Color(0, 175, 0));
		        Font changedFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, new Color(255, 0, 0));
		System.err.println("old getclass getsimple name: "+oldObj.getClass().getSimpleName());
		        generateDiffSection(document, oldObj, newObj, unchangedFont, changedFont, oldObj.getClass().getSimpleName());
		
		        document.close();
        }catch (Exception e) {
			// TODO: handle exception
        	System.err.println("exception generateDiffPdf");
        	e.printStackTrace();
		}
        }

    private static void generateDiffSection(Document doc, Object oldObj, Object newObj,
                                            Font unchangedFont, Font changedFont, String sectionName) throws Exception {
        
    	System.err.println("inside generateDiffSection");
    	if (oldObj == null && newObj == null) {
    		System.err.println("old and new null");
    		return;
    	}
System.err.println("section name: "+sectionName);
        doc.add(new Paragraph("=== " + sectionName + " ===", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));

        for (Field field : oldObj.getClass().getDeclaredFields()) {
            field.setAccessible(true);

            if (IGNORED_FIELDS.contains(field.getName())) continue;

            Object oldVal = field.get(oldObj);
            Object newVal = field.get(newObj);

            if (isComplexObject(field.getType())) {
                if (oldVal != null || newVal != null) {
                    generateDiffSection(doc,
                            oldVal != null ? oldVal : newVal,
                            newVal != null ? newVal : oldVal,
                            unchangedFont, changedFont, field.getName());
                }
            } else {
                String formattedOld = formatValue(oldVal);
                String formattedNew = formatValue(newVal);
                boolean same = Objects.equals(formattedOld, formattedNew);

                Font font = same ? unchangedFont : changedFont;
                String line = String.format("%s : old = [%s] | new = [%s]", field.getName(), formattedOld, formattedNew);
                doc.add(new Paragraph(line, font));
            }
        }
    }

    private static boolean isComplexObject(Class<?> type) {
        return !(type.isPrimitive()
                || type.equals(String.class)
                || Number.class.isAssignableFrom(type)
                || type.equals(Boolean.class)
                || type.equals(Character.class)
                || BigDecimal.class.isAssignableFrom(type)
                || LocalDate.class.isAssignableFrom(type));
    }

    private static String formatValue(Object val) {
        if (val == null) return "null";
        if (val instanceof LocalDate) {
            return ((LocalDate) val).format(DATE_FORMAT);
        }
        if (val instanceof BigDecimal) {
            return ((BigDecimal) val).setScale(2, RoundingMode.HALF_UP).toPlainString();
        }
        return val.toString();
    }
    
    public static Beneficiaire shallowCopyBeneficiaire(Beneficiaire source) {
        if (source == null) return null;

        Beneficiaire copy = new Beneficiaire();
        copy.setIdBenef(source.getIdBenef());
        copy.setNinBeneficiaire(source.getNinBeneficiaire());
        copy.setDateOctroiChange(source.getDateOctroiChange());
        copy.setNumeroPassport(source.getNumeroPassport());
        copy.setNomBeneficiaire(source.getNomBeneficiaire());
        copy.setPrenomBeneficiaire(source.getPrenomBeneficiaire());
        copy.setDateNaissanceBeneficiaire(source.getDateNaissanceBeneficiaire());
        copy.setCodeMoyenTransport(source.getCodeMoyenTransport());
        copy.setMoyenTransport(source.getMoyenTransport());
        copy.setCodePostFrontalier(source.getCodePostFrontalier());
        copy.setDesignationPosteFrontalier(source.getDesignationPosteFrontalier());
        copy.setDateAllez(source.getDateAllez());
        copy.setDateRetour(source.getDateRetour());
        copy.setCodePaysVisiter(source.getCodePaysVisiter());
        copy.setDesignationPays(source.getDesignationPays());
        copy.setMonnaie(source.getMonnaie());
        copy.setMontant(source.getMontant());
        copy.setContreValeur(source.getContreValeur());
        copy.setCode_agence_use(source.getCode_agence_use());
        copy.setCours(source.getCours());
     //  Copie à plat du Tuteur (si présent)
        if (source.getTuteur() != null) {
            Tuteur tuteurCopy = new Tuteur();
            tuteurCopy.setNinTuteur(source.getTuteur().getNinTuteur());
            tuteurCopy.setNomTuteur(source.getTuteur().getNomTuteur());
            tuteurCopy.setPrenomTuteur(source.getTuteur().getPrenomTuteur());
            copy.setTuteur(tuteurCopy);
        }


        // ⚠️ Tu ne copies PAS les relations (Agence, Declaration, etc.)
        return copy;
    }

    
    /**
     * Optional: PDF diff for archiving
     */
    public static void generateDiffPdf_1(Object oldObj, Object newObj, OutputStream out) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();
        for (Field field : oldObj.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object oldVal = field.get(oldObj);
            Object newVal = field.get(newObj);
            if (!Objects.equals(oldVal, newVal)) {
                document.add(new Paragraph(field.getName() + " changed from [" + oldVal + "] to [" + newVal + "]"));
            }
        }
        document.close();
    }

}

