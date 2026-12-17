package dz.ba.portail.service;

import java.nio.file.Paths;
import java.text.DecimalFormatSymbols;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.ServletContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import dz.ba.portail.dto.ErrorsSnapshot;
import dz.ba.portail.model.ALC_XSD_Errors;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.repo.ALCXSDRepo;
import dz.ba.portail.util.PdfDeclarationUtil;

@Service
public class PdfGenerationService {
	private static final Logger LOGGER = LoggerFactory.getLogger(PdfGenerationService.class);
	private final ALCService aLCService ;
	private ALCXSDRepo alcXsdRepo;
	
	// all this declaration and get method added 26/04/26
	private final ConcurrentHashMap<Long, String> pdfDecStatus  = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<Long, String> pdfErrStatus  = new ConcurrentHashMap<>();
	/** Appelé par le poll depuis FileUploadController */
	public String getDecPdfStatus(Long declarationId) {
	    return pdfDecStatus.getOrDefault(declarationId, "NONE");
	}
	public String getErrPdfStatus(Long declarationId) {
	    return pdfErrStatus.getOrDefault(declarationId, "NONE");
	}
	public void clearPdfStatus(Long declarationId) {
	    pdfDecStatus.remove(declarationId);
	    pdfErrStatus.remove(declarationId);
	}
	public void clearDecPdfStatus(Long declarationId) {
	    pdfDecStatus.remove(declarationId);	   
	}
	public void clearErrPdfStatus(Long declarationId) {
	    pdfErrStatus.remove(declarationId);
	}
	
	
	public PdfGenerationService(ALCService aLCService,ALCXSDRepo alcXsdRepo) {
		super();
		this.aLCService = aLCService;
		this.alcXsdRepo=alcXsdRepo;
	}

	public void generateDeclarationPdf(Declaration declaration,
            DecimalFormatSymbols symbols,
            char decimalSeparator,
            String filename,
            String orgAbbrev,
            String currentUser,
            String imageSmall,
            String destination,
            String alcDecCopy) throws Exception {
		PdfDeclarationUtil.generateDeclarationPdf(
		declaration,
		symbols,
		decimalSeparator,
		filename,
		orgAbbrev,
		currentUser,
		imageSmall,
		destination,
		alcDecCopy
		);
		}

    public void generateErrorPdf(ALC_XSD_Errors errors,
                                 String symbols,
                                 String decimalSeparator,
                                 String filename,
                                 String orgAbbrev,
                                 String currentUser,
                                 String imageSmall,
                                 String destination,
                                 boolean showToUser,
                                 boolean copyToFs
                                 ) throws Exception{
        PdfDeclarationUtil.generateErrorsPdf(
                errors, symbols, decimalSeparator, filename,
                orgAbbrev, currentUser, imageSmall, destination,
                showToUser, copyToFs
        );
    }
    
    
    // === async wrapper ===
    public CompletableFuture<Void> generateDeclarationPdfToFileAsyncComptableFuture(
            Declaration declaration,
            DecimalFormatSymbols symbols,
            char decimalSeparator,
            String filename,
            String orgAbbrev,
            String currentUser,
            String imageSmall,
            String destination,ServletContext servletContext
    ) {
        return CompletableFuture.runAsync(() -> {
            try {
            	PdfDeclarationUtil.generateDeclarationPdfToFile(
                        declaration,
                        symbols,
                        decimalSeparator,
                        filename,
                        orgAbbrev,
                        currentUser,
                        imageSmall,
                        destination, servletContext
                );
            } catch (Exception e) {
                // central logging here
            	System.err.println("service generateDeclarationPdfToFileAsyncComptableFuture pdf error");
            	//e.printStackTrace();
                //LoggerFactory.getLogger(PdfGenerationService.class).error("Async Declaration PDF copy failed", e);
            }
        });
    }
    
    @Async("uploadExecutor") // Use your configured thread pool
    public void generateDeclarationPdfToFileAsync(
            Declaration declaration,
            DecimalFormatSymbols symbols,
            char decimalSeparator,
            String filename,
            String orgAbbrev,
            String currentUser,
            String imageSmall,
            String destination,
            ServletContext servletContext
    ) {
        
    	Long decId =null;
    	long start = System.currentTimeMillis();
    	try {
    		 decId = declaration.getId();
    		pdfDecStatus.put(decId, "PENDING"); 
    		//System.err.println("generateDeclarationPdfToFileAsync");
        	 LOGGER.info("Async Service Declaration PDF generation ...");
        	PdfDeclarationUtil.generateDeclarationPdfToFile(
                    declaration, symbols, decimalSeparator,
                    filename, orgAbbrev, currentUser, imageSmall,
                    destination, servletContext
            );
        	pdfDecStatus.put(decId, "DONE");    // ← AJOUTER
            LOGGER.info("Async Declaration PDF done for ID: {}", decId);
            long elapsed = System.currentTimeMillis() - start;
            if (elapsed > 60_000) { // warn if > 30 seconds
                LOGGER.warn("PDF generation slow: {}ms for declaration {}", elapsed, decId);
            }
        } catch (Exception e) {
            //LoggerFactory.getLogger(PdfGenerationService.class).error("Async Declaration PDF generation failed", e);
        	pdfDecStatus.put(decId, "ERROR"); 
        	LOGGER.info("Async Service Declaration PDF generation failed for : "+ e);
        	LOGGER.error("PDF generation failed for declaration {}, elapsed {}ms",
                    decId, System.currentTimeMillis() - start, e);
        	//LOGGER.info("Async Declaration PDF failed: " + e);
        	//System.err.println("service generateDeclarationPdfToFileAsync pdf ALC ");
        }
    }
    
    /**
     * Generate ALC Error PDF asynchronously
     */
    @Async("uploadExecutor")
    public void generateErrorsPdfToFileAsync(
          // removed 05/05/26 , save alc parent vide la list des erreur et ne jamais envoye une entite a Async Thread  ALC_XSD_Errors errors,
            ErrorsSnapshot snapshot,
            String filename,
            String orgAbbrev,
            String currentUser,
            String imageSmall,
            String destination,ServletContext servletContext
    ) {
    	Long decId=null;
    	try {
            
        	 decId = snapshot.getIdDeclaration(); // ou getId() pour l'ID de la declaration error
            pdfErrStatus.put(decId, "PENDING");
            LOGGER.info("Async Errors PDF — {} errors to render", snapshot.getErrors().size());
        	//System.err.println("PDF service generateErrorsPdfToFileAsync");
           
        	PdfDeclarationUtil.generateErrorsPdfToFile(
        			snapshot,
                    filename,
                    orgAbbrev,
                    currentUser,
                    imageSmall,
                    destination,servletContext
            );
        	pdfErrStatus.put(decId, "DONE");
        	LOGGER.info("Async Errors PDF done for idDeclaration: {}", decId);
        } catch (Exception e) {
            LOGGER.info("Async ALC Errors PDF generation failed: "+ e);
            pdfErrStatus.put(decId, "ERROR");
        	//System.err.println("service generateDeclarationPd ERROR fToFileAsync pdf ALC error");
        }
    }

    
    
    
    public String downloadDeclarationPdf(Long idD, String destination) {
        Declaration dec = aLCService.getDeclarationById(idD);
        LOGGER.info("Async Service download Declaration Pdf PDF for ID : "+idD);
        if (dec == null) {
            throw new IllegalStateException("Declaration not found with ID " + idD);
        }
        //String filePath = Paths.get(destination, dec.getNewFilename().replace(".xml", "_DEC.pdf")).toString();
        // PdfDeclarationUtil.downloadPdfFromFileSystem(filePath, dec.getNewFilename().replace(".xml", "_DEC.pdf"));
        return Paths.get(destination, dec.getNewFilename().replace(".xml", "_DEC.pdf")).toString();
    }

    public void downloadErrorsPdf(Long idDError, String destination) {
    	ALC_XSD_Errors alc_xsd_errors = alcXsdRepo.findById(idDError).orElse(null);
    	 LOGGER.info("Async Service download Irregularités PDF for ID : "+idDError);
        if (alc_xsd_errors == null) {
            throw new RuntimeException("Errors not found for declaration ERROR ID " + idDError);
        }
        String filePath = Paths.get(destination, alc_xsd_errors.getNewFilename().replace(".xml", "_IRREGULARITE.pdf")).toString();
        PdfDeclarationUtil.downloadPdfFromFileSystem(filePath, alc_xsd_errors.getNewFilename().replace(".xml", "_IRREGULARITE.pdf"));
    }
}
