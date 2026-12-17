package dz.ba.portail.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import dz.ba.portail.bean.SessionMB;
import dz.ba.portail.model.ALC_XSD_Errors;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.service.ALCService;
import dz.ba.portail.service.MailService;

public class UploadUtility {

	private static final Logger LOGGER = LoggerFactory.getLogger(UploadUtility.class);
	
	private void copyFileALC(
		    // Original parameters
		    String fileName, 
		    InputStream in, 
		    Long filesize, 
		    String fileType,
		    String tikaMedia, 
		    InputStream inTika, 
		    InputStream inALC,
		    
		    // File and path related parameters
		    String destination,
		    String destination_Secour,
		    String newFileName,
		    InputStream in2,
		    
		    // Session and user related parameters
		    SessionMB sessionMB,
		    String username,
		    String filename,
		    Long idDirectionOrdonnateur,
		    
		    // File and upload related objects
		     //                        ************       FuzzyFileSelected fuzzyFileSelected,
		    TableUpload tabUp1,
		    
		    // Progress and timing related parameters
		    int pro,
		    int progress,
		    LocalDateTime beginAt,
		    LocalDateTime endsAt,
		    LocalDateTime timeUp,
		    long idEnvoi,
		    
		    // Hash and validation parameters
		    String fileHash,
		    boolean check_benefID,
		    
		    // Configuration parameters
		    String alc_err_xsd_met,
		    String alc_xsd_activer_save,
		    String alc_err_gen,
		    String alc_On_business,
		    
		    // Service dependencies
		    ALCService aLCService,
		    // *************    FileUpService fileUpService,
		    //  **************  ALCXsdRepo alcXsdRepo,
		    MailService mailService,
		    
		    // Error handling object
		    ALC_XSD_Errors alcErrors,
		    
		    // Email configuration
		    String mail,
		    String email_address,
		    String email_address_to_1
		    
		    // API related (commented out in original)
		    // DeclarationRequest declarationRequest,
		    // DeclarationService declarationService,
		    // String api_chargement
		    
		) throws InterruptedException, Exception {
		    
		    // Logger should be passed as parameter or accessed statically
		   // Logger LOGGER = LoggerFactory.getLogger(UploadUtility.class);
		    
		 //   LOGGER.info("In Copy ALC Function upload full path ALC: " + destination + " for user: " + sessionMB.getCurrentUser());

		    // added 29/05/22
		    Path path = Paths.get(destination + newFileName);
		    //System.err.println("all: "+destination+newFileName);
		    if (java.nio.file.Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
		        //System.err.println("existe");
		        if (java.nio.file.Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
		            //System.err.println("regu");

		            String nam = null;

		            String withOutExtention = newFileName.substring(0, newFileName.lastIndexOf("."));
		            //System.err.println("last: "+withOutExtention);
		            String[] spli = withOutExtention.split("_");
		            //System.err.println("spli : "+spli.length);
		            switch (spli.length) {
		                case 4:
		                    //System.err.println("lenth 4");
		                    int num = Integer.valueOf(spli[3]) + 1;
		                    //System.err.println("new num: "+num);
		                    if (num < 10) {
		                        //System.err.println("<10");
		                        nam = "00" + num;
		                    } else if (num < 100) {
		                        //System.err.println("<100");
		                        nam = "0" + num;
		                    } else {
		                        //System.err.println("autre");
		                        nam = String.valueOf(num);
		                    }
		                    //System.err.println("nam last: "+nam);
		            //   *************************************************        newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "." + fuzzyFileSelected.getFilestype();
		                    break;

		                case 5:
		                    //System.err.println("lenth 5");
		                    int num1 = Integer.valueOf(spli[3]) + 1;
		                    //System.err.println("new num1: "+num1);
		                    if (num1 < 10) {
		                        //System.err.println("<10");
		                        nam = "00" + num1;
		                    } else if (num1 < 100) {
		                        //System.err.println("<100");
		                        nam = "0" + num1;
		                    } else {
		                        //System.err.println("autre");
		                        nam = String.valueOf(num1);
		                    }
		                    //System.err.println("nam last: "+nam);
		                  // *********************                       newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "_" + spli[4] + "." + fuzzyFileSelected.getFilestype();

		                    break;
		                default:
		                    break;
		            }

		            //System.err.println("new new : "+newFileName); 
		            //File targetFile = new File(this.tempPath, targetFileName);
		        }

		    } else {
		        //System.err.println("nexiste pas");
		    }

		    OutputStream out = new FileOutputStream(new File(destination + newFileName)); //fileName)); // ByteArrayOutputStream outStream = new ByteArrayOutputStream();  rem 21/02/24

		    int read = 0, buffOnce = 4096;
		    byte[] bytes = new byte[buffOnce];// [20480]; //[1024];
		    // InputStream in1=in; // byte[] buf= new byte[filesize.intValue()];
		    int siz = filesize.intValue(), i = 0, j = 0;
		    byte byteVal = filesize.byteValue();
		    BigDecimal ddb = new BigDecimal(filesize);
		    BigDecimal ddb4096 = new BigDecimal(buffOnce);
		    BigDecimal nbig = ddb.divide(ddb4096, 2, RoundingMode.HALF_UP);
		    int nbrJump = nbig.intValue();

		    BigDecimal nbig100 = nbig.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

		    BigDecimal jump1 = new BigDecimal(String.valueOf(nbig100.intValue()))
		            .multiply(new BigDecimal(String.valueOf(buffOnce)));
		    //System.err.println("jump1 : " + jump1);
		    int valReadFor1 = jump1.intValue();

		    pro = 1;
		    beginAt = LocalDateTime.now();
		    Long startTime = Instant.now().getEpochSecond();
		    Long startTimeMillS = Instant.now().toEpochMilli();
		    idEnvoi = 0;
		    String retDTDCheck = null;

		    // Rest of the method implementation remains the same...
		    // [The rest of your original method code goes here]
		}
	
	
	public static TableUpload updateFileALC(
	        String destination,
	        String destination_Secour,
	        String newFileName,
	        String fileName,
	        String fileType,
	        Long filesize,
	        InputStream in,
	        InputStream inTika,
	        String fuzzyFileSelectedFilestype,
	        String fuzzyFileSelectedControleType,
	        String fuzzyFileSelectedMediaType,
	        String org_abreviation,
	        String username,
	        String code_organisme,
	        Integer idfiles
	    ) throws Exception {
		
		
		MDC.put("BankName", org_abreviation);  // added 10/6/25
		MDC.put("UserName", username);
	        Path path = Paths.get(destination + newFileName);
	        if (Files.exists(path, LinkOption.NOFOLLOW_LINKS) && Files.isRegularFile(path)) {
	            String nam = null;
	            String withOutExtension = newFileName.substring(0, newFileName.lastIndexOf("."));
	            String[] spli = withOutExtension.split("_");
	            switch (spli.length) {
	                case 4:
	                    int num = Integer.parseInt(spli[3]) + 1;
	                    nam = (num < 10) ? "00" + num : (num < 100) ? "0" + num : String.valueOf(num);
	                    newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "." + fuzzyFileSelectedFilestype;
	                    break;
	                case 5:
	                    int num1 = Integer.parseInt(spli[3]) + 1;
	                    nam = (num1 < 10) ? "00" + num1 : (num1 < 100) ? "0" + num1 : String.valueOf(num1);
	                    newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "_" + spli[4] + "." + fuzzyFileSelectedFilestype;
	                    break;
	                default:
	                    break;
	            }
	        }

	        OutputStream out = new FileOutputStream(new File(destination + newFileName));
	        int read, buffOnce = 4096;
	        byte[] bytes = new byte[buffOnce];
	        int siz = filesize.intValue(), i = 0, j = 0;

	        BigDecimal ddb = new BigDecimal(filesize);
	        BigDecimal nbig = ddb.divide(new BigDecimal(buffOnce), 2, RoundingMode.HALF_UP);
	        BigDecimal nbig100 = nbig.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
	        int valReadFor1 = nbig100.multiply(new BigDecimal(buffOnce)).intValue();

	        int pro = 1;
	        LocalDateTime beginAt = LocalDateTime.now();
	        LocalDateTime timeUp = LocalDateTime.now();
	        
	       
	        Long startTime = Instant.now().getEpochSecond();
	        Long startTimeMillS = Instant.now().toEpochMilli();
	        
	        
	        if ("application/xml".equals(fuzzyFileSelectedMediaType)) {
	            switch (fuzzyFileSelectedControleType) {
	                case "schema":
	                    while ((read = in.read(bytes)) != -1) {
	                        out.write(bytes, 0, read);
	                    }
	                    break;
	                default:
	                    while ((read = in.read(bytes)) != -1) {
	                        out.write(bytes, 0, read);
	                    }
	                    break;
	            }
	        }

	        in.close();
	        out.flush();
	        out.close();

	        Long endTime = Instant.now().getEpochSecond();
	        Long endTimeMillS = Instant.now().toEpochMilli();

	        Long elapsedTime = endTime - startTime;
	        Long elapsedTimeMillS = endTimeMillS - startTimeMillS;

	        TableUpload tabUp1 = new TableUpload();
	        tabUp1.setDateUpload(LocalDate.now());
	        tabUp1.setDescription("Téléverser avec succès");
	        tabUp1.setFilename(fileName);
	        tabUp1.setNewFilename(newFileName);
	        tabUp1.setFiletype(fileType);
	        tabUp1.setTimeUpload(timeUp);
	        tabUp1.setUsername(username);
	        tabUp1.setBeginAt(beginAt);
	        tabUp1.setEndsAt(LocalDateTime.now());
	        tabUp1.setEtatUpload("blue");
	        tabUp1.setColor("blue");
	        tabUp1.setBank(code_organisme);
	        tabUp1.setImage("b");
	        tabUp1.setElapsedMillS(elapsedTimeMillS);
	        tabUp1.setElapsedSecond(elapsedTime);
	        tabUp1.setEnvoi(idfiles); 
	        
	        
	        LOGGER.info("Upload Utility completed for file {}", newFileName);

	        return tabUp1;
	    }
	
	public static TableUpload uploadMismatchPdf(
	        String destination,
	        String destinationSecour,
	        String fileName,
	        Long fileSize,
	        InputStream in,
	        String orgAbreviation,
	        String username,
	        String codeOrganisme,
	        Integer idFiles,String newFileName
	) throws Exception {
		System.err.println("inside Upload mismatch");
	    MDC.put("BankName", orgAbreviation);
	    MDC.put("UserName", username);

	    // Always add timestamp to avoid overwrite
	    //String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
	    //String newFileName1 = fileName1.replace(".pdf", "") + "_MISMATCH_" + timestamp + ".pdf";
	    System.err.println("newfile name: "+newFileName);
	    Path dest = Paths.get(destination, newFileName);
System.err.println("dest: "+dest);
	    try (OutputStream out = new FileOutputStream(dest.toFile())) {
	        byte[] buffer = new byte[4096];
	        int read;
	        while ((read = in.read(buffer)) != -1) {
	            out.write(buffer, 0, read);
	        }
	    }
	    in.close();

	    TableUpload tabUp = new TableUpload();
	    tabUp.setDateUpload(LocalDate.now());
	    tabUp.setDescription("Mismatch justificatif PDF téléversé avec succès");
	    tabUp.setFilename(fileName);
	    tabUp.setNewFilename(newFileName);
	    tabUp.setFiletype("application/pdf");
	    tabUp.setUsername(username);
	    tabUp.setEtatUpload("blue");
	    tabUp.setColor("blue");
	    tabUp.setBank(codeOrganisme);
	    tabUp.setEnvoi(idFiles);
	    System.err.println("end upload mismatch");
	    LOGGER.info("Upload Justificatif PDF completed for {}", newFileName);

	    return tabUp;
	}

	public static String buildMismatchFileName(String fuzzyFileSelectedFilestype, String destination, String  originalFileName) {
	    // Extension + validation
	    String ext = FilenameUtils.getExtension(originalFileName).toLowerCase();
	    if (!ext.equals("pdf") && !ext.equals("png")) {
	    	LOGGER.info("Only PDF or PNG files are allowed");
	    	throw new IllegalArgumentException("Only PDF or PNG files are allowed");
	    	
	    }

	    // Base name
	    String baseName = FilenameUtils.getBaseName(fuzzyFileSelectedFilestype);

	 // Remove the last numeric suffix (_001)
	    String prefix = baseName.replaceAll("(_\\d+)$", "");
	    // -> ALU_005_24082025

	    // Start with "_Justificatif_001"
	    Path dir = Paths.get(destination);
	    int counter = 1;
	    String newFileName;
	    do {
	        newFileName = String.format("%s_Justificatif_%03d.%s", prefix, counter, ext);
	        counter++;
	    } while (Files.exists(dir.resolve(newFileName), LinkOption.NOFOLLOW_LINKS));
	    
	    return newFileName;
	    
	    // Ajout de "_MISMATCH"
		/*
		 * String newFileName = baseName + "_MISMATCH." + ext;
		 * 
		 * 
		 * // Vérifie si un fichier existe déjà → applique l'incrément comme dans ta
		 * logique XML Path path = Paths.get(destination + newFileName); if
		 * (Files.exists(path, LinkOption.NOFOLLOW_LINKS) && Files.isRegularFile(path))
		 * { String nam = null; String withOutExtension = newFileName.substring(0,
		 * newFileName.lastIndexOf(".")); String[] spli = withOutExtension.split("_");
		 * switch (spli.length) { case 4: int num = Integer.parseInt(spli[3]) + 1; nam =
		 * (num < 10) ? "00" + num : (num < 100) ? "0" + num : String.valueOf(num);
		 * newFileName = spli[0] + "_" + spli[1] + "_" + spli[2] + "_" + nam + "." +
		 * fuzzyFileSelectedFilestype; break; case 5: int num1 =
		 * Integer.parseInt(spli[3]) + 1; nam = (num1 < 10) ? "00" + num1 : (num1 < 100)
		 * ? "0" + num1 : String.valueOf(num1); newFileName = spli[0] + "_" + spli[1] +
		 * "_" + spli[2] + "_" + nam + "_" + spli[4] + "." + fuzzyFileSelectedFilestype;
		 * break; default: break; } }
		 * 
		 * return newFileName;
		 */
	}
	
	public static String resolveDestination(String pathInDest, String pathAll, dz.ba.portail.model.Files fuzzyFileSelected) {
	    String destination;
	    String destination_Secour = null;

	    switch (pathInDest) {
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
	            if (pathInDest.contains(";")) {
	                String[] destt = pathInDest.split(";");
	                if (destt.length == 2) {
	                    destination = pathAll + "IN/";
	                    destination_Secour = pathAll + fuzzyFileSelected.getIdDirection().getIddirection() + "/";
	                } else {
	                    destination = pathAll;
	                }
	            } else {
	                destination = pathAll;
	            }
	            break;
	    }

	    // Override if specific path is defined
	    if (fuzzyFileSelected.getPathEnvoi() != null) {
	        destination = fuzzyFileSelected.getPathEnvoi();
	    }

	    return destination;
	}

	
	/*
	 * public void handleSinglePdfUpload(FileUploadEvent event) { this.singlePdf =
	 * event.getFile(); LOGGER.info("Uploaded global mismatch document: {}",
	 * singlePdf.getFileName());
	 * 
	 * try { String timestamp = java.time.LocalDateTime.now()
	 * .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
	 * 
	 * String originalName = singlePdf.getFileName(); String extension =
	 * originalName.contains(".") ?
	 * originalName.substring(originalName.lastIndexOf(".")) : ".pdf";
	 * 
	 * String pdfFileName = "MISMATCH_DOCS_" + timestamp + extension;
	 * 
	 * Path dest = Paths.get(destination, pdfFileName); try (InputStream
	 * pdfInputStream = singlePdf.getInputStream()) { Files.copy(pdfInputStream,
	 * dest, StandardCopyOption.REPLACE_EXISTING);
	 * LOGGER.info("PDF successfully copied to: {}", dest); } } catch (Exception e)
	 * { LOGGER.error("Error saving mismatch PDF", e); } }
	 */

}
