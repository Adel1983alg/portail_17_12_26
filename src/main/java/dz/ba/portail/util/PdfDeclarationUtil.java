package dz.ba.portail.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import dz.ba.portail.model.ALC_XSD_Errors;
import dz.ba.portail.model.Agence;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.Detail;
import dz.ba.portail.model.Tuteur;
import dz.ba.portail.bean.SessionMB;
import dz.ba.portail.dto.ErrorsSnapshot;

import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;

import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
//import java.util.Locale;

public class PdfDeclarationUtil {
	private static final Logger LOGGER = LoggerFactory.getLogger(PdfDeclarationUtil.class);

    public static void generateDeclarationPdf(
            Declaration declaration,
            // removed 7/6/25 SessionMB sessionMB,
            DecimalFormatSymbols symbols,
            char decimalSeparator,
           String filename,
           String org_abreviation,
           String currentUser,
           String image_small,String destination,String alc_dec_copy
           /* ServletContext servletContext,
            ExternalContext externalContext,
            FacesContext context*/
    ) throws Exception {

    	// removed 04/06/26   MDC.put("BankName", org_abreviation); //  removed 7/6/25 sessionMB.getOrg_abreviation());
    	// removed 04/06/26   MDC.put("UserName", currentUser);  //  removed 7/6/25 sessionMB.getCurrentUser());

        LOGGER.info("Starting PDF generation for declaration.");
        
        FacesContext context = FacesContext.getCurrentInstance();
        ExternalContext externalContext = context.getExternalContext();
        ServletContext servletContext = (ServletContext) externalContext.getContext();

        Document document = new Document(PageSize.A4.rotate());
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", symbols);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PdfWriter writer = PdfWriter.getInstance(document, baos);
     // Dans votre backend Spring Boot
     // Activez la compression PDF si vous utilisez iText
     //PdfWriter writer = new PdfWriter(baos, new WriterProperties().setCompressionLevel(CompressionConstants.BEST_COMPRESSION));

        URL im = servletContext.getResource("/resources/images/banq/" + image_small + ".png"); // removed 7/6/25 sessionMB.getImage_small() + ".png");
        writer.setPageEvent(new PdfEventHandler(servletContext, im));

        document.open();
        LOGGER.info("Document opened successfully.");

        Font cellBenef = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font cellTuteur = new Font(Font.HELVETICA, 12);
        Font cellFont = new Font(Font.HELVETICA, 10);


    	LOGGER.info("Declaration found: ID {}", declaration.getId());		    	
	document.add(new Paragraph(" "));   document.add(new Paragraph(" "));

	// Add title
    Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
    //Font cellFont = new Font(Font.HELVETICA, 10);       Font cellTuteur=new Font(Font.HELVETICA,12);  Font cellBenef=new Font(Font.HELVETICA,12,Font.BOLD);  
    Font agenceFont = new Font(Font.HELVETICA, 14, Font.BOLD);
    LocalDate dateArrete = declaration.getEntete() != null ? declaration.getEntete().getDateArrete() : null;
    String dateArreteStr = dateArrete != null ? dateArrete.format(formatter) : "Non renseignée";
    // removed 26/6/25 Font colorFont = getColorFont(declaration.getFieldColor("DateArrete"), cellBenef);
    
    //System.err.println("declaration color: "+declaration.getColor()); System.err.println("declara stat: "+declaration.getStatusDeclaration()); System.err.println("declaration stat desc: "+declaration.getStatusDecDescription());
    //System.err.println("pdf declaration date arreter color: "+declaration.getFieldColor("DateArrete"));
    document.add(createParagraph("Date Arrêté: ", dateArreteStr, cellBenef, cellTuteur, declaration, "DateArrete"));
    // removed 26/6/25 document.add(new Paragraph("Date Arrete: " + dateArreteStr, colorFont));	        
    String idStr = declaration.getId() != null ? declaration.getId().toString() : "N/A";
    Font idFont = getColorFont(declaration.getColor(), cellBenef);
    document.add(createParagraph("Declaration ID: ", idStr, cellBenef, idFont));
    // removed 26/6/25 document.add(new Paragraph("Declaration ID: " + declaration.getId(),colorDec));        
    
    //Font arial12 = FontUtil.getSafeFont(servletContext, 12, Font.NORMAL);
    //Font arial12Bold = FontUtil.getSafeFont(servletContext, 12, Font.BOLD);
    boolean isFirstAgency = true;    
    for (Detail detail : declaration.getDetail()) {
        // Add CodeAgence as header

        for (Agence agence : detail.getAgences()) {
        	//  removed 25/01/25  à 12:25 document.add(new Paragraph("Code Agence: " + agence.getCodeAgence(), titleFont));
        	// removed 7/9/25 LOGGER.info("Processing agency: {}", agence.getCodeAgence());
        	if (!isFirstAgency) {
        		// removed 9/9/25 LOGGER.info("New page added for agency: {}", agence.getCodeAgence());   //System.err.println("inside isFirst: "+isFirstAgency);
        		document.newPage();
            }
            isFirstAgency = false; // Mark that the first agency has been processed
			/*
			 * if (document.getPageNumber() != 0) {
			 * System.err.println("document get page number !=1"); document.newPage(); }
			 */
        	PdfPTable tableAgence = new PdfPTable(1);
        	tableAgence.setWidthPercentage(40);  // removed 26/6/25 (100); // Set table width to 100% of the page
        	//        	tableAgence.setLockedWidth(true);
        	tableAgence.setSpacingBefore(10f);
        	tableAgence.setSpacingAfter(10f);
        	//Font fontAgence= getColorFont(declaration.getFieldColor("agence"), cellBenef);  
        	
        	//  removed 29/6/25 Color colorAgence = mapColor(declaration.getFieldColor("Agence"));
        	Color colorAgence = mapColor(agence.getColorAgence());
        	String codeAgenceUse = null;

        	for (Beneficiaire b : agence.getBeneficiaires()) {
        	    // Stop immediately when you find the first non-null code
        	    if (b.getCode_agence_use() != null) {
        	        codeAgenceUse = b.getCode_agence_use();
        	        break;
        	    }
        	}

        	if (codeAgenceUse == null) {
        	    codeAgenceUse = agence.getOriginCodeAgence(); // fallback
        	}
        	
        	tableAgence.addCell(getHeaderCell("Code Agence: "+codeAgenceUse, cellBenef, 1,colorAgence)); // removed 25/6/25 colorAgence ete null	            	
        	//document.add(Chunk.NEWLINE);   //  removed 16/02/25  added 09/02/25
        	document.add(new Paragraph(" "));  // added 16/02/25 
	            document.add(tableAgence);
            //document.add(Chunk.NEWLINE);
	            
	        // Get the total number of Beneficiaires
	           int totalBeneficiaires = agence.getBeneficiaires().size();
	           int currentIndex = 0;
        	for (Beneficiaire beneficiaire : agence.getBeneficiaires()) {
        		// removed 7/9/25 LOGGER.info("Processing beneficiaire: {}", beneficiaire.getNinBeneficiaire());   	//System.err.println("after for bene: "+currentIndex);
        		if (currentIndex > 0) {
                    document.newPage();   
                    // removed 7/9/25 LOGGER.info("New page added for next beneficiaire.");
                }
        		PdfPTable table = new PdfPTable(1); // Columns for Beneficiaire details
 	            //table.setWidthPercentage(100);
        		table.setTotalWidth(250f);
            	table.setLockedWidth(true);          // added 26/6/25  Let it auto-size based on content
 	            table.setSpacingBefore(10f);
 	            table.setSpacingAfter(10f);

 	            // Add table headers
 	            //table.addCell("NIN Beneficiaire: "+beneficiaire.getNinBeneficiaire());
 	            //System.err.println("color ben:"+beneficiaire.getColorBenef());
 	          // removed 22/6/25  Color color = mapColor(beneficiaire.getColorBenef());
 	            /* added 22/6/25 */
 	           String originalColorName = beneficiaire.getColorBenef();
 	          Color color = mapColor(originalColorName);

 	          // Only override green, null, or gray values
 	          if (isGreenOrGray(originalColorName)) {
 	        	 String overrideColorName = beneficiaire.resolveFieldLevelColorOverride();
 	              if (overrideColorName != null) {
 	                  color = mapColor(overrideColorName);
 	              }
 	          }
 	         
 	         /* added 22/6/25 */
 	          // System.err.println("COLOR: "+color.getRGB());
 	           table.addCell(getHeaderCell("NIN beneficiaire: "+beneficiaire.getNinBeneficiaire(), cellBenef, 1,color));
            	//table.addCell(beneficiaire.getNinBeneficiaire());
 	         
 	        //  document.add(Chunk.NEWLINE);   // added 10/02/25  removed 13/02/25
 	          document.add(new Paragraph(" ")); // added 13/02/25     	          
 	          
                document.add(table);
                // removed  26/6/25  addLegendSection(document);
                //document.add(new Paragraph("NIN Bénéficiaire: "+beneficiaire.getNinBeneficiaire()));  removed  16/02/25 
                // removed 7/4/25  document.add(createParagraph("Date d’Octroi: ", beneficiaire.getDateOctroiChange().format(formatter), cellBenef, cellTuteur));
                document.add(createParagraph("Date d’Octroi: ",  	    formatDate(beneficiaire.getDateOctroiChange(), formatter),       	    cellBenef, cellTuteur, beneficiaire, "DateOctroiChange"));
                	String nom = beneficiaire.getNomBeneficiaire() != null ? beneficiaire.getNomBeneficiaire() : "N/A";
                	String prenom = beneficiaire.getPrenomBeneficiaire() != null ? beneficiaire.getPrenomBeneficiaire() : "N/A";
                	String mergedColorNomPrenom = resolveColorMerge(     	    beneficiaire.getFieldColor("NomBeneficiaire"), 	    beneficiaire.getFieldColor("PrenomBeneficiaire")            	);
                	document.add(createParagraph("Nom et Prénom: ", nom + " " + prenom,   	    cellBenef, getColorFont(mergedColorNomPrenom, cellTuteur)));

                	document.add(createParagraph("Numéro de Passeport: ",            	    beneficiaire.getNumeroPassport(),         	    cellBenef, cellTuteur, beneficiaire, "NumeroPassport"));

                	document.add(createParagraph("Date de Naissance: ",    formatDate(beneficiaire.getDateNaissanceBeneficiaire(), formatter),    cellBenef, cellTuteur, beneficiaire, "DateNaissanceBeneficiaire"));

                	// removed  25/6/25 document.add(createParagraph("Moyen de Transport (Code Moyen): ", beneficiaire.getMoyenTransport() + " (" + beneficiaire.getOrigin_codeMoyenTransport() + ")",    cellBenef, getColorFont(beneficiaire.getFieldColor("CodeMoyenTransport"), cellTuteur)));
  // removed 12/10/25 List<String> moyenParts = Arrays.asList(beneficiaire.getMoyenTransport() != null ? beneficiaire.getMoyenTransport() : "N/A", " (",beneficiaire.getOrigin_codeMoyenTransport() != null ? beneficiaire.getOrigin_codeMoyenTransport() : "N/A",")");
  String displayCodeMoyen = getDisplayValue(beneficiaire.getOrigin_codeMoyenTransport(), beneficiaire.getCodeMoyenTransport());   // added 12/10/25
  List<String> moyenParts = Arrays.asList(
		    beneficiaire.getMoyenTransport() != null ? beneficiaire.getMoyenTransport() : "N/A",
		    " (",
		    displayCodeMoyen,
		    ")"
		);
              		
  List<String> moyenFields = Arrays.asList(
                		    "MoyenTransport", // or use the actual field name
                		    "",               // static "(" — no color field
                		    "CodeMoyenTransport",
                		    ""                // static ")"
                		);
                		document.add(createParagraphWithColoredParts("Moyen de Transport (Code moyen): ", cellBenef, cellTuteur, moyenParts, moyenFields, beneficiaire));
//removed 25/6 /25                	document.add(createParagraph("Poste Frontalier (Code Poste): ",    beneficiaire.getDesignationPosteFrontalier() + " (" + beneficiaire.getOrigin_codePostFrontalier() + ")",  cellBenef,getColorFont(beneficiaire.getFieldColor("CodePostFrontalier"), cellTuteur))); // No specific validation rule? Keep normal font.
// removed 12/10/25 List<String> posteParts = Arrays.asList(beneficiaire.getDesignationPosteFrontalier() != null ? beneficiaire.getDesignationPosteFrontalier() : "N/A"," (",beneficiaire.getOrigin_codePostFrontalier() != null ? beneficiaire.getOrigin_codePostFrontalier() : "N/A",")");
String displayPosts = getDisplayValue(beneficiaire.getOrigin_codePostFrontalier(), beneficiaire.getCodePostFrontalier());   // added 12/10/25
List<String> posteParts = Arrays.asList(
	    beneficiaire.getDesignationPosteFrontalier() != null ? beneficiaire.getDesignationPosteFrontalier() : "N/A",
	    " (",
	    displayPosts,
	    ")"
	);
List<String> posteFields = Arrays.asList(
                			    "DesignationPosteFrontalier",
                			    "",  // (
                			    "CodePostFrontalier",
                			    ""   // )
                			);
		document.add(createParagraphWithColoredParts("Poste Frontalier (Code poste): ", cellBenef, cellTuteur, posteParts, posteFields, beneficiaire));
                	document.add(createParagraph("Date Aller: ",   formatDate(beneficiaire.getDateAllez(), formatter),  cellBenef, cellTuteur, beneficiaire, "DateAllez"));
                	document.add(createParagraph("Date Retour: ", formatDate(beneficiaire.getDateRetour(), formatter),cellBenef, cellTuteur, beneficiaire, "DateRetour"));
//removed 25/6/25     	document.add(createParagraph("Pays à visiter (Code Pays): ",beneficiaire.getDesignationPays() + " (" + beneficiaire.getOrigin_codePaysVisiter() + ")",cellBenef, getColorFont(beneficiaire.getFieldColor("CodePaysVisiter"), cellTuteur)));
// removed 12/10/25 List<String> paysParts = Arrays.asList(beneficiaire.getDesignationPays() != null ? beneficiaire.getDesignationPays() : "N/A", " (",beneficiaire.getOrigin_codePaysVisiter() != null ? beneficiaire.getOrigin_codePaysVisiter() : "N/A", ")");
String displayPays = getDisplayValue(beneficiaire.getOrigin_codePaysVisiter(), beneficiaire.getCodePaysVisiter());   // added 12/10/25
List<String> paysParts = Arrays.asList(
	    beneficiaire.getDesignationPays() != null ? beneficiaire.getDesignationPays() : "N/A",
	    " (",
	    displayPays,
	    ")"
	);
List<String> paysFields = Arrays.asList(
                			"PaysVisiter",      // Use appropriate field name if different  removed 14/7/25  DesignationPays to be PaysVisiter
                		    "",                     // "(" has no field
                		    "CodePaysVisiter",
                		    ""                      // ")" has no field
                		);
document.add(createParagraphWithColoredParts( "Pays à visiter (Code Pays): ", cellBenef, cellTuteur, paysParts,paysFields,beneficiaire));

                	// removed 25/6/25 String montantText = (beneficiaire.getMontant() != null ? decimalFormat.format(beneficiaire.getMontant()) : "N/A") + " " + (beneficiaire.getMonnaie() != null ? beneficiaire.getMonnaie() : "N/A");
                	// removed 25/6/25 document.add(createParagraph("Montant: ",   montantText,  cellBenef, getColorFont(beneficiaire.getFieldColor("Montant"), cellTuteur)));
                	List<String> montantParts = Arrays.asList(beneficiaire.getMontant() != null ? decimalFormat.format(beneficiaire.getMontant()) + " " : "N/A ", beneficiaire.getMonnaie() != null ? beneficiaire.getMonnaie() : "N/A");
                	List<String> montantFields = Arrays.asList("Montant", "Monnaie");
            		document.add(createParagraphWithColoredParts("Montant: ", cellBenef, cellTuteur, montantParts, montantFields, beneficiaire));
                	document.add(createParagraph("Contre Valeur: ",beneficiaire.getContreValeur() != null ? decimalFormat.format(beneficiaire.getContreValeur()) : "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("ContreValeur"), cellTuteur)));
                	document.add(createParagraph("Cours: ",beneficiaire.getCours() != null ? decimalFormat.format(beneficiaire.getCours()) : "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("Cours"), cellTuteur)));
                	// removed 26/6/25 document.add(createParagraph("Cours: ",beneficiaire.getCours() != null ? String.valueOf(beneficiaire.getCours()) : "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("Cours"), cellTuteur)));

               
              // removed 25/01/25 à 13h document.add(new Paragraph(beneficiaire.getMontant() != null ? "Montant: "+beneficiaire.getMontant().toString() : "Montant: "));
            //System.err.println("is tuteur file upload: "+isTuteurValid(beneficiaire.getTuteur()));
                if (beneficiaire.getTuteur() != null ) {    //   removed 18/03/25  && isTuteurValid(beneficiaire.getTuteur())) { // Check if Tuteur exists and is valid
                	// removed 9/9/25 LOGGER.info("Adding Tuteur information for beneficiaire: {}", beneficiaire.getNinBeneficiaire());
                	String ninTuteur = beneficiaire.getTuteur().getNinTuteur();
                	String ninValue = ninTuteur != null ? ninTuteur : "N/A"; 
                	document.add(createParagraph( "NIN Tuteur: ",ninValue,cellBenef, getColorFont(beneficiaire.getFieldColor("NinTuteur"), cellTuteur)));
                	//document.add(createParagraph("NIN Tuteur: ", beneficiaire.getTuteur().getNinTuteur()!=null ? beneficiaire.getTuteur().getNinTuteur(): "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("NinTuteur"), cellTuteur)));
                	//document.add(createParagraph("Nom et Prénom Tuteur: ", beneficiaire.getTuteur().getNomTuteur() + " " + beneficiaire.getTuteur().getPrenomTuteur(), cellBenef, cellTuteur));
                	List<String> tuteurParts = Arrays.asList(
                		    beneficiaire.getTuteur() != null && beneficiaire.getTuteur().getNomTuteur() != null && !beneficiaire.getTuteur().getNomTuteur().trim().isEmpty() ? beneficiaire.getTuteur().getNomTuteur()
                		        : "N/A",
                		        " ",
                		    beneficiaire.getTuteur() != null && beneficiaire.getTuteur().getPrenomTuteur() != null && !beneficiaire.getTuteur().getPrenomTuteur().trim().isEmpty()
                		        ? beneficiaire.getTuteur().getPrenomTuteur()
                		        : "N/A"
                		);
                		List<String> tuteurFields = Arrays.asList("NomTuteur", "", "PrenomTuteur");  // 26/6/25  revoir cette ligne pour les espace entre nom et prenom
                		document.add(createParagraphWithColoredParts("Nom et Prénom Tuteur: ",cellBenef,cellTuteur,tuteurParts,tuteurFields,beneficiaire));	                    	
                }else {
                    //  Si le Tuteur est manquant mais obligatoire : check couleur
                	//System.err.println("PDF tuteur is null");
                    //String tuteurColor = beneficiaire.getFieldColor("Tuteur");
                 // Vérifie aussi les champs enfants
                    //String ninTuteurColor = beneficiaire.getFieldColor("NinTuteur");
                    String tuteurColor = beneficiaire.getFieldColor("Tuteur");
                    String ninTuteurColor = beneficiaire.getFieldColor("NinTuteur");
                    String nomTuteurColor = beneficiaire.getFieldColor("NomTuteur");
                    String prenomTuteurColor = beneficiaire.getFieldColor("PrenomTuteur");
                   // boolean showTuteurLine = false;
                    boolean showNinTuteurLine = false;
                    String finalTuteurColor = "green";
                    String finalNinTuteurColor = "green";
                    boolean showTuteurLine = tuteurColor != null && !"green".equalsIgnoreCase(tuteurColor) && !"".equals(tuteurColor);
                    boolean showNinLine = ninTuteurColor != null && !"green".equalsIgnoreCase(ninTuteurColor) && !"".equals(ninTuteurColor);
                    boolean showNomLine = nomTuteurColor != null && !"green".equalsIgnoreCase(nomTuteurColor) && !"".equals(nomTuteurColor);
                    boolean showPrenomLine = prenomTuteurColor != null && !"green".equalsIgnoreCase(prenomTuteurColor) && !"".equals(prenomTuteurColor);
                    String tuteurTextFlag = beneficiaire.getFieldColor("TuteurText");
                    String tuteurText;

                    if ("red".equalsIgnoreCase(tuteurColor)) {
                        tuteurText = "Manquant (Obligatoire)";
                    } else if ("orange".equalsIgnoreCase(tuteurColor)) {
                        if ("mandatoryL".equalsIgnoreCase(tuteurTextFlag)) {
                            tuteurText = "Manquant (obligatoire)";
                        } else if ("notRequiredButPresent".equalsIgnoreCase(tuteurTextFlag)) {
                            tuteurText = "Balise inutile / Non requis";
                        } else {
                            tuteurText = "Non précisé"; // fallback
                        }
                    } else {
                        tuteurText = "Non renseigné";
                    }
                    //System.err.println("tuteur color: "+tuteurColor);
                    if (tuteurColor != null && !"green".equalsIgnoreCase(tuteurColor) && !"".equals(tuteurColor)) {
                        //LOGGER.info("Tuteur is missing but fieldColor is set → adding missing Tuteur notice in PDF with color: {}", tuteurColor);
                        //String text;
                       // if ("green".equalsIgnoreCase(tuteurColor)) {
                        //    text = "Non renseigné";  // Texte plus doux si pas d’erreur bloquante
                      //  } else {
                       //     text = "Manquant";       // Plus strict pour red/orange
                      //  }
                      //  document.add(createParagraph("Tuteur: ", text, cellBenef, getColorFont(tuteurColor, cellTuteur)));  removed  14/7/25 
                     //   showTuteurLine = true;
                       // finalTuteurColor = tuteurColor;
                    }
                    
                    if (ninTuteurColor != null && !"green".equalsIgnoreCase(ninTuteurColor) && !"".equals(ninTuteurColor)) {
                      //  showNinTuteurLine = true;
                      //  finalNinTuteurColor = ninTuteurColor;
                    }

                    // ➜ Si balise inutile : Tuteur ORANGE
                    if (showTuteurLine) {
                        // removed 9/9/25 LOGGER.info("Tuteur balise inutile ou non fourni → adding notice in PDF with color: {}", tuteurColor);
                        document.add(createParagraph("Tuteur: ", tuteurText, cellBenef, getColorFont(tuteurColor, cellTuteur)));
                    }

                    // ➜ Si NIN invalide : ligne spécifique
                    if (showNinLine) {
                    	// removed 9/9/25  LOGGER.info("NIN Tuteur invalide → adding notice in PDF with color: {}", ninTuteurColor);
                        document.add(createParagraph("NIN Tuteur: ", "Invalide ou vide", cellBenef, getColorFont(ninTuteurColor, cellTuteur)));
                    }
                    
                    List<String> nomPrenomParts = new ArrayList<>();
                    List<String> nomPrenomFields = new ArrayList<>();
                    List<String> nomPrenomColors = new ArrayList<>();

                    if (showNomLine) {
                        nomPrenomParts.add("Nom");
                        nomPrenomFields.add("NomTuteur");
                        nomPrenomColors.add(nomTuteurColor);
                    }
                    if (showPrenomLine) {
                        nomPrenomParts.add("Prénom");
                        nomPrenomFields.add("PrenomTuteur");
                        nomPrenomColors.add(prenomTuteurColor);
                    }
                    
                    if (showNomLine || showPrenomLine) {
                        List<String> tuteurParts = Arrays.asList(
                            showNomLine ? "Nom" : "N/A",
                            " ",
                            showPrenomLine ? "Prénom" : "N/A"
                        );
                        List<String> tuteurFields = Arrays.asList(
                            "NomTuteur",
                            "", // Espace séparateur
                            "PrenomTuteur"
                        );
                        document.add(
                            createParagraphWithColoredParts("Nom et Prénom Tuteur: ", cellBenef, cellTuteur, tuteurParts, tuteurFields, beneficiaire)
                        );
                    }

                }
               //  removed 26/01/25 document.newPage();
                  currentIndex++;	
                  addLegendSection(document);
            }  // end for beneficiaire 
        }// end for agence

        //document.add(table);
        
      // removed 14:25 26/01/25  document.add(Chunk.NEWLINE);
    }
	
	document.close();
	LOGGER.info("PDF generation completed successfully."); 
	String fileName11 = "DEC";
	if(alc_dec_copy.equalsIgnoreCase("o")) {
		LOGGER.info("Copy PDF ALC DECLARATION to File Systeme");
		
		// Construct the new PDF file name
		String pdfFileName = declaration.getNewFilename().substring(0, declaration.getNewFilename().lastIndexOf("."))+ "_" + fileName11 + ".pdf";
		//System.err.println("copy er: "+pdfFileName);
		//System.err.println("copy er dest: "+destination);
		Path destinationPath = Paths.get(destination, pdfFileName);

		// Convert ByteArrayOutputStream to InputStream
		try (InputStream pdfInputStream = new ByteArrayInputStream(baos.toByteArray())) {
		    // Use Files.copy() to copy the InputStream to the destination path
		    java.nio.file.Files.copy(pdfInputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
		    LOGGER.info("PDF Declaration successfully copied to: " + destinationPath);
		} catch (IOException e) {
		    LOGGER.error("Error copying PDF Declaration file: " + e.getMessage(), e);
		}
	}
	writePDFToResponseSuccessALC(context.getExternalContext(), baos, fileName11, declaration.getNewFilename()); // removed 14/7/25 filename);
	context.responseComplete();

      }

    public static void writePDFToResponseSuccessALC(ExternalContext externalContext, ByteArrayOutputStream baos, String fileName,String filename) throws Exception {
     try {
    	 externalContext.responseReset();
			externalContext.setResponseContentType("application/pdf");
			externalContext.setResponseHeader("Expires", "0");
			externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			externalContext.setResponseHeader("Pragma", "public");
			externalContext.setResponseHeader("Content-disposition", "attachment;filename=" + filename.substring(0, filename.lastIndexOf("."))+"_"+fileName + ".pdf");
			externalContext.setResponseContentLength(baos.size());
        try (OutputStream out = externalContext.getResponseOutputStream()) {
            baos.writeTo(out);
            out.flush();
        }
        LOGGER.info("write PDF To Response Success ALC");
    	
	} catch (Exception e) {
		//System.err.println("write to response"); 
		// removed 29/6/25 LOGGER.info("Write PDF To Response success exception ",e);
		//e.printStackTrace();
		if (e instanceof ClientAbortException) {
            LOGGER.info("Client aborted download while writing PDF.");
        } else {
            LOGGER.info("Write PDF To Response failed", e);
            throw new RuntimeException("Error writing PDF response", e);

        }
	}
    }
    
    private static String getDisplayValue(String originValue, String mainValue) {
        return originValue != null ? originValue 
             : (mainValue != null ? mainValue : "N/A");
    }


    // === === === === === === === ===
    // === HELPERS BELOW ===

    public static String formatDate(LocalDate date, DateTimeFormatter formatter) {
        try {
            return date != null ? date.format(formatter) : "N/A";
        } catch (Exception e) {
            return "N/A";
        }
    }

    public static boolean isTuteurValid(Tuteur tuteur) {
        if (tuteur == null) return false;
        return tuteur.getNinTuteur() != null && !tuteur.getNinTuteur().isEmpty();
    }

    public static void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    public static PdfPCell getHeaderCell(String content, Font font, int colspan, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(content, font));
        cell.setColspan(colspan);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(6f);
        cell.setBorder(Rectangle.NO_BORDER);
        if (bgColor != null) {
            cell.setBackgroundColor(bgColor);
        } else {
            cell.setBackgroundColor(new Color(232, 232, 232));
        }
        return cell;
    }

    public static Color mapColor(String colorName) {
        if (colorName == null) return new Color(232, 232, 232);
        switch (colorName.toLowerCase()) {
            case "blue": return new Color(92, 192, 249);
            case "green": return new Color(0, 175, 0);
            case "red": return new Color(255, 0, 0);
            case "orange": return new Color(255, 145, 0);
            case "purple": return new Color(102, 0, 204);
            default: return new Color(232, 232, 232);
        }
    }

    public static Paragraph createParagraph(String label, String value, Font boldFont, Font normalFont) {
        Paragraph paragraph = new Paragraph();
        paragraph.add(new Chunk(label != null ? label : "Label N/A", boldFont));
        paragraph.add(new Chunk(value != null ? value : "N/A", normalFont));
        return paragraph;
    }

    public static Paragraph createParagraph(String label, String value, Font boldFont, Font baseFont, Beneficiaire beneficiaire, String fieldName) {
        String color = beneficiaire.getFieldColor(fieldName);
        Font coloredFont = getColorFont(color, baseFont);
        return createParagraph(label, value, boldFont, coloredFont);
    }

    public static Paragraph createParagraph(String label, String value, Font boldFont, Font baseFont, Declaration declaration, String fieldName) {
        String color = declaration.getFieldColor(fieldName);
        Font coloredFont = getColorFont(color, baseFont);
        return createParagraph(label, value, boldFont, coloredFont);
    }

    public static Paragraph createParagraphWithColoredParts(String label, Font boldFont, Font baseFont, List<String> parts, List<String> fieldNames, Beneficiaire beneficiaire) {
        Paragraph paragraph = new Paragraph();
        paragraph.add(new Chunk(label != null ? label : "Label N/A", boldFont));
        for (int i = 0; i < parts.size(); i++) {
            String text = parts.get(i) != null ? parts.get(i) : "N/A";
            String fieldName = (fieldNames.size() > i && fieldNames.get(i) != null) ? fieldNames.get(i) : "";
            String color = beneficiaire.getFieldColor(fieldName);
            Font coloredFont = getColorFont(color != null ? color : "black", baseFont);
            paragraph.add(new Chunk(text, coloredFont));
        }
        return paragraph;
    }

    public static Font getColorFont(String colorName, Font baseFont) {
        Color color;
        switch (colorName != null ? colorName.toLowerCase() : "") {
            case "red": color = Color.RED; break;
            case "orange": color = new Color(255, 145, 0); break;
            default: color = Color.BLACK; break;
        }
        // removed 9/7/25 Font coloredFont = new Font(baseFont);
        Font coloredFont = baseFont != null ? new Font(baseFont) : new Font();  // added  9/7/25 

        coloredFont.setColor(color);
        return coloredFont;
    }

    public static boolean isGreenOrGray(String colorName) {
        if (colorName == null || colorName.trim().isEmpty()) return true;
        String lower = colorName.toLowerCase();
        return lower.equals("green") || lower.equals("gray");
    }

    public static String resolveColorMerge(String color1, String color2) {
        if ("red".equalsIgnoreCase(color1) || "red".equalsIgnoreCase(color2)) return "red";
        if ("orange".equalsIgnoreCase(color1) || "orange".equalsIgnoreCase(color2)) return "orange";
        return "green";
    }

    public static void addLegendSection(Document document) throws DocumentException {
        Font legendFont = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.BLACK);
        Font zapf = new Font(Font.ZAPFDINGBATS, 10);
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(70f);
        table.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        Chunk redDot = new Chunk(String.valueOf((char) 108), new Font(Font.ZAPFDINGBATS, 10, Font.NORMAL, Color.RED));
        Phrase redPhrase = new Phrase(); redPhrase.add(redDot); redPhrase.add(new Chunk(" Critique", legendFont));

        Chunk orangeDot = new Chunk(String.valueOf((char) 108), new Font(Font.ZAPFDINGBATS, 10, Font.NORMAL, new Color(255, 145, 0)));
        Phrase orangePhrase = new Phrase(); orangePhrase.add(orangeDot); orangePhrase.add(new Chunk(" Avertissement", legendFont));

        Chunk blackDot = new Chunk(String.valueOf((char) 108), new Font(Font.ZAPFDINGBATS, 10, Font.NORMAL, Color.BLACK));
        Phrase blackPhrase = new Phrase(); blackPhrase.add(blackDot); blackPhrase.add(new Chunk(" Valide", legendFont));

        table.addCell(getLegendCell(redPhrase));
        table.addCell(getLegendCell(orangePhrase));
        table.addCell(getLegendCell(blackPhrase));

        document.add(table);
    }

    private static PdfPCell getLegendCell(Phrase phrase) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(3f);
        return cell;
    }
    
    /*  PDF ERRORS */
    
    public static void generateErrorsPdf(ALC_XSD_Errors errors,
            String symbols,
            String decimalSeparator,
            String filename,
            String orgAbbrev,
            String currentUser,
            String imageSmall,
            String destination,
            boolean showToUser,
            boolean copyToFs
            ) throws Exception {
ByteArrayOutputStream baos = new ByteArrayOutputStream();
Document document = new Document(PageSize.A4.rotate());

try {
	// removed 04/06/26 MDC.put("BankName", orgAbbrev);
	// removed 04/06/26 MDC.put("UserName", currentUser);

PdfWriter writer = PdfWriter.getInstance(document, baos);

FacesContext context = FacesContext.getCurrentInstance();
ExternalContext externalContext = context.getExternalContext();
ServletContext servletContext = (ServletContext) externalContext.getContext();

//ServletContext servletContext = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
URL im = servletContext.getResource("/resources/images/banq/" + imageSmall + ".png");

writer.setPageEvent(new PdfEventHandler(servletContext, im));
document.open();

// Header info
document.add(new Paragraph(" "));
document.add(new Paragraph(" "));

document.add(new Paragraph("Upload ID: " + errors.getNumUpload()));
document.add(new Paragraph("Declaration ID: " + errors.getIdDeclaration()));
document.add(new Paragraph("Identified By: " + errors.getId()));
document.add(new Paragraph("File Name: " + errors.getFilename()));
document.add(new Paragraph("Uploaded By: " + errors.getUsername()));

DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
document.add(new Paragraph("Uploaded At: " + errors.getTimeUpload().format(formatter)));

document.add(new Paragraph(" "));
document.add(new Paragraph("Liste des IRRÉGULARITÉS :"));
document.add(new Paragraph(" "));

Font cellTuteur = new Font(Font.HELVETICA, 12);
Font cellBenef = new Font(Font.HELVETICA, 12, Font.BOLD);

int x = 1;
int previousPageNumber = writer.getPageNumber();

for (String alcError : errors.getErrors()) {
int currentPageNumber = writer.getCurrentPageNumber();
if (currentPageNumber != previousPageNumber) {
document.add(Chunk.NEWLINE);
document.add(Chunk.NEWLINE);
}
previousPageNumber = currentPageNumber;

Chunk boldChunk = new Chunk(x + "-: ", cellBenef);
Chunk normalChunk = new Chunk(alcError, cellTuteur);

Paragraph paragraph = new Paragraph();
paragraph.add(boldChunk);
paragraph.add(normalChunk);

document.add(paragraph);
document.add(new Paragraph(" "));
x++;
}

document.close();

// === Show to user (download) ===
if (showToUser) {
writePDFToResponseErrorsALC(externalContext, baos, filename, "IRREGULARITE");
context.responseComplete();
}

// === Copy to filesystem ===
if (copyToFs) {
	String pdfFileName = errors.getNewFilename().substring(0,errors.getNewFilename().lastIndexOf(".")) + "_IRREGULARITE.pdf";
	Path destinationPath = Paths.get(destination, pdfFileName);
	
	try (InputStream pdfInputStream = new ByteArrayInputStream(baos.toByteArray())) {
	Files.copy(pdfInputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
	LOGGER.info("PDF ERRORS successfully copied to: {}", destinationPath);
	}
}

} /*
	 * catch (Exception e) {
	 * LOGGER.info("Erreur lors de la génération du PDF Errors", e);
	 * FacesContext.getCurrentInstance().addMessage(null,new
	 * FacesMessage(FacesMessage.SEVERITY_FATAL,"Erreur Creation PDF Errors",
	 * e.getMessage())); }
	 */

finally {
	// removed 04/06/26 MDC.clear();
}
}

private static void writePDFToResponseErrorsALC(ExternalContext externalContext,
                       ByteArrayOutputStream baos,
                       String filename,
                       String suffix) {
try {
externalContext.responseReset();
externalContext.setResponseContentType("application/pdf");
externalContext.setResponseHeader("Expires", "0");
externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
externalContext.setResponseHeader("Pragma", "public");
externalContext.setResponseHeader("Content-disposition","attachment;filename=" + filename.substring(0, filename.lastIndexOf(".")) + "_" + suffix + ".pdf");
externalContext.setResponseContentLength(baos.size());

try (OutputStream out = externalContext.getResponseOutputStream()) {
baos.writeTo(out);
out.flush();
}

} catch (Exception e) {
if (e instanceof org.apache.catalina.connector.ClientAbortException) {
LOGGER.info("Client aborted download while writing PDF.");
} else {
LOGGER.error("Write PDF To Response failed", e);
}
}
}


      /* PDF Copy to file system */


public static void generateDeclarationPdfToFile(
        Declaration declaration,
        DecimalFormatSymbols symbols,
        char decimalSeparator,
        String filename,
        String orgAbbrev,
        String currentUser,
        String imageSmall,
        String destination,ServletContext servletContext) throws Exception {



	// removed 04/06/26  MDC.put("BankName", orgAbbrev); //  removed 7/6/25 sessionMB.getOrg_abreviation());
	// removed 04/06/26  MDC.put("UserName", currentUser);  //  removed 7/6/25 sessionMB.getCurrentUser());

    LOGGER.info("Asynch Starting PDF generation for declaration.");
   
    Document document = new Document(PageSize.A4.rotate());
    DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", symbols);
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  // removed 02/06/26   ByteArrayOutputStream baos = new ByteArrayOutputStream();
    
 // FIX: write DIRECTLY to file — no ByteArrayOutputStream, no double buffer
    // A 30 MB PDF now costs 30 MB instead of 60 MB
    String fileName11 = "DEC";
    // Construct the new PDF file name exactly as you currently do
    String pdfFileName = declaration.getNewFilename().substring(0, declaration.getNewFilename().lastIndexOf(".")) + "_" + fileName11 + ".pdf";    
    // Create the Path object. 
    Path destinationPath = Paths.get(destination, pdfFileName);
    try (FileOutputStream fos = new FileOutputStream(destinationPath.toFile())) {
    	
    	PdfWriter writer = PdfWriter.getInstance(document,fos); // baos);

        URL im = servletContext.getResource("/resources/images/banq/" + imageSmall + ".png"); // removed 7/6/25 sessionMB.getImage_small() + ".png");
        writer.setPageEvent(new PdfEventHandler(servletContext, im));

        document.open();
        LOGGER.info("Asynch Document opened successfully.");

        Font cellBenef = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font cellTuteur = new Font(Font.HELVETICA, 12);
        Font cellFont = new Font(Font.HELVETICA, 10);


    	LOGGER.info("Asynch Declaration found: ID {}", declaration.getId());		    	
    document.add(new Paragraph(" "));   document.add(new Paragraph(" "));

    // Add title
    Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
    //Font cellFont = new Font(Font.HELVETICA, 10);       Font cellTuteur=new Font(Font.HELVETICA,12);  Font cellBenef=new Font(Font.HELVETICA,12,Font.BOLD);  
    Font agenceFont = new Font(Font.HELVETICA, 14, Font.BOLD);
    LocalDate dateArrete = declaration.getEntete() != null ? declaration.getEntete().getDateArrete() : null;
    String dateArreteStr = dateArrete != null ? dateArrete.format(formatter) : "Non renseignée";
    // removed 26/6/25 Font colorFont = getColorFont(declaration.getFieldColor("DateArrete"), cellBenef);

    //System.err.println("declaration color: "+declaration.getColor()); System.err.println("declara stat: "+declaration.getStatusDeclaration()); System.err.println("declaration stat desc: "+declaration.getStatusDecDescription());
    //System.err.println("pdf declaration date arreter color: "+declaration.getFieldColor("DateArrete"));
    document.add(createParagraph("Date Arrêté: ", dateArreteStr, cellBenef, cellTuteur, declaration, "DateArrete"));
    // removed 26/6/25 document.add(new Paragraph("Date Arrete: " + dateArreteStr, colorFont));	        
    String idStr = declaration.getId() != null ? declaration.getId().toString() : "N/A";
    Font idFont = getColorFont(declaration.getColor(), cellBenef);
    document.add(createParagraph("Declaration ID: ", idStr, cellBenef, idFont));
    // removed 26/6/25 document.add(new Paragraph("Declaration ID: " + declaration.getId(),colorDec));        

    //Font arial12 = FontUtil.getSafeFont(servletContext, 12, Font.NORMAL);
    //Font arial12Bold = FontUtil.getSafeFont(servletContext, 12, Font.BOLD);
    boolean isFirstAgency = true;    
    for (Detail detail : declaration.getDetail()) {
        // Add CodeAgence as header

        for (Agence agence : detail.getAgences()) {
        	//  removed 25/01/25  à 12:25 document.add(new Paragraph("Code Agence: " + agence.getCodeAgence(), titleFont));
        	// removed 7/9/25 LOGGER.info("Processing agency: {}", agence.getCodeAgence());
        	if (!isFirstAgency) {
        		//LOGGER.info("Asynch New page added for agency: {}", agence.getCodeAgence());   //System.err.println("inside isFirst: "+isFirstAgency);
        		document.newPage();
            }
            isFirstAgency = false; // Mark that the first agency has been processed
    		/*
    		 * if (document.getPageNumber() != 0) {
    		 * System.err.println("document get page number !=1"); document.newPage(); }
    		 */
        	PdfPTable tableAgence = new PdfPTable(1);
        	tableAgence.setWidthPercentage(40);  // removed 26/6/25 (100); // Set table width to 100% of the page
        	//        	tableAgence.setLockedWidth(true);
        	tableAgence.setSpacingBefore(10f);
        	tableAgence.setSpacingAfter(10f);
        	//Font fontAgence= getColorFont(declaration.getFieldColor("agence"), cellBenef);  
        	
        	//  removed 29/6/25 Color colorAgence = mapColor(declaration.getFieldColor("Agence"));
        	Color colorAgence = mapColor(agence.getColorAgence());
        	
        	tableAgence.addCell(getHeaderCell("Code Agence: "+agence.getOriginCodeAgence(), cellBenef, 1,colorAgence)); // removed 25/6/25 colorAgence ete null	            	
        	//document.add(Chunk.NEWLINE);   //  removed 16/02/25  added 09/02/25
        	document.add(new Paragraph(" "));  // added 16/02/25 
                document.add(tableAgence);
            //document.add(Chunk.NEWLINE);
                
            // Get the total number of Beneficiaires
               int totalBeneficiaires = agence.getBeneficiaires().size();
               int currentIndex = 0;
        	for (Beneficiaire beneficiaire : agence.getBeneficiaires()) {
        		// removed 7/9/25 LOGGER.info("Processing beneficiaire: {}", beneficiaire.getNinBeneficiaire());   	//System.err.println("after for bene: "+currentIndex);
        		if (currentIndex > 0) {
                    document.newPage();   
                    // removed 7/9/25 LOGGER.info("New page added for next beneficiaire.");
                }
        		PdfPTable table = new PdfPTable(1); // Columns for Beneficiaire details
    	            //table.setWidthPercentage(100);
        		table.setTotalWidth(250f);
            	table.setLockedWidth(true);          // added 26/6/25  Let it auto-size based on content
    	            table.setSpacingBefore(10f);
    	            table.setSpacingAfter(10f);

    	            // Add table headers
    	            //table.addCell("NIN Beneficiaire: "+beneficiaire.getNinBeneficiaire());
    	            //System.err.println("color ben:"+beneficiaire.getColorBenef());
    	          // removed 22/6/25  Color color = mapColor(beneficiaire.getColorBenef());
    	            /* added 22/6/25 */
    	           String originalColorName = beneficiaire.getColorBenef();
    	          Color color = mapColor(originalColorName);

    	          // Only override green, null, or gray values
    	          if (isGreenOrGray(originalColorName)) {
    	        	 String overrideColorName = beneficiaire.resolveFieldLevelColorOverride();
    	              if (overrideColorName != null) {
    	                  color = mapColor(overrideColorName);
    	              }
    	          }
    	         
    	         /* added 22/6/25 */
    	          // System.err.println("COLOR: "+color.getRGB());
    	           table.addCell(getHeaderCell("NIN beneficiaire: "+beneficiaire.getNinBeneficiaire(), cellBenef, 1,color));
            	//table.addCell(beneficiaire.getNinBeneficiaire());
    	         
    	        //  document.add(Chunk.NEWLINE);   // added 10/02/25  removed 13/02/25
    	          document.add(new Paragraph(" ")); // added 13/02/25     	          
    	          
                document.add(table);
                // removed  26/6/25  addLegendSection(document);
                //document.add(new Paragraph("NIN Bénéficiaire: "+beneficiaire.getNinBeneficiaire()));  removed  16/02/25 
                // removed 7/4/25  document.add(createParagraph("Date d’Octroi: ", beneficiaire.getDateOctroiChange().format(formatter), cellBenef, cellTuteur));
                document.add(createParagraph("Date d’Octroi: ",  	    formatDate(beneficiaire.getDateOctroiChange(), formatter),       	    cellBenef, cellTuteur, beneficiaire, "DateOctroiChange"));
                	String nom = beneficiaire.getNomBeneficiaire() != null ? beneficiaire.getNomBeneficiaire() : "N/A";
                	String prenom = beneficiaire.getPrenomBeneficiaire() != null ? beneficiaire.getPrenomBeneficiaire() : "N/A";
                	String mergedColorNomPrenom = resolveColorMerge(     	    beneficiaire.getFieldColor("NomBeneficiaire"), 	    beneficiaire.getFieldColor("PrenomBeneficiaire")            	);
                	document.add(createParagraph("Nom et Prénom: ", nom + " " + prenom,   	    cellBenef, getColorFont(mergedColorNomPrenom, cellTuteur)));

                	document.add(createParagraph("Numéro de Passeport: ",            	    beneficiaire.getNumeroPassport(),         	    cellBenef, cellTuteur, beneficiaire, "NumeroPassport"));

                	document.add(createParagraph("Date de Naissance: ",    formatDate(beneficiaire.getDateNaissanceBeneficiaire(), formatter),    cellBenef, cellTuteur, beneficiaire, "DateNaissanceBeneficiaire"));

                	// removed  25/6/25 document.add(createParagraph("Moyen de Transport (Code Moyen): ", beneficiaire.getMoyenTransport() + " (" + beneficiaire.getOrigin_codeMoyenTransport() + ")",    cellBenef, getColorFont(beneficiaire.getFieldColor("CodeMoyenTransport"), cellTuteur)));
    List<String> moyenParts = Arrays.asList(beneficiaire.getMoyenTransport() != null ? beneficiaire.getMoyenTransport() : "N/A", " (",beneficiaire.getOrigin_codeMoyenTransport() != null ? beneficiaire.getOrigin_codeMoyenTransport() : "N/A",")");
                		List<String> moyenFields = Arrays.asList(
                		    "MoyenTransport", // or use the actual field name
                		    "",               // static "(" — no color field
                		    "CodeMoyenTransport",
                		    ""                // static ")"
                		);
                		document.add(createParagraphWithColoredParts("Moyen de Transport (Code moyen): ", cellBenef, cellTuteur, moyenParts, moyenFields, beneficiaire));
    //removed 25/6 /25                	document.add(createParagraph("Poste Frontalier (Code Poste): ",    beneficiaire.getDesignationPosteFrontalier() + " (" + beneficiaire.getOrigin_codePostFrontalier() + ")",  cellBenef,getColorFont(beneficiaire.getFieldColor("CodePostFrontalier"), cellTuteur))); // No specific validation rule? Keep normal font.
    List<String> posteParts = Arrays.asList(beneficiaire.getDesignationPosteFrontalier() != null ? beneficiaire.getDesignationPosteFrontalier() : "N/A"," (",beneficiaire.getOrigin_codePostFrontalier() != null ? beneficiaire.getOrigin_codePostFrontalier() : "N/A",")"
                			);
                			List<String> posteFields = Arrays.asList(
                			    "DesignationPosteFrontalier",
                			    "",  // (
                			    "CodePostFrontalier",
                			    ""   // )
                			);
    	document.add(createParagraphWithColoredParts("Poste Frontalier (Code poste): ", cellBenef, cellTuteur, posteParts, posteFields, beneficiaire));
                	document.add(createParagraph("Date Aller: ",   formatDate(beneficiaire.getDateAllez(), formatter),  cellBenef, cellTuteur, beneficiaire, "DateAllez"));
                	document.add(createParagraph("Date Retour: ", formatDate(beneficiaire.getDateRetour(), formatter),cellBenef, cellTuteur, beneficiaire, "DateRetour"));
    //removed 25/6/25     	document.add(createParagraph("Pays à visiter (Code Pays): ",beneficiaire.getDesignationPays() + " (" + beneficiaire.getOrigin_codePaysVisiter() + ")",cellBenef, getColorFont(beneficiaire.getFieldColor("CodePaysVisiter"), cellTuteur)));
    List<String> paysParts = Arrays.asList(beneficiaire.getDesignationPays() != null ? beneficiaire.getDesignationPays() : "N/A", " (",beneficiaire.getOrigin_codePaysVisiter() != null ? beneficiaire.getOrigin_codePaysVisiter() : "N/A", ")");
                		List<String> paysFields = Arrays.asList(
                			"PaysVisiter",      // Use appropriate field name if different  removed 14/7/25  DesignationPays to be PaysVisiter
                		    "",                     // "(" has no field
                		    "CodePaysVisiter",
                		    ""                      // ")" has no field
                		);
    document.add(createParagraphWithColoredParts( "Pays à visiter (Code Pays): ", cellBenef, cellTuteur, paysParts,paysFields,beneficiaire));

                	// removed 25/6/25 String montantText = (beneficiaire.getMontant() != null ? decimalFormat.format(beneficiaire.getMontant()) : "N/A") + " " + (beneficiaire.getMonnaie() != null ? beneficiaire.getMonnaie() : "N/A");
                	// removed 25/6/25 document.add(createParagraph("Montant: ",   montantText,  cellBenef, getColorFont(beneficiaire.getFieldColor("Montant"), cellTuteur)));
                	List<String> montantParts = Arrays.asList(beneficiaire.getMontant() != null ? decimalFormat.format(beneficiaire.getMontant()) + " " : "N/A ", beneficiaire.getMonnaie() != null ? beneficiaire.getMonnaie() : "N/A");
                	List<String> montantFields = Arrays.asList("Montant", "Monnaie");
            		document.add(createParagraphWithColoredParts("Montant: ", cellBenef, cellTuteur, montantParts, montantFields, beneficiaire));
                	document.add(createParagraph("Contre Valeur: ",beneficiaire.getContreValeur() != null ? decimalFormat.format(beneficiaire.getContreValeur()) : "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("ContreValeur"), cellTuteur)));
                	document.add(createParagraph("Cours: ",beneficiaire.getCours() != null ? decimalFormat.format(beneficiaire.getCours()) : "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("Cours"), cellTuteur)));
                	// removed 26/6/25 document.add(createParagraph("Cours: ",beneficiaire.getCours() != null ? String.valueOf(beneficiaire.getCours()) : "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("Cours"), cellTuteur)));

               
              // removed 25/01/25 à 13h document.add(new Paragraph(beneficiaire.getMontant() != null ? "Montant: "+beneficiaire.getMontant().toString() : "Montant: "));
            //System.err.println("is tuteur file upload: "+isTuteurValid(beneficiaire.getTuteur()));
                if (beneficiaire.getTuteur() != null ) {    //   removed 18/03/25  && isTuteurValid(beneficiaire.getTuteur())) { // Check if Tuteur exists and is valid
                	//LOGGER.info("Asynch Adding Tuteur information for beneficiaire: {}", beneficiaire.getNinBeneficiaire());
                	String ninTuteur = beneficiaire.getTuteur().getNinTuteur();
                	String ninValue = ninTuteur != null ? ninTuteur : "N/A"; 
                	document.add(createParagraph( "NIN Tuteur: ",ninValue,cellBenef, getColorFont(beneficiaire.getFieldColor("NinTuteur"), cellTuteur)));
                	//document.add(createParagraph("NIN Tuteur: ", beneficiaire.getTuteur().getNinTuteur()!=null ? beneficiaire.getTuteur().getNinTuteur(): "N/A",cellBenef, getColorFont(beneficiaire.getFieldColor("NinTuteur"), cellTuteur)));
                	//document.add(createParagraph("Nom et Prénom Tuteur: ", beneficiaire.getTuteur().getNomTuteur() + " " + beneficiaire.getTuteur().getPrenomTuteur(), cellBenef, cellTuteur));
                	List<String> tuteurParts = Arrays.asList(
                		    beneficiaire.getTuteur() != null && beneficiaire.getTuteur().getNomTuteur() != null && !beneficiaire.getTuteur().getNomTuteur().trim().isEmpty() ? beneficiaire.getTuteur().getNomTuteur()
                		        : "N/A",
                		        " ",
                		    beneficiaire.getTuteur() != null && beneficiaire.getTuteur().getPrenomTuteur() != null && !beneficiaire.getTuteur().getPrenomTuteur().trim().isEmpty()
                		        ? beneficiaire.getTuteur().getPrenomTuteur()
                		        : "N/A"
                		);
                		List<String> tuteurFields = Arrays.asList("NomTuteur", "", "PrenomTuteur");  // 26/6/25  revoir cette ligne pour les espace entre nom et prenom
                		document.add(createParagraphWithColoredParts("Nom et Prénom Tuteur: ",cellBenef,cellTuteur,tuteurParts,tuteurFields,beneficiaire));	                    	
                }else {
                    //  Si le Tuteur est manquant mais obligatoire : check couleur
                	//System.err.println("PDF tuteur is null");
                    //String tuteurColor = beneficiaire.getFieldColor("Tuteur");
                 // Vérifie aussi les champs enfants
                    //String ninTuteurColor = beneficiaire.getFieldColor("NinTuteur");
                    String tuteurColor = beneficiaire.getFieldColor("Tuteur");
                    String ninTuteurColor = beneficiaire.getFieldColor("NinTuteur");
                    String nomTuteurColor = beneficiaire.getFieldColor("NomTuteur");
                    String prenomTuteurColor = beneficiaire.getFieldColor("PrenomTuteur");
                   // boolean showTuteurLine = false;
                    boolean showNinTuteurLine = false;
                    String finalTuteurColor = "green";
                    String finalNinTuteurColor = "green";
                    boolean showTuteurLine = tuteurColor != null && !"green".equalsIgnoreCase(tuteurColor) && !"".equals(tuteurColor);
                    boolean showNinLine = ninTuteurColor != null && !"green".equalsIgnoreCase(ninTuteurColor) && !"".equals(ninTuteurColor);
                    boolean showNomLine = nomTuteurColor != null && !"green".equalsIgnoreCase(nomTuteurColor) && !"".equals(nomTuteurColor);
                    boolean showPrenomLine = prenomTuteurColor != null && !"green".equalsIgnoreCase(prenomTuteurColor) && !"".equals(prenomTuteurColor);
                    String tuteurTextFlag = beneficiaire.getFieldColor("TuteurText");
                    String tuteurText;

                    if ("red".equalsIgnoreCase(tuteurColor)) {
                        tuteurText = "Manquant (Obligatoire)";
                    } else if ("orange".equalsIgnoreCase(tuteurColor)) {
                        if ("mandatoryL".equalsIgnoreCase(tuteurTextFlag)) {
                            tuteurText = "Manquant (obligatoire)";
                        } else if ("notRequiredButPresent".equalsIgnoreCase(tuteurTextFlag)) {
                            tuteurText = "Balise inutile / Non requis";
                        } else {
                            tuteurText = "Non précisé"; // fallback
                        }
                    } else {
                        tuteurText = "Non renseigné";
                    }
                    //System.err.println("tuteur color: "+tuteurColor);
                    if (tuteurColor != null && !"green".equalsIgnoreCase(tuteurColor) && !"".equals(tuteurColor)) {
                        //LOGGER.info("Tuteur is missing but fieldColor is set → adding missing Tuteur notice in PDF with color: {}", tuteurColor);
                        //String text;
                       // if ("green".equalsIgnoreCase(tuteurColor)) {
                        //    text = "Non renseigné";  // Texte plus doux si pas d’erreur bloquante
                      //  } else {
                       //     text = "Manquant";       // Plus strict pour red/orange
                      //  }
                      //  document.add(createParagraph("Tuteur: ", text, cellBenef, getColorFont(tuteurColor, cellTuteur)));  removed  14/7/25 
                     //   showTuteurLine = true;
                       // finalTuteurColor = tuteurColor;
                    }
                    
                    if (ninTuteurColor != null && !"green".equalsIgnoreCase(ninTuteurColor) && !"".equals(ninTuteurColor)) {
                      //  showNinTuteurLine = true;
                      //  finalNinTuteurColor = ninTuteurColor;
                    }

                    // ➜ Si balise inutile : Tuteur ORANGE
                    if (showTuteurLine) {
                        //LOGGER.info("Asynch Tuteur balise inutile ou non fourni → adding notice in PDF with color: {}", tuteurColor);
                        document.add(createParagraph("Tuteur: ", tuteurText, cellBenef, getColorFont(tuteurColor, cellTuteur)));
                    }

                    // ➜ Si NIN invalide : ligne spécifique
                    if (showNinLine) {
                        //LOGGER.info("Asynch NIN Tuteur invalide → adding notice in PDF with color: {}", ninTuteurColor);
                        document.add(createParagraph("NIN Tuteur: ", "Invalide ou vide", cellBenef, getColorFont(ninTuteurColor, cellTuteur)));
                    }
                    
                    List<String> nomPrenomParts = new ArrayList<>();
                    List<String> nomPrenomFields = new ArrayList<>();
                    List<String> nomPrenomColors = new ArrayList<>();

                    if (showNomLine) {
                        nomPrenomParts.add("Nom");
                        nomPrenomFields.add("NomTuteur");
                        nomPrenomColors.add(nomTuteurColor);
                    }
                    if (showPrenomLine) {
                        nomPrenomParts.add("Prénom");
                        nomPrenomFields.add("PrenomTuteur");
                        nomPrenomColors.add(prenomTuteurColor);
                    }
                    
                    if (showNomLine || showPrenomLine) {
                        List<String> tuteurParts = Arrays.asList(
                            showNomLine ? "Nom" : "N/A",
                            " ",
                            showPrenomLine ? "Prénom" : "N/A"
                        );
                        List<String> tuteurFields = Arrays.asList(
                            "NomTuteur",
                            "", // Espace séparateur
                            "PrenomTuteur"
                        );
                        document.add(
                            createParagraphWithColoredParts("Nom et Prénom Tuteur: ", cellBenef, cellTuteur, tuteurParts, tuteurFields, beneficiaire)
                        );
                    }

                }
               //  removed 26/01/25 document.newPage();
                  currentIndex++;	
                  addLegendSection(document);
            }  // end for beneficiaire 
        }// end for agence

        //document.add(table);
        
      // removed 14:25 26/01/25  document.add(Chunk.NEWLINE);
    }

    document.close();

    	
    	
    	
    }catch (Exception e) {
        LOGGER.error("PDF Declaration Util Error generating PDF: " + e.getMessage(), e);
        throw e;
    }

   //  removed 10/06/26 LOGGER.info("Asynch PDF generation completed successfully.");
    
// removed 02/06/26 String fileName11 = "DEC";

	//  removed 8/9/25 LOGGER.info("Copy PDF ALC DECLARATION to File Systeme");
	
	// Construct the new PDF file name
//	String pdfFileName = declaration.getNewFilename().substring(0, declaration.getNewFilename().lastIndexOf("."))+ "_" + fileName11 + ".pdf";
	//System.err.println("copy er: "+pdfFileName);
	//System.err.println("copy er dest: "+destination);
//	Path destinationPath = Paths.get(destination, pdfFileName);

	// Convert ByteArrayOutputStream to InputStream
	/*
	 * removed 02/06/26 
	 * 
	 * try (InputStream pdfInputStream = new
	 * ByteArrayInputStream(baos.toByteArray())) { // Use Files.copy() to copy the
	 * InputStream to the destination path java.nio.file.Files.copy(pdfInputStream,
	 * destinationPath, StandardCopyOption.REPLACE_EXISTING);
	 * LOGGER.info("Asynch PDF Declaration successfully copied to: " +
	 * destinationPath); } catch (IOException e) {
	 * LOGGER.info("Asynch Error copying PDF Declaration file: " + e.getMessage(),
	 * e); }
	 */

  
}


public static void generateErrorsPdfToFile(
		ErrorsSnapshot errors, // removed 05/05/26  ALC_XSD_Errors errors,
        String filename,
        String orgAbbrev,
        String currentUser,
        String imageSmall,
        String destination,ServletContext servletContext) throws Exception {
// System.err.println("generateErrorsPdfToFile");
	// removed 04/06/26  MDC.put("BankName", orgAbbrev);
	// removed 04/06/26  MDC.put("UserName", currentUser);

  //  ByteArrayOutputStream baos = new ByteArrayOutputStream();
    Document document = new Document(PageSize.A4.rotate());

    try {
		/*
		 * FacesContext context = FacesContext.getCurrentInstance(); ExternalContext
		 * externalContext = context.getExternalContext(); ServletContext servletContext
		 * = (ServletContext) externalContext.getContext();
		 */
    	LOGGER.info("generateErrorsPdfToFile — {} errors", errors.getErrors().size()); // confirmera > 0
        
    	String pdfFileName = errors.getNewFilename().substring(0, errors.getNewFilename().lastIndexOf(".")) + "_IRREGULARITE.pdf";
        Path destinationPath = Paths.get(destination, pdfFileName);
        
        try (FileOutputStream fos = new FileOutputStream(destinationPath.toFile())) {
        	
        	PdfWriter writer = PdfWriter.getInstance(document, fos); //baos);
            URL im = servletContext.getResource("/resources/images/banq/" + imageSmall + ".png");
            writer.setPageEvent(new PdfEventHandler(servletContext, im));

            document.open();

         // Header info
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Upload ID: " + errors.getNumUpload()));
            document.add(new Paragraph("Declaration ID: " + errors.getIdDeclaration()));
           // removed  document.add(new Paragraph("Identified By: " + errors.getId()));
            document.add(new Paragraph("File Name: " + errors.getFilename()));
            document.add(new Paragraph("Uploaded By: " + errors.getUsername()));

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            document.add(new Paragraph("Uploaded At: " + errors.getTimeUpload().format(formatter)));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Liste des IRRÉGULARITÉS :"));
            document.add(new Paragraph(" "));

            Font cellTuteur = new Font(Font.HELVETICA, 12);
            Font cellBenef = new Font(Font.HELVETICA, 12, Font.BOLD);

            int x = 1;
            int previousPageNumber = writer.getPageNumber();
    //System.err.println("asunc pdf errors size: "+errors.getErrors().size());
            for (String alcError : errors.getErrors()) {
            //System.err.println("inside alc error boucle: "+alcError);
            	int currentPageNumber = writer.getCurrentPageNumber();
            if (currentPageNumber != previousPageNumber) {
            document.add(Chunk.NEWLINE);
            document.add(Chunk.NEWLINE);
            }
            previousPageNumber = currentPageNumber;

            Chunk boldChunk = new Chunk(x + "-: ", cellBenef);
            Chunk normalChunk = new Chunk(alcError, cellTuteur);

            Paragraph paragraph = new Paragraph();
            paragraph.add(boldChunk);
            paragraph.add(normalChunk);

            document.add(paragraph);
            document.add(new Paragraph(" "));
            x++;
            }

            document.close();

        	
        } catch (Exception e) {
            LOGGER.error("Asynch PDF Util Error streaming PDF IRREGULARITE file: " + e.getMessage(), e);
            throw e;
        }
    	
    	
    	
        // Copy only to filesystem
        // removed 02/06/26 String pdfFileName = errors.getNewFilename().substring(0, errors.getNewFilename().lastIndexOf(".")) + "_IRREGULARITE.pdf";
        //Path destinationPath = Paths.get(destination, pdfFileName);

		/*
		 * removed 02/06/26 
		 * 
		 * try (InputStream pdfInputStream = new
		 * ByteArrayInputStream(baos.toByteArray())) { Files.copy(pdfInputStream,
		 * destinationPath, StandardCopyOption.REPLACE_EXISTING);
		 * System.err.println("generateErrorsPdfToFile");
		 * LOGGER.info("Asynch PDF Errors copied to: {}", destinationPath); }catch
		 * (IOException e) {
		 * LOGGER.info("Asynch Error copying PDF Declaration IRREGULARITE file: " +
		 * e.getMessage(), e); }
		 */

    } finally {
    	// removed 04/06/26 MDC.clear();
    }
}

public static void downloadPdfFromFileSystem(String filePath, String fileName) {
    FacesContext context = FacesContext.getCurrentInstance();
    ExternalContext externalContext = context.getExternalContext();

    File file = new File(filePath);
    if (!file.exists()) {
    	LOGGER.error("Cannot stream PDF: File not found at " + filePath);
    	throw new IllegalStateException("PDF not found "); // at " + filePath);
    }

    try (InputStream fis = new FileInputStream(file);
         OutputStream out = externalContext.getResponseOutputStream()) {

        externalContext.responseReset();
        externalContext.setResponseContentType("application/pdf");
        externalContext.setResponseHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        externalContext.setResponseContentLength((int) file.length());

        byte[] buffer = new byte[1024];
        int len;
        while ((len = fis.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        out.flush();
        context.responseComplete();

    } catch (IOException e) {
        throw new IllegalStateException("Error streaming PDF from file system", e);
    }
}

public static void streamFileToResponse(String filePath, String fileName, ExternalContext externalContext) {
    File file = new File(filePath);
   // System.err.println("streamed called");
    if (!file.exists()) {
        LOGGER.error("Cannot stream PDF: File not found at " + filePath);
        throw new IllegalStateException("PDF not found "); // at " + filePath);
    }

    try {
        externalContext.responseReset();
        externalContext.setResponseContentType("application/pdf");
        externalContext.setResponseHeader("Expires", "0");
        externalContext.setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
        externalContext.setResponseHeader("Pragma", "public");
        // Always wrap filename in quotes to handle spaces safely
        externalContext.setResponseHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        externalContext.setResponseContentLength((int) file.length());

        // Stream the file in 8KB chunks (standard efficient size)
        try (InputStream is = new FileInputStream(file);
             OutputStream out = externalContext.getResponseOutputStream()) {
             
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        }
        
        FacesContext.getCurrentInstance().responseComplete();
        LOGGER.info("Successfully streamed PDF to client: " + fileName);

    } catch (Exception e) {
        if (e instanceof org.apache.catalina.connector.ClientAbortException) {
            LOGGER.info("Client aborted download while streaming PDF: " + fileName);
        } else {
            LOGGER.error("Error streaming PDF from file system", e);
            throw new RuntimeException("Error streaming PDF response", e);
        }
    }
}



}
