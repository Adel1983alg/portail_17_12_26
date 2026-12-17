package dz.ba.portail.service;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
//import javax.transaction.Transactional;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;

import org.hibernate.TransientPropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import dz.ba.portail.dto.BeneficiaireComparisonDTO;
import dz.ba.portail.dto.BeneficiaireProjection;
import dz.ba.portail.model.Agence;
import dz.ba.portail.model.AgenceBanque;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.CacheKey;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.DeclarationUpdate;
import dz.ba.portail.model.Detail;
import dz.ba.portail.model.Entete;
import dz.ba.portail.model.Monnaie;
import dz.ba.portail.model.MoyenTransport;
import dz.ba.portail.model.Pay;
import dz.ba.portail.model.PosteFrontiere;
import dz.ba.portail.model.Tuteur;
import dz.ba.portail.model.ValidationRule;
import dz.ba.portail.model.ValidationRuleEntity;
import dz.ba.portail.repo.AgenceRepo;
import dz.ba.portail.repo.DeclarationRepository;
import dz.ba.portail.repo.DeclarationUpdateRepo;
import dz.ba.portail.repo.MoyenTransportRepository;
import dz.ba.portail.repo.PosteFrontiereRepository;
import dz.ba.portail.repo.TuteurRepo;
import dz.ba.portail.util.BeneficiaireMatchResult;
import dz.ba.portail.util.BeneficiaryValidationResult;
import dz.ba.portail.util.UpdateValidationResult;

@Service
//@SessionScope
// removed 05/05/26 @Transactional // removed 21/04/26 (readOnly = true)  // added 29/03/26
public class ALCService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ALCService.class);

	private final DeclarationRepository declarationRepository;
	private final TuteurRepo tuteurRepo;
	private final AgenceRepo agenceRepo;
	private BeneficiaireService beneficiaireService;

	private ValidationRuleService validationRuleService;
	private ValidationService validationService;

	private MoyenTransportRepository moyenTransportRepository;
	private PosteFrontiereRepository posteFrontiereRepository;
	private PayService payService;
	private MonService monService;
	private AgenceBanqueService agenceBanqueService;
	private DeclarationUpdateRepo declarationUpdateRepo;
	
	//@Autowired
	private ReferentialCache referentialCache;

	// @Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Autowired
	ReferentialCacheLoader referentialCacheLoader;

	private ObjectMapper objectMapper = new ObjectMapper();
	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	
	// Add these instance variables
    private volatile int totalBeneficiairesProgress = 0;
    private volatile int processedBeneficiaires = 0;
    private volatile int progressPercentage = 0;
    private volatile String currentStatus = "";
    private volatile boolean isProcessing = false;
    private final ConcurrentMap<Long, ProgressInfo> progressMap = new ConcurrentHashMap<>();
    public static class ProgressInfo {
    	private final int total;
        //volatile int processed;        volatile int percentage;        volatile String status;        
    	private final AtomicInteger processed = new AtomicInteger(0);
    	private final AtomicInteger percentage = new AtomicInteger(0);
    	private final AtomicReference<String> status = new AtomicReference<>("beneficiary ...");
    	private final AtomicBoolean processing = new AtomicBoolean(false);
		/*
		 * ProgressInfo(int total, int processed, String status) { this.total = total;
		 * this.processed = processed; this.percentage = 0; this.status = status; }
		 */
        ProgressInfo(int total) {
            this.total = total;
        }
        
        public int getTotal() { return total; }
        public AtomicInteger getProcessed() { return processed; }
        public AtomicInteger getPercentage() { return percentage; }
        public AtomicReference<String> getStatus() { return status; }

        public void setProcessing(boolean val) { processing.set(val); }
        public boolean isProcessing() { return processing.get(); }
    }

	// Constructor Injection
	public ALCService(DeclarationRepository declarationRepository, TuteurRepo tuteurRepo, AgenceRepo agenceRepo,
			BeneficiaireService beneficiaireService, ValidationRuleService validationRuleService,
			ValidationService validationService, MoyenTransportRepository moyenTransportRepository,
			PosteFrontiereRepository posteFrontiereRepository, PayService payService, JdbcTemplate jdbcTemplate,
			MonService monService, AgenceBanqueService agenceBanqueService,
			DeclarationUpdateRepo declarationUpdateRepo , ReferentialCache referentialCache) {
		this.declarationRepository = declarationRepository;
		this.tuteurRepo = tuteurRepo;
		this.agenceRepo = agenceRepo;
		this.beneficiaireService = beneficiaireService;
		this.validationRuleService = validationRuleService;
		this.validationService = validationService;
		this.moyenTransportRepository = moyenTransportRepository;
		this.posteFrontiereRepository = posteFrontiereRepository;
		this.payService = payService;
		this.jdbcTemplate = jdbcTemplate;
		this.monService = monService;
		this.agenceBanqueService = agenceBanqueService;
		this.declarationUpdateRepo = declarationUpdateRepo; this.referentialCache=referentialCache;

	}

	@Transactional(readOnly = true)  // added 21/04/26 
	public Optional<Tuteur> findTuteurByNin(String nin) {
		return Optional.ofNullable(tuteurRepo.findByNinTuteur(nin));
	}

	 @Transactional(readOnly = true)  // added 29/03/26 
	public List<Beneficiaire> getBeneficiairesByDeclarationId(Long declarationId) {
		if (declarationId == null) {
			throw new IllegalArgumentException("Declaration ID cannot be null.");
		}
		return beneficiaireService.getBeneficiairesByDeclarationId(declarationId);
	}
	
	 @Transactional(readOnly = true)  // added 29/03/26 
	public List<Beneficiaire> searchByCodeOrgAndAttributes(Beneficiaire xmlB, String codeOrg) {
        return beneficiaireService.searchByCodeOrgAndAttributes(codeOrg, xmlB.getNinBeneficiaire(), xmlB.getNumeroPassport(), xmlB.getNomBeneficiaire(),xmlB.getPrenomBeneficiaire(),xmlB.getDateNaissanceBeneficiaire()
        );
    }
	
	 @Transactional(readOnly = true)  //added 26/03/26
	public Declaration getDeclarationById(Long id) {
		//return declarationRepository.findByIdWithDetails(id);// removed 26/04/26 findById(id).orElse(null);
		  // removed 30/04/26 return declarationRepository.findById(id).orElse(null);
		 Declaration d = declarationRepository.findById(id).orElse(null);
		    if (d == null) return null;
		    for (Detail det : d.getDetail()) {
		        for (Agence ag : det.getAgences()) {
		            ag.getBeneficiaires().size();
		        }
		    }
		    return d;
	}	 
	 @Transactional
	public Declaration saveDeclaration(Declaration d) {
		// removed 9/9/25 return declarationRepository.saveAndFlush(d);
		Declaration dec = declarationRepository.save(d);
	    // ensure DB consistency and catch constraint violations right now
	    // removed 10/9/25 declarationRepository.flush();
	    return dec;
	}
	 @Transactional
	public Declaration saveDeclarationWithoutFlush(Declaration d) {
		return declarationRepository.save(d);
	}

	 @Transactional
	public Beneficiaire saveBenef(Beneficiaire benef) {
		return beneficiaireService.saveBenf(benef);
	}
	 @Transactional
	public DeclarationUpdate saveDeclarationUpdate(DeclarationUpdate d) {
		return declarationUpdateRepo.save(d);
	}
	
	 @Transactional(readOnly = true) // added 26/03/26
	public DeclarationUpdate findDeclarationUpdate(Long dUP, Long iDBenef) {
		return declarationUpdateRepo.findTopByDeclarationIdAndIdBenefOrderByDateTimeUpdateDesc(dUP, iDBenef);
	}

	/*
	 * removed 2/7/25 public Agence findAgenceByCode(String codeAgence) { return
	 * agenceRepo.findByCodeAgence(codeAgence); }
	 */
	 
	 @Transactional(readOnly = true) // added 26/03/26
	public AgenceBanque findAgenceBankByID(String codeAgence) {

		return agenceBanqueService.findAgenceBankByCode(codeAgence);
	}

	 @Transactional(readOnly = true) // added 26/03/26
	public DeclarationUpdate findDeclarationUpdateById(Long idDecUP) {
		// TODO Auto-generated method stub
		return declarationUpdateRepo.getOne(idDecUP);
	}

	 @Transactional
	public Agence saveAgence(Agence a) {
		return agenceRepo.save(a);
	}
	
	@Transactional(readOnly = true) // added 26/03/26
	public List<ValidationRuleEntity> getValidationRulesUpdate(){
		
		return validationRuleService.getUpdateValidationRules();
	}
	
	@Transactional(readOnly = true)
	public boolean isFileHashExists(String fileHash) {
	    return declarationRepository.existsByHashCode(fileHash);
	}
	
	

	/*
	 * public void startProgress(Long uploadId, int total) {
	 * progressMap.put(uploadId, new ProgressInfo(total, 0, "Initialisation")); }
	 */
	/*
	 * public void updateProgress(Long uploadId, int processed, String status) {
	 * ProgressInfo info = progressMap.get(uploadId); if (info != null) {
	 * info.processed = processed; info.status = status; info.percentage = (int)
	 * ((processed * 100.0) / info.total); } }
	 */
	
	// Ajoutez cette méthode dans ALCService.java
    public void initProgress(Long uploadId) {
        ProgressInfo info = new ProgressInfo(0);
        info.setProcessing(true); // Bloque le poll dans l'état "en cours"
        info.getStatus().set("Initialisation et lecture du fichier XML...");
        progressMap.put(uploadId, info);
        LOGGER.info("Progression initialisée en base pour l'upload {}", uploadId);
    }
	public ProgressInfo getProgress(Long uploadId) {
		return progressMap.get(uploadId); // null = pas encore démarré → le poll attend , getOrDefault(uploadId, new ProgressInfo(0)); //return progressMap.getOrDefault(uploadId, new ProgressInfo(0,0,""));
    }

    public void finishProgress(Long uploadId) {
        
        ProgressInfo info = progressMap.get(uploadId);
        if (info != null) {
           /// info.setProcessing(false);
           // progressMap.remove(uploadId);
        	// Ensure the progress is fully updated to 100%
            info.processed.set(info.getTotal());
            info.percentage.set(100);
            info.status.set("Completed successfully (" + info.getTotal() + " beneficiaires processed)");
            
            // Mark as finished, but DO NOT remove immediately
            info.setProcessing(false);
            //System.err.println(" finishProgress Progress finished for upload");
            LOGGER.info("Progress finished for upload {} ({} beneficiaires)", uploadId, info.getTotal());
        
        }
    }
    public void clearProgress(Long uploadId) {
        progressMap.remove(uploadId);
        LOGGER.info("Progress cleared for upload {}", uploadId);
    }

    
    public void startProgress(Long uploadId, int totalBeneficiaires) {
        ProgressInfo info = new ProgressInfo(totalBeneficiaires);
        
        info.setProcessing(true);
        info.status.set("Found " + totalBeneficiaires + " beneficiaires to process");
        progressMap.put(uploadId, info);
    }
    public void updateProgress(Long uploadId) {
        //System.err.println("ALC update process");
    	ProgressInfo info = progressMap.get(uploadId);
        if (info == null) return;

        int processed = info.processed.incrementAndGet();  // increment safely
        //System.err.println("update processed: "+processed+", total: "+info.total);
        int percent = (int) ((processed * 100.0) / info.total);
        //System.err.println("update percent: "+percent);
        info.percentage.set(percent);
        //System.err.println("update status: "+info.status.get());
        info.status.set("Processing beneficiaire " + processed + " of " + info.total);

        if (processed % 100 == 0 || processed == info.total) {
            LOGGER.info("Progress: {}% ({}/{})", percent, processed, info.total);
        }
    }

	public Declaration parseAndSaveXml(InputStream xmlFile,Long numUpload,List<String> businessErrors, String codeOrg,List<String> lowErrors,
    		String check_benefID, String id_organisme,String fileHash,String userName, String org_abreviation,String codeFile,String normalizeCode,String alc_start_date,String useBenefSearchMode) throws Exception {
    	 //Declaration dec = null;
		Instant startD = Instant.now();	
		// removed 04/06/26 MDC.put("BankName", org_abreviation);  // added 10/6/25
		// removed 04/06/26 MDC.put("UserName", userName);
    	try {	
				//System.err.println("in alc service parse methode code org: "+codeOrg+" id organi: "+id_organisme+" Org abreviation: "+org_abreviation);
    		// Reset progress at start
            resetProgress();
            
            isProcessing = true;
            currentStatus = "Initializing NON...";
				JAXBContext context = JAXBContext.newInstance(Declaration.class);
		        Unmarshaller unmarshaller = context.createUnmarshaller();
		
		        // Unmarshal the XML file to Java objects
		        Declaration declaration = (Declaration) unmarshaller.unmarshal(xmlFile);
		        //System.err.println("in alc unmarchal: "+declaration.getCodeDeclaration());
		        declaration.setNumUpload(numUpload);
		        declaration.setCodeBank(codeOrg);
		        declaration.setHashCode(fileHash);
		        declaration.setVersion(1);
		        declaration.setUsername(userName);
		     // Calculate total beneficiaires first
		        int totalBenef = calculateTotalBeneficiaires(declaration); //calculateTotalBeneficiaires(declaration);
	                    //  removed 22/05/25 System.err.println("total benef progress: "+totalBenef+" , for id up: "+numUpload);
	            if (numUpload!=null) {
	            	startProgress(numUpload, totalBenef);
	            	// removed 26/04/26 car le calcule aura un benef+1 updateProgress(numUpload);
	            }
	            
	        //  removed 22/05/25 System.err.println("total benef before set relation: "+totalBenef);
		        LOGGER.info("Before setRelationShips");
		        Instant endD = Instant.now();
		 	   Duration elapsedD = Duration.between(startD, endD);   long totalSecondsD = elapsedD.getSeconds();   long minutesD = totalSecondsD / 60;  long secondsPartD = totalSecondsD % 60;   long millisD = elapsedD.toMillis();  
		 	   LOGGER.info("Parse XML Processing took {} min {} sec ({} ms)", minutesD, secondsPartD, millisD);
		        // Use helper methods to set relationships
		 	  Instant startR = Instant.now();	
		        setRelationships(declaration,businessErrors,codeOrg,lowErrors,check_benefID,id_organisme,numUpload,org_abreviation,userName,normalizeCode,totalBenef,alc_start_date,useBenefSearchMode);
		       // System.err.println("after set relation: "+declaration.getDetail().size());
		        // Save the parsed data to the database
		        Instant endR = Instant.now();
			 	   Duration elapsed = Duration.between(startR, endR);   long totalSeconds = elapsed.getSeconds();   long minutes = totalSeconds / 60;  long secondsPart = totalSeconds % 60;   long millis = elapsed.toMillis();  
			 	   LOGGER.info("SetRelationships Processing took {} min {} sec ({} ms)", minutes, secondsPart, millis);
		       
		    //  removed declaration.repo.save here  16:30  		declarationRepository.save(declaration);
			 	  Instant startFinalize = Instant.now();   
		        finalizeDeclarationStatus(declaration);
		        Instant endFinalize = Instant.now();
			 	   Duration elapsedFinalize = Duration.between(startFinalize, endFinalize);   long totalSecondsFinalize = elapsedFinalize.getSeconds();   long minutesFinalize = totalSecondsFinalize / 60;  long secondsPartFinalize = totalSecondsFinalize % 60;   long millisFinalize = elapsedFinalize.toMillis();  
			 	//  removed 22/05/25  LOGGER.info("SetRelationships Processing took {} min {} sec ({} ms)", minutesFinalize, secondsPartFinalize, millisFinalize);
			 	   
			 	  isProcessing = false;
		            currentStatus = "Complete";
		            progressPercentage = 100;
		            if (numUpload!=null) {
		            // removed 23/04/26 finishProgress(numUpload);
		            }
		        LOGGER.info("After setRelationShips and finalizeDeclarationStatus ()");
		        
		       		return   declaration;// 17 :00 declarationRepository.save(declaration);  //  added declaration.repo.save here  16:30  declaration;
				
				
    	} catch (TransientPropertyValueException e) {
    		LOGGER.info("Transient property value issue: " + e.getMessage()); 
    	    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Transient Property Error", "A transient property was not saved."));
    	    throw new Exception("Failed to parse and save XML transient", e);
    	} catch (DataIntegrityViolationException e) {
    	       
    	        LOGGER.info("Data integrity violation: " + e.getMessage());
    	        //e.printStackTrace();
    	        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Database Error", "Data integrity error occurred."));
    	        throw new Exception("Failed to parse and save XM dataintegriyL", e);
    	    } catch (ConstraintViolationException e) {
    	        
    	        LOGGER.info("Constraint violation: " + e.getMessage());
    	        //e.printStackTrace();
    	        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Constraint Error", "A constraint violation occurred."));
    	        throw new Exception("Failed to parse and save XML constraint violat", e);
    	
    	 } catch (Exception  e) {
    	        // Log the exception
    	           LOGGER.info("ALC SERVICE EXCEPTION while parsing and saving XML: " + e);
    	        e.printStackTrace();

    	        // Rethrow the exception to propagate it
    	        throw new Exception("ALC SERVICE Failed to parse and save XML", e);
    	    }
		//Declaration declaration;
		//return dec;
		
    
    
    }
	
	private void resetProgress() {
        totalBeneficiairesProgress = 0;
        processedBeneficiaires = 0;
        progressPercentage = 0;
        currentStatus = "";
        isProcessing = false;
    }

	private int calculateTotalBeneficiaires(Declaration declaration) {
        totalBeneficiairesProgress = 0;
        int total = 0;
        if (declaration.getDetail() != null) {
            for (Detail detail : declaration.getDetail()) {
                if (detail.getAgences() != null) {
                    for (Agence agence : detail.getAgences()) {
                        if (agence.getBeneficiaires() != null) {
                        	total += agence.getBeneficiaires().size();//  totalBeneficiairesProgress += agence.getBeneficiaires().size();
                        }
                    }
                }
            }
        }
        currentStatus = "Found " + totalBeneficiairesProgress + " beneficiaires to process";
        return total;
    }

	private void setRelationships(Declaration declaration, List<String> businessErrors,String codeOrg,List<String> lowErrors,String check_benefID,String id_organisme,Long numUpload,
    		                     String org_abreviation, String userName,String normalizeCode,int totalBenef,String alc_start_date,String useBenefSearchMode) {
        LOGGER.info("Inside setRelationships of the declaration");
        isProcessing=true;
    	// Validate <Entete> structure before processing data
        LOGGER.info("total benef progres: "+totalBeneficiairesProgress);
           // System.err.println("total benef progres: "+totalBeneficiairesProgress);
         // Cache local des tuteurs déjà résolus pendant ce traitement (NIN → entité Tuteur)  // added 12/03/2026
            
            // Evite les double-INSERTs pour le même tuteur lorsqu'il est référencé par plusieurs mineurs
            // dans le même fichier XML → corrige ORA-02049 (lock timeout sur transaction distribuée)
            Map<String, Tuteur> tuteurCache = new HashMap<>();
        //  removed 22/05/25 LOGGER.info("Validating <Entete> structure");
        Instant startD = Instant.now();	
    	validateEntete(declaration.getEntete(), businessErrors,codeOrg,lowErrors,declaration);
    	LocalDate decDateArreter=null;
    	if(declaration.getEntete()!=null ) {
    		Entete e=declaration.getEntete();
    		if(e.getDateArrete()!=null) {
    			decDateArreter=e.getDateArrete();
    		}
    		
    	}
    	LOGGER.info("Declaration DateArrete: {}", decDateArreter);
    	// Validate <Details> structure before processing data
    //  removed 22/05/25 LOGGER.info("Validating <Details> structure");
       String retD= validateDetails(declaration.getDetail(), businessErrors);
       if(retD.equalsIgnoreCase("x")) {
    	// removed 25/6/25    declaration.setStatusDeclaration("n"); 	   declaration.setStatusDecDescription("Validation of details failed");   declaration.setColor("red");
    	   declaration.setFieldColor("Detail", "red");
       	   addStatusDec(declaration, "METIER");
           declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "detail"));    
           declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
    	   LOGGER.info("Validation of details failed. Setting status to 'METIER'");
       }else {
	       // removed 25/6/25 declaration.setStatusDeclaration("o");   declaration.setStatusDecDescription("");  declaration.setColor("blue");
    	//  removed 22/05/25 LOGGER.info("Validation of details successful. Setting status to 'OK'");
       }
    	validationRuleService.loadValidationRules();
    	LOGGER.info("Validation rules loaded successfully");
    	List<Pay> liPays = referentialCache.get(CacheKey.PAYS);
    	List<Monnaie> liMonn = referentialCache.get(CacheKey.MONNAIE);
    // remoived 29/03/26 	List<Pay>liPays = payService.getAllPays();
    	
    	LOGGER.info("Fetched {} Pays entries", liPays.size());
    	Map<String, String> mapPays = new HashMap<String, String>();
    	mapPays = liPays.stream().collect(Collectors.toMap(Pay::getIso_numerique, Pay::getPays));
    	//mapPays = liPays.stream().collect(Collectors.toMap( Pay::getIso_numerique, Pay::getPays,    (existing, replacement) -> existing )); // Keep the first one found
    	LOGGER.info("Fetched and mapped {} Pays entries", mapPays.size());
    // removed 29/03/26 	List<Monnaie>liMonn = monService.getAllMonnaie();
		List<String>liCodeMon = liMonn.stream().map(Monnaie::getCode).collect(Collectors.toList());
		LOGGER.info("Fetched and mapped {} Monnaie entries", liCodeMon.size());
		// Fetch rule for monIN
		List<ValidationRuleEntity> rulesMonIN = validationRuleService.getRulesForField("monIN");

		if (!rulesMonIN.isEmpty()) {
		    for (ValidationRuleEntity rule : rulesMonIN) {
		        JsonNode ruleJson = parseJson(rule.getValidationRule());
		        if (ruleJson == null) continue;

		        if (ruleJson.has("monIN") && ruleJson.get("monIN").isArray()) {
		            List<String> monInList = new ArrayList<>();
		            for (JsonNode codeNode : ruleJson.get("monIN")) {
		                monInList.add(codeNode.asText());
		            }

		            //  KEEP only allowed codes: retainAll
		            liCodeMon.retainAll(monInList);
		        }
		    }
		}
LOGGER.info("Filtered liCodeMon: " + liCodeMon);
		//System.out.println("Filtered liCodeMon: " + liCodeMon);
    // removed 8/4/25	Map<String, String> mapPosteFront = new HashMap<String, String>(); 
    //	Map<String, String> mapMoyenTrans = new HashMap<String, String>();
		
	//  Fetch active Cotation rules
		BigDecimal  coursVenteEUR= BigDecimal.ZERO;
		LocalDate today = LocalDate.now();
        List<ValidationRuleEntity> rulesCotation = validationRuleService.getRulesForField("Cotation"); 
        Map<String, BigDecimal> coursMap= new HashMap<>();
        if (!rulesCotation.isEmpty()) { 
            for (ValidationRuleEntity rule : rulesCotation) {
                JsonNode ruleJson = parseJson(rule.getValidationRule());
                if (decDateArreter != null && !decDateArreter.isEqual(today)) {
                    LOGGER.info("DateArrete is NOT today → using cotationByReferenceDate");
                  // removed 20/04/26   coursVenteEUR = getCoursVenteEURByReferenceDateFromDB(ruleJson, decDateArreter,"EUR");
                   // coursMap =  getCoursByDateForMonnaies(ruleJson, decDateArreter, liCodeMon);
                    coursMap = getCoursForMonnaiesTemplate(
                            ruleJson,
                            decDateArreter,
                            liCodeMon,
                            false
                    );
                } else {
                    LOGGER.info("DateArrete IS today → using cotation (SYSDATE)");
                    
                    // coursVenteEUR = getCoursVenteEURFromDB(ruleJson);
                    
                    LOGGER.info("DateArrete == today → bulk today");

                    coursMap = getCoursForMonnaiesTemplate(
                            ruleJson,
                            null,
                            liCodeMon,
                            true
                    );
                }
                LOGGER.info("Cours Vente EURO: {}", coursVenteEUR);
                
                //coursMap =  getCoursByDateForMonnaies(ruleJson, decDateArreter, liCodeMon);
            }
        }
        
      
         coursVenteEUR = coursMap.getOrDefault("EUR", BigDecimal.ZERO);
     //  removed 22/05/25System.err.println("cour mapo for monnai before: "+coursMap.size());
    	BigDecimal totalContreValeur = BigDecimal.ZERO;
    	Map<String, BigDecimal> montantByMonnaie = new HashMap<>();
    	Map<String, Integer> beneficiairesByAgence = new HashMap<>();
    	
    	
    	//Set<Long> existingIdsSet = new HashSet<>();
    	// Step 1: Initialize the map before the if block
    	//  removed 17/8/25 Map<String, Beneficiaire> existingBeneficiaireMap = Collections.emptyMap();//new HashMap<>();
    
    	// removed 11/06/26 Map<String, List<Beneficiaire>> existingBeneficiaireMap = Collections.emptyMap(); 
    	// removed 11/06/26 Map<String, List<Beneficiaire>> existingBeneficiaireMapByPassport = Collections.emptyMap();
    	
    	// removed 11/06/26 Map<String, List<BeneficiaireComparisonDTO>> existingBeneficiaireMap = Collections.emptyMap(); 
    	// removed 11/06/26 Map<String, List<BeneficiaireComparisonDTO>> existingBeneficiaireMapByPassport = Collections.emptyMap(); 
    	
    	Map<String, List<BeneficiaireProjection>> existingBeneficiaireMap = Collections.emptyMap(); 
    	Map<String, List<BeneficiaireProjection>> existingBeneficiaireMapByPassport = Collections.emptyMap(); 
    	
    	Set<String> ninList = new HashSet<>();
    	Set<String> passeportList = new HashSet<>();
    	
    	// all the line after are addedd 14/08/25 
    	List<String> compareFields = new ArrayList<>();   // Track differences
       // List<String> differences = new ArrayList<>();
        String dbCompareLevel=null;
        
     // ── Called ONCE before the beneficiaire loop ──────────────────────────────
     // removed 01/07/26 LocalDate[] period1       = computeAllocationPeriod(alc_start_date);
     // removed 01/07/26 LocalDate   startALC1        = period1[0];   // e.g. 2025-07-20
     // removed 01/07/26 LocalDate   exclusiveEnd1 = period1[1];   // e.g. 2026-07-20
        // System.err.println("period1: "+period1.toString());         System.err.println("start ALC 1: "+startALC1);         System.err.println("exclusivee end 1: "+exclusiveEnd1);
     // Computed ONCE — the cycle year we are currently in based on today
     // e.g. today = June 2026 → expectedYear = 2025 (before 2026-07-20)
//           today = August 2026 → expectedYear = 2026 (after 2026-07-20)
     // removed 01/07/26 int expectedYear1 = computeAllocationPeriod(alc_start_date)[0].getYear(); 
     // removed 01/07/26 System.err.println("expected year 1: "+expectedYear1);
     
  // Compute ONCE — reused for both NIN and passport fetch
  // ── ZONE A: parse alc_start_date ONCE ────────────────────────────────────
  // Needed by: Zone B (fetch window) AND Zone C (expectedYear for soft warning)
  // NO return on failure — set nulls and let each zone guard itself

  LocalDate   start        = null;
  LocalDate   end          = null;
  Integer     expectedYear = null; // null = not computed, zones check before using

  if (alc_start_date == null || alc_start_date.trim().isEmpty()) {
      LOGGER.error("Paramètre alc_start_date absent — fetch bénéficiaires et calcul année désactivés.");
  } else {
      try {
          LocalDate baseStartDate = LocalDate.parse(alc_start_date.trim());
          LocalDate[] period      = computeActiveAllocationPeriod(baseStartDate, LocalDate.now());
          start        = period[0];   // e.g. 2025-07-20
          end          = period[1];   // e.g. 2026-07-20 (exclusive)
          expectedYear = start.getYear();
          LOGGER.info(
        	        "Computed allocation period - start: {}, exclusive end: {}, expectedYear: {}",
        	        start, end, expectedYear
        	    );
          //System.err.println("period: "+period.toString()); System.err.println("start: "+start); System.err.println("exclusivee end : "+end);
      } catch (DateTimeParseException e) {
          LOGGER.error("Paramètre alc_start_date invalide [{}] — format attendu yyyy-MM-dd. " +  "Fetch et calcul année désactivés.", alc_start_date, e);
      }
  }
     
        
        
    	if("o".equalsIgnoreCase(check_benefID) ) {
             
    		if (start == null || end == null) {
    	        // alc_start_date was bad — already logged in zone A, skip fetch entirely
    	        LOGGER.error("Fetch bénéficiaires ignoré : période non calculable " + "(alc_start_date absent ou invalide).");
    	    } else {
    	    	

        		int currentYear = Year.now().getValue();
            	//System.err.println("set relatio yes check for benef exist current year: "+currentYear);
            	LOGGER.info("Checking existing Beneficiaires for the current year: {}", currentYear);
    			/*
    			 * // Fetch all existing Beneficiaire IDs once List<Long>
    			 * existingBeneficiaireIds
    			 * =beneficiaireService.processExistingBeneficiaireIds(currentYear); // Convert
    			 * list to a Set for O(1) lookup existingIdsSet = new
    			 * HashSet<>(existingBeneficiaireIds);			 */
            	 for (Detail detail : declaration.getDetail()) {
                     if (detail.getAgences() != null) {
                         for (Agence agence : detail.getAgences()) {
                             
                             if (agence.getBeneficiaires() != null) {
                                 for (Beneficiaire beneficiaire : agence.getBeneficiaires()) {
                                	 String nin = beneficiaire.getNinBeneficiaire();
                                	 String nPass=beneficiaire.getNumeroPassport();
                             	    if (nin != null && !nin.trim().isEmpty()) {
                             	      ninList.add(nin.trim());
                             	    } else {
                             	      LOGGER.info("Beneficiaire in XML has missing or empty NIN → will not check in DB");
                             	      //****************************************************************************************** You might even want to track this as an error:
                             	      // validationErrors.add("Beneficiaire missing NIN: Nom=" + beneficiaire.getNomBeneficiaire());
                             	    }
                             	    
                             	    if (nPass != null && !nPass.trim().isEmpty()) {
                             	    	passeportList.add(nPass.trim());
                             	    }else {
                             	    	LOGGER.info("Beneficiaire in XML has missing or empty N° Passeport → will not check in DB");
                             	    }
                                 }
                             }
                         }
                     }
                 }
            	 //System.err.println("NIN list: "+ninList.size());
            	 LOGGER.info("XML NIN List size: "+ninList.size()); 
            	 LOGGER.info("XML Num Pass List size: "+passeportList.size());
            	 if(!ninList.isEmpty()) {
            		 //System.err.println("nin not empty");
    					/*
    					 * for(String nin:ninList) { System.err.println("NIN : "+nin); }
    					 */
            	 }
            	 List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("BeneficiaireStat");
            	 Set<String> allowedStatuses = new HashSet<>();
            	 if (!rules.isEmpty()) {
            	     JsonNode ruleJson = parseJson(rules.get(0).getValidationRule());
            	     if (ruleJson != null && ruleJson.has("status")) {
            	         for (JsonNode s : ruleJson.get("status")) {
            	             allowedStatuses.add(s.asText().trim());
            	         }
            	     }
            	 }
    //System.err.println("allowed status size: "+allowedStatuses.size());
                 
              // Step 1: Retrieve all Beneficiaires from the database and store in a Map
             // removed 16/7/25    existingBeneficiaireMap = beneficiaireService.fetchAllBeneficiaire(currentYear) .stream() .collect(Collectors.toMap(Beneficiaire::getNinBeneficiaire, b -> b,  // Uses the same object as value
                                //  removed 16/7/25                                              (existing, replacement) -> existing    ));  // Keep first occurrence));  //Function.identity()));
                //System.err.println("existing map benef size: "+existingBeneficiaireMap.size());
               
                // removed 16/7/25   List<Beneficiaire> dbBeneficiaires = beneficiaireService.findByNinBeneficiaireIn(ninList);
                // removed 29/09/25 ******************List<Beneficiaire> dbBeneficiaires = beneficiaireService.fetchExistingBeneficiairesForYear(ninList, currentYear,alc_start_date);
                //System.err.println("fetch DB existing benef for year from NIN XML, dbBeneficiaires size:  "+dbBeneficiaires.size());
                // removed 29/09/25 LOGGER.info("Fetched {} existing dbBeneficiaires from XML NINs and Beneficiares Status Updates Table", dbBeneficiaires.size());
            	 
                // removed 11/06/26 List<Beneficiaire> finalBeneficiaires = beneficiaireService.fetchAndFilterBeneficiaires( ninList, currentYear, allowedStatuses,alc_start_date);
               
            	 // removed 23/06/26 List<BeneficiaireProjection> finalBeneficiaires = beneficiaireService.fetchAndFilterBeneficiairesProjection( ninList, currentYear, allowedStatuses,alc_start_date);
                
            	// GUARD: NIN list may be empty (no NINs in XML) — safe, returns empty list
           try {
            	 
            	 List<BeneficiaireProjection> finalBeneficiaires = beneficiaireService.fetchAndFilterBeneficiairesProjection(ninList, allowedStatuses, start, end);       // ← no more int year, no more alc_start_date
                
                //System.err.println("fetch FINAL existing benef for year from NIN XML and allowedStatuses , finalBeneficiaires size:  "+finalBeneficiaires.size());
                LOGGER.info("Fetched {} existing finalBeneficiaires from XML NINs and Beneficiares Status Updates Table", finalBeneficiaires.size());
               //  removed 16/7/25 existingBeneficiaireMap = dbBeneficiaires.stream() .collect(Collectors.toMap(Beneficiaire::getNinBeneficiaire, b -> b));
               
                // removed 17/8/25 existingBeneficiaireMap = finalBeneficiaires.stream() .collect(Collectors.toMap(Beneficiaire::getNinBeneficiaire, b -> b));
               // 12/08/25 existingBeneficiaireMap = finalBeneficiaires.stream()   .collect(Collectors.toMap(Beneficiaire::getNinBeneficiaire, b -> b,(existing, replacement) -> existing     ));  // keep first  or:Replace the old with the new: (existing, replacement) -> replacement 
               
               // removed 11/06/26 existingBeneficiaireMap = finalBeneficiaires.stream().collect(Collectors.groupingBy(Beneficiaire::getNinBeneficiaire));
                
            // removed 23/06/26    existingBeneficiaireMap = finalBeneficiaires.stream().collect(Collectors.groupingBy(BeneficiaireProjection::getNinBeneficiaire));
               
            // ── GUARD 4: null NIN key → groupingBy throws NPE without this added 23/06/26 ──────────── 
               existingBeneficiaireMap = finalBeneficiaires.stream()
            	        .filter(b -> b.getNinBeneficiaire() != null
            	                  && !b.getNinBeneficiaire().isEmpty())
            	        .collect(Collectors.groupingBy(BeneficiaireProjection::getNinBeneficiaire));

            	LOGGER.info("Grouped {} distinct NINs", existingBeneficiaireMap.size());

               LOGGER.info("Fetched {} existing Beneficiaires from XML NINs and Beneficiares Status Updates Table", existingBeneficiaireMap.size());
               
           } catch (DataAccessException e) {
               LOGGER.error("Erreur DB lors du fetch par NIN — " + "map NIN sera vide, bénéficiaires traités comme nouveaux.", e);
               // existingBeneficiaireMap stays Collections.emptyMap() → safe
           }
            
           
        // GUARD: passport list may be empty — same pattern
           try {
               // removed 11/06/26 List<Beneficiaire> finalBeneficiairesByPassport =beneficiaireService.fetchAndFilterBeneficiairesByPassport(passeportList, currentYear, allowedStatuses, alc_start_date);
               
               //removed 23/06/26 List<BeneficiaireProjection> finalBeneficiairesByPassport =beneficiaireService.fetchAndFilterBeneficiairesByPassportProjection(passeportList, currentYear, allowedStatuses, alc_start_date);
               
               List<BeneficiaireProjection> finalBeneficiairesByPassport =   beneficiaireService.fetchAndFilterBeneficiairesByPassportProjection(passeportList, start, end);                  // ← same

            		// removed 23/06/26 existingBeneficiaireMapByPassport = finalBeneficiairesByPassport.stream().collect(Collectors.groupingBy(BeneficiaireProjection::getNumeroPassport));
               
            // ── GUARD 6: null passport key — same reason as NIN ──────────────────────
               existingBeneficiaireMapByPassport = finalBeneficiairesByPassport.stream()
                       .filter(b -> b.getNumeroPassport() != null
                                 && !b.getNumeroPassport().isEmpty())
                       .collect(Collectors.groupingBy(BeneficiaireProjection::getNumeroPassport));

               LOGGER.info("Grouped {} distinct passports", existingBeneficiaireMapByPassport.size());

            		LOGGER.info("Fetched {} existing Beneficiaires from XML Passport list and Beneficiaire table", existingBeneficiaireMapByPassport.size());

           } catch (DataAccessException e) {
               LOGGER.error("Erreur DB lors du fetch par passport — " + "map passport sera vide, bénéficiaires traités comme nouveaux.", e);
               // existingBeneficiaireMapByPassport stays Collections.emptyMap() → safe
           }
    			/*
    			 * Map<String, Beneficiaire> existingBeneficiaireMap_1 = new HashMap<>(); for
    			 * (Beneficiaire b : beneficiaireService.fetchAllBeneficiaire(currentYear)) {
    			 * existingBeneficiaireMap_1.putIfAbsent(b.getNinBeneficiaire(), b); // Avoid
    			 * overwriting duplicates }
    			 * System.err.println("existing map1 benef size: "+existingBeneficiaireMap_1.
    			 * size());
    			 */
               
               /* compare fields DB added 14/8/25 */
               
               // Fetch all active rules for Beneficiaire database comparison
               List<ValidationRuleEntity> rulesDB = validationRuleService.getRulesForField("BeneficiaireDatabaseComparison");           
               
               if (rulesDB == null || rulesDB.isEmpty()) {
                   //System.err.println("Database comparison rule for Beneficiaire is missing in DB!");
                   LOGGER.info("Database comparison rule for Beneficiaire is missing in DB!");
               } else {
                   for (ValidationRuleEntity rule : rulesDB) {
                       JsonNode ruleJson = parseJson(rule.getValidationRule());

                       if (ruleJson == null || !ruleJson.has("compareFields")) {
                           //System.err.println("Invalid or missing 'compareFields' in validation rule.");
                           LOGGER.info("Invalid or missing 'compareFields' in validation rule: "+ruleJson);
                           continue; // Skip this rule but continue processing others
                       }
                       
                       ruleJson.get("compareFields").forEach(fieldNode -> compareFields.add(fieldNode.asText()));
                       dbCompareLevel=rule.getValidationLevel();
                   }
               }
               
               if (compareFields.isEmpty()) {
                   LOGGER.info("No 'compareFields' defined in BeneficiaireDatabaseComparison rules → skipping DB comparison.");
               }
    	    }
    	}
    	
    	 int totalBeneficiaires = 0; // Accumulator for total beneficiaires
    	 
    	 
    	 /* unique field added here 14/8/25 */
    	 Set<String> seenBeneficiaires = new HashSet<>();
         
         //  Fetch active uniqueness rules
            List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("BeneficiaireUniqueness");

         // Default to only using NinBeneficiaire for uniqueness
            String[] uniqueFields = new String[0]; // Start with an empty array     removed  7/4/25  String[] uniqueFields = {"NinBeneficiaire"};
            String uniqueFieldsLevel=null;
            if (!rules.isEmpty()) { 
                for (ValidationRuleEntity rule : rules) {
                    JsonNode ruleJson = parseJson(rule.getValidationRule());
                    if (ruleJson != null && ruleJson.has("uniqueFields")) {
                        uniqueFields = StreamSupport.stream(ruleJson.get("uniqueFields").spliterator(), false)
                                                    .map(JsonNode::asText)
                                                    .toArray(String[]::new);
                        uniqueFieldsLevel=rule.getValidationLevel();
                    }
                }
            }
    	 
        //  removed 22/05/25    Instant endD = Instant.now();
        //  removed 22/05/25   Duration elapsedD = Duration.between(startD, endD);   long totalSecondsD = elapsedD.getSeconds();   long minutesD = totalSecondsD / 60;  long secondsPartD = totalSecondsD % 60;   long millisD = elapsedD.toMillis();  
     	//  removed 22/05/25 LOGGER.info("Before Get Detail Processing took {} min {} sec ({} ms)", minutesD, secondsPartD, millisD);
        //  removed 22/05/25  Instant startDecDetail = Instant.now(); 
     	 int processed = 0;
     	int desiredUpdates ; // Target ~20 updates for smooth progress
     // Aim for around 20 updates, but adapt to small or large uploads
     	if (totalBenef <= 10) {
     	    desiredUpdates = totalBenef; // update every benef for small files
     	} else if (totalBenef <= 100) {
     	    desiredUpdates = 20; // ~every 10 benef
     	} else if (totalBenef <= 500) {
     	    desiredUpdates = 50; // ~every 25 benef
     	} else if (totalBenef <= 2000) {
     	    desiredUpdates = 100; // ~every 66 benef
     	} else {
     	    desiredUpdates = 150; // large → at most 50 progress ticks
     	}

     // Calculate batch size with limits to avoid too many or too few updates
     // Compute the batch size accordingly
     	int batchSize = Math.max(1, totalBenef / desiredUpdates);
     // removed 12/10/25 int batchSize = totalBenef / desiredUpdates; //   totalBeneficiairesProgress / desiredUpdates;
    //  removed 22/05/25 System.err.println("batch size totelbenef / desired: "+batchSize);
     LOGGER.info("Batch size, TotalBenef / desired ---> "+batchSize);
    // removed 12/10/25  batchSize = Math.min(Math.max(batchSize, 1), 500); // Between 1 and 500
  // Cap it so updates aren’t more frequent than every 10 records (optional)
     batchSize = Math.min(batchSize, 500);
 //  removed 22/05/25 System.err.println("batch size last: "+batchSize);
     LOGGER.info("Batch size Last: "+batchSize);
     int processedBeneficiairesB = 0;
    	if (declaration.getDetail() != null) {
           // System.err.println("declaration.getdetails not null: "+declaration.getDetail()); System.err.println("declaration.getdetails not null size: "+declaration.getDetail().size());
            //System.err.println("declaration.getdetails not null: "+);
            
           // declaration.setNbrBeneficiaire(declaration.getDetail());
    	LOGGER.info("Processing {} details in declaration", declaration.getDetail().size());          
            
        	for (Detail detail : declaration.getDetail()) {
                // Set the "many" side of the Declaration-Detail relationship
                //declaration.addDetail(detail);
        		//System.err.println("detail: "+detail.getDeclaration().getCodeDeclaration());
                detail.setDeclaration(declaration);
                
				               // validateDetail(detail, businessErrors);
				                //System.err.println("avant valider agencies");
                validateAgences(detail.getAgences(), businessErrors,declaration);
                			//System.err.println("after validate <Agencies>");
                if (detail.getAgences() != null) {
                	//System.err.println("detail.getAjence not null");
                	LOGGER.info("Processing {} agences", detail.getAgences().size());
                	Instant startBB = Instant.now();
                	for (Agence agence : detail.getAgences()) {
                        // Set the "many" side of the Detail-Agence relationship
                        //detail.addAgency(agence);
                		Agence resolvedAgence=null;
                   agence.setDetail(detail);
                    	/* new */
                            // System.err.println("before validate one agency: "+agence.getCodeAgence());
                   String codeAgence = agence.getCodeAgence();
                   validateAgence(agence,businessErrors,lowErrors,id_organisme,declaration,codeOrg);
                   //String codeAgence = agence.getCodeAgence();
                   			//System.err.println("after validate one agency: "+agence.getCodeAgence());   	
                   validateBeneficiairesExist(agence.getBeneficiaires(), codeAgence, businessErrors,declaration);   
                   			//System.err.println("after validate <Beneficiaire>"); 
                   //Instant start = Instant.now();	
                        if (agence.getBeneficiaires() != null) {
                        	                        	
                        	int nbBeneficiaires = agence.getBeneficiaires().size();
                            totalBeneficiaires += nbBeneficiaires; // Accumulate                            
                          
                            LOGGER.info("Agence Processing {} beneficiaires", nbBeneficiaires);
                            
                         // Update the count of Beneficiaires for this CodeAgence
                            
                            if (codeAgence != null) {
                                beneficiairesByAgence.put(codeAgence,beneficiairesByAgence.getOrDefault(codeAgence, 0) + nbBeneficiaires);
                                 // removed 2/7/25 resolvedAgence =findAgenceByCode(agence.getCodeAgence()); 
									/*
									 * if(resolvedAgence==null) {
									 * System.err.println("resolved null pour le code: "+codeAgence); }else {
									 * System.err.println("resolved agence: "+ resolvedAgence.getCodeAgence()); }
									 */
                                
                            }

                            LOGGER.info("Processing {} beneficiaires for Agence {}", nbBeneficiaires, codeAgence);

                           
                            //declaration.setNbrBeneficiaire(agence.getBeneficiaires().size());
                            
                           /* unique field */ //              ----------------------------------------********************************************----------------------------------------------************************
                            Instant startBenef = Instant.now();
                           // removed 12/10/25 int processedBeneficiairesB = 0;
                        	for (Beneficiaire beneficiaire : agence.getBeneficiaires()) {
                        		// removed 2/10/25 updateProgress(numUpload);
                        		// removed 2/10/25processedBeneficiaires++; boolean isEnd = processedBeneficiaires == totalBeneficiaires;	    boolean isBatchPoint = processedBeneficiaires % batchSize == 0;
                        		// Compute year from dateAllez (unchanged from last session)
                        		 // GUARD: both alc_start_date AND dateAllez must be present to compute year
                        	    LocalDate dateAllez1 = beneficiaire.getDateAllez();

                        	    if (alc_start_date != null && !alc_start_date.trim().isEmpty()    && dateAllez1 != null) {

                        	        int computedYear = computeAnneeAllocation(dateAllez1, alc_start_date);
                        	        beneficiaire.setAnneeAllocation(String.valueOf(computedYear));

                        	        // GUARD: only warn if expectedYear was successfully computed in zone A
                        	        if (expectedYear != null && computedYear != expectedYear) {
                        	            String msg = String.format(
                        	                "Avertissement année allocation : la DateAllez [%s] du bénéficiaire " +
                        	                "NIN %s / Passport %s correspond à l'année %d alors que l'année " +
                        	                "en cours est %d. Vérifiez la DateAllez avec votre agence.",
                        	                dateAllez1,
                        	                beneficiaire.getNinBeneficiaire(),
                        	                beneficiaire.getNumeroPassport(),
                        	                computedYear,
                        	                expectedYear
                        	            );
                        	            // removed 17/07/26 addError(dbCompareLevel, msg, businessErrors, lowErrors);
                        	            //Avertissement année allocation : la DateAllez [2026-07-21] du bénéficiaire NIN 109850841061220007 / Passport 308663232 correspond à
                        	            // l'année 2026 alors que l'année en cours est 2025. Vérifiez la DateAllez avec votre agence
                        	            LOGGER.info(msg);
                        	        }

                        	    } else {
                        	        // Non-blocking: log at WARN, continue loop — year stays null in DB
                        	        LOGGER.warn("Calcul anneeAllocation ignoré pour NIN {} / Passport {} " +
                        	                    "— {} absent.",
                        	                beneficiaire.getNinBeneficiaire(),
                        	                beneficiaire.getNumeroPassport(),
                        	                dateAllez1 == null ? "dateAllez" : "alc_start_date");
                        	    }
                        		processedBeneficiairesB++;
                        		if(numUpload!=null) {
                    	    		updateProgress(numUpload); // <-- now uses your method	
                    	    	}
                        		
                        		boolean isEnd = processedBeneficiairesB == totalBeneficiaires;
                        	    boolean isBatchPoint = processedBeneficiairesB % batchSize == 0;

                        	    // Only update progress on batch points or the final iteration
                        	    if (isBatchPoint || isEnd) {
                        	        //System.err.println("calling ALC update progress, processedBeneficiairesB: "+processedBeneficiairesB);
                        	    	if(numUpload!=null) {
                        	    		// updateProgress(numUpload); // <-- now uses your method	
                        	    	}
                        	        
                        	    }
//System.err.println("processed benef: "+processedBeneficiaires);
//updateProgress();
                                // Store this in a bean or session attribute for polling
                                
                        		/*   added 8/4/25  */
                                if(declaration.getEntete()!=null) {
                                	beneficiaire.setCode_org_declaration(declaration.getEntete().getEtablissementDeclarant());
                                	if(decDateArreter==null) {
                                		if(beneficiaire.getDateOctroiChange()!= null) {
                                			decDateArreter=beneficiaire.getDateOctroiChange();
                                		}
                                		
                                	}
                                	
                                } 
                                
                                /* added 7/8/25 for the COURS check*/
                                
                                BigDecimal coursVenteMonnaie=BigDecimal.ZERO; 
                                String levelCours=null; 
                               // List<ValidationRuleEntity> rulesCotation_ = validationRuleService.getRulesForField("Cotation");     
                                if (!rulesCotation.isEmpty()) { 
                                    for (ValidationRuleEntity rule : rulesCotation) {
                                        JsonNode ruleJson = parseJson(rule.getValidationRule());
                                        levelCours=rule.getValidationLevel();
                                        if (beneficiaire.getMonnaie() != null && beneficiaire.getCours() != null) {
                                            BigDecimal coursDB = null;
                                            BigDecimal coursXML = beneficiaire.getCours();
                                            try {
                                                // Récupérer le cours depuis la DB pour la monnaie du bénéficiaire, maintenat depuis la map plus haut pour optimiser
                                                // removed 20/04/26 coursDB = getCoursVenteEURByReferenceDateFromDB(ruleJson, decDateArreter, beneficiaire.getMonnaie());
                                            	coursDB = coursMap.getOrDefault(  beneficiaire.getMonnaie(),   BigDecimal.ZERO);
                                            	//System.err.println("cours db benf: "+coursDB);
                                            	LOGGER.info("cours db benf: "+coursDB);
                                            	 if (coursDB == null) {
                                                     coursDB = BigDecimal.ZERO;
                                                 }
                                            } catch (Exception e) {
                                                LOGGER.info("Erreur lors de la récupération du cours DB pour la monnaie {}", beneficiaire.getMonnaie(), e);
                                            }

                                            if (coursXML != null) {
                                                
                                            	
                                            	if (coursDB.compareTo(BigDecimal.ZERO) == 0) {
                                                    LOGGER.info("Aucun cours trouvé pour la monnaie {} à la date {}",beneficiaire.getMonnaie(), decDateArreter);
                                                }
                                                
                                               

                                                if (coursXML.compareTo(coursDB) != 0) {
                                                    addError(levelCours,
                                                             "Le cours pour la monnaie " + beneficiaire.getMonnaie() +
                                                             " du bénéficiaire (NIN: " + beneficiaire.getNinBeneficiaire() +
                                                             " | Cours: " + coursXML +
                                                             ") ne correspond pas au cours actuel (" + coursDB + ")",
                                                             businessErrors, lowErrors);
                                                    LOGGER.info("Cours mismatch detected for NIN {} → XML: {}, DB: {}, Level: {}", beneficiaire.getNinBeneficiaire(), coursXML, coursDB, levelCours);

	                                                // Gestion des couleurs et statuts selon le niveau
	                                                if ("H".equalsIgnoreCase(levelCours)) {
	                                                    beneficiaire.setFieldColor("Cours", "red"); // tu peux remplacer "cours" par le vrai nom de champ
	                                                    addStatus(beneficiaire, "METIER");
	                                                    beneficiaire.setStatusBenefDesc( appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Cours différent"));
	                                                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
	                                                } else if ("L".equalsIgnoreCase(levelCours)) {
	                                                    beneficiaire.setFieldColor("Cours", "orange");
	                                                    //beneficiaire.setStatusBenefDesc( appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Cours différent (LOW)"));
	                                                }
                                                }
                                                
                                            }
                                                
                                           
                                        }
                                    }
                                }
                                
                                
                                /*  added 16/6/25  */
                                
                                beneficiaire.setCode_org_real(codeOrg);
                                beneficiaire.setNum_upload(numUpload);
                                beneficiaire.setCode_agence_use(codeAgence);
                                
                        		/*  added 8/4/25   */
                        		try {
                        	        // Sum ContreValeur (Independent of Monnaie)
                        	        if (beneficiaire.getContreValeur() != null) {
                        	            totalContreValeur = totalContreValeur.add(beneficiaire.getContreValeur());
                        	        }
                        	    } catch (Exception e) {
                        	        LOGGER.info("Error calculating ContreValeur for Beneficiaire with NIN: " + beneficiaire.getNinBeneficiaire(), e);
                        	    }

                        	    try {
                        	        // Sum Montant per Monnaie
                        	        String monnaie = beneficiaire.getMonnaie();
                        	        BigDecimal montant = beneficiaire.getMontant();

                        	        if (monnaie != null && montant != null) {
                        	            montantByMonnaie.put(monnaie, montantByMonnaie.getOrDefault(monnaie, BigDecimal.ZERO).add(montant));
                        	        }
                        	    } catch (Exception e) {
                        	        LOGGER.info("Error calculating Montant for Beneficiaire with NIN: " + beneficiaire.getNinBeneficiaire(), e);
                        	    }
                        		
                        		// Set the "many" side of the Agence-Beneficiaire relationship
                                //agence.addBeneficiaire(beneficiaire);
                        	    
                        	 // Check if no unique fields are defined
                        	    if (uniqueFields.length == 0) {
                        	        //System.out.println("No uniqueness fields defined. Skipping uniqueness validation.");
                        	        LOGGER.info("No uniqueness fields defined. Skipping uniqueness validation.");
                        	    } else {
                        	    	//System.err.println("unique fields is not empty");
                        	    	LOGGER.info("Proceeding with uniqueness validation for fields: {}", String.join(", ", uniqueFields));
                        	    	StringBuilder uniqueKeyBuilder = new StringBuilder();

                            		for (String field : uniqueFields) {
                            		    String fieldValue = null;
                            		    switch (field) {
                            		        case "NinBeneficiaire": 
                            		            fieldValue = beneficiaire.getNinBeneficiaire();
                            		            break;
                            		        case "DateOctroiChange": 
                            		            LocalDate dateOctroiChange = beneficiaire.getDateOctroiChange();
                            		            fieldValue = (dateOctroiChange != null) ? dateOctroiChange.format(formatter) : null;
                            		            break;
                            		        case "NomBeneficiaire": 
                            		            fieldValue = beneficiaire.getNomBeneficiaire();
                            		            break;
                            		        case "PrenomBeneficiaire": 
                            		            fieldValue = beneficiaire.getPrenomBeneficiaire();
                            		            break;
                            		        case "NumeroPassport": 
                            		            fieldValue = beneficiaire.getNumeroPassport();
                            		            break;
                            		        case "DateNaissanceBeneficiaire": 
                            		            LocalDate dateNaissanceBeneficiaire = beneficiaire.getDateNaissanceBeneficiaire();
                            		            fieldValue = (dateNaissanceBeneficiaire != null) ? dateNaissanceBeneficiaire.format(formatter) : null;
                            		            break;
                            		            
                            		        case "CodeMoyenTransport":
                            		            fieldValue = beneficiaire.getCodeMoyenTransport();
                            		            break;
                            		        case "MoyenTransport":
                            		            fieldValue = beneficiaire.getMoyenTransport();
                            		            break;
                            		        case "CodePostFrontalier":
                            		            fieldValue = beneficiaire.getCodePostFrontalier();
                            		            break;
                            		        case "DesignationPosteFrontalier":
                            		            fieldValue = beneficiaire.getDesignationPosteFrontalier();
                            		            break;
                            		        case "DateAllez":
                            		            LocalDate dateAllez = beneficiaire.getDateAllez();
                            		            fieldValue = (dateAllez != null) ? dateAllez.format(formatter) : null;
                            		            break;
                            		        case "DateRetour":
                            		            LocalDate dateRetour = beneficiaire.getDateRetour();
                            		            fieldValue = (dateRetour != null) ? dateRetour.format(formatter) : null;
                            		            break;
                            		        case "CodePaysVisiter":
                            		            fieldValue = beneficiaire.getCodePaysVisiter();
                            		            break;
                            		        case "PaysVisiter":
                            		            fieldValue = beneficiaire.getDesignationPays();
                            		            break;
                            		        case "Monnaie":
                            		            fieldValue = beneficiaire.getMonnaie();
                            		            break;
                            		        case "Montant":
                            		            fieldValue = String.valueOf(beneficiaire.getMontant());
                            		            break;
                            		        case "ContreValeur":
                            		            fieldValue = String.valueOf(beneficiaire.getContreValeur());
                            		            break;
                            		        case "Cours":
                            		            fieldValue = String.valueOf(beneficiaire.getCours());
                            		            break;
                            		        case "NINTuteur":
                            		            fieldValue = beneficiaire.getTuteur() != null ? beneficiaire.getTuteur().getNinTuteur() : null;
                            		            break;
                            		        case "NomTuteur":
                            		            fieldValue = beneficiaire.getTuteur() != null ? beneficiaire.getTuteur().getNomTuteur() : null;
                            		            break;
                            		        case "PrenomTuteur":
                            		            fieldValue = beneficiaire.getTuteur() != null ? beneficiaire.getTuteur().getPrenomTuteur() : null;
                            		            break;
                            		    }

                            		    // Only append non-null and non-empty values
                            		    if (fieldValue != null && !fieldValue.trim().isEmpty()) {
                            		        uniqueKeyBuilder.append(fieldValue).append("_");
                            		    }
                            		}
                            	    
                            	     // Remove the last underscore
                            	        String uniqueKeyBenef = uniqueKeyBuilder.length() > 0 ? uniqueKeyBuilder.substring(0, uniqueKeyBuilder.length() - 1) : "";
                            	        //System.err.println("Unique Beneficiary Key: " + uniqueKeyBenef);
                            	        LOGGER.info("Generated unique Beneficiary Key: {}", uniqueKeyBenef);
                       //     		String uniqueKey = beneficiaire.getNinBeneficiaire() + "_" + beneficiaire.getDateOctroiChange() + "_" +   beneficiaire.getNomBeneficiaire() + "_" +  beneficiaire.getPrenomBeneficiaire() + "_" + beneficiaire.getNumeroPassport() + "_" +  beneficiaire.getDateNaissanceBeneficiaire();
                            	     // Check if unique key is empty
                            	    if (uniqueKeyBenef.isEmpty()) {
                            	            LOGGER.info("Skipping uniqueness check for empty key.");
                            	    }else if (seenBeneficiaires.contains(uniqueKeyBenef)) {
    			                         //System.err.println("Duplicate Beneficiaire found: " + beneficiaire.getNinBeneficiaire());
    			                         LOGGER.info("Duplicate Beneficiaire found in the same Declaration: {}", beneficiaire.getNinBeneficiaire());
    			                         
    			                      // Append instead of overwriting statusDesc
    			                         String newMessage = "Bénéficiaire en double détecté dans la même déclaration";
    			                         //beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));  beneficiaire.setColorBenef("red"); // Marking as already existing      beneficiaire.setStatusBenef("XML");			                         
    			                         beneficiaire.setStatusUniqueness("XML");
    			                         beneficiaire.setDescriptionUniqueness(newMessage);
    			                         //beneficiaire.setColorBenef("red");
    			                         /* added 19/6/25 */
    			                         addStatus(beneficiaire, "XML");   //beneficiaire.setStatusBenef("XML");
    			                         beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
    			                         beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
    			                         /* 19/6/25 */
    			                         
    			                         // removed 19/6/25  declaration.setColor("red"); 
    			                         
    			                         //System.err.println("unique: "+appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
    			                         
    			                         // removed 25/6/25 declaration.setStatusDeclaration("n");
    			                         
											/*   removed  26/6/25
											 * 
											 * declaration.setFieldColor("benef_XML", "red"); addStatusDec(declaration,
											 * "METIER");
											 * declaration.setStatusDecDescription(appendToStatusDesc(declaration.
											 * getStatusDecDescription(), "benef_XML"));
											 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
											 */
    			                         
    			                         // removed 19/6/25 declaration.setStatusDecDescription(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
    			                         
    			                         addError(uniqueFieldsLevel, " Bénéficiaire en double détecté dans la même déclaration avec le NIN : " + beneficiaire.getNinBeneficiaire()+" avec le N° passeport : "+beneficiaire.getNumeroPassport(), businessErrors, lowErrors);
    			                     } else {
    			                         seenBeneficiaires.add(uniqueKeyBenef);
    			                     } 
                        	    }
                        	    
								  if (resolvedAgence !=null) {
								  LOGGER.info("Resolved Agence not NULL");
									  //System.err.println("benef resolved not null");
								  //beneficiaire.setAgence(existingAgence);
								  //agence.setCodeAgence(existingAgence.getCodeAgence());
								  beneficiaire.setAgence(resolvedAgence);
								  }else  { 
									  //System.err.println("saved agence  null set xml agence new ");
								  beneficiaire.setAgence(agence);
								  //agence.setCodeAgence(savedAgence.getCodeAgence()); 
								  
								  }
								 
                        	                  		
                             //  removed 2/7/25 *******************************************************************************	beneficiaire.setAgence(agence);                             	
                             	
                             	/*                             validate poste and moyen was here                                 ++++++++++++++++++++++++++++++++             */
                             	
                             	/* for validation rules*/
                             // Collect field values into `otherFields`
                             	
                                Map<String, String> otherFields = new HashMap<>();
                                //System.err.println("alc service before add nin benef map:  "+beneficiaire.getNinBeneficiaire());
                                otherFields.put("NINBeneficiaire", beneficiaire.getNinBeneficiaire());
                                otherFields.put("DateOctroiChange", beneficiaire.getDateOctroiChange()!= null ? beneficiaire.getDateOctroiChange().format(formatter) : null);
                                otherFields.put("DateArrete", declaration.getEntete().getDateArrete()!= null ? declaration.getEntete().getDateArrete().format(formatter) : null);
                                
                                otherFields.put("DateNaissanceBeneficiaire", beneficiaire.getDateNaissanceBeneficiaire() != null ? beneficiaire.getDateNaissanceBeneficiaire().format(formatter) : null);
                                otherFields.put("DateAllez", beneficiaire.getDateAllez()!= null ? beneficiaire.getDateAllez().format(formatter) : null);
                                otherFields.put("DateRetour", beneficiaire.getDateRetour()!= null ? beneficiaire.getDateRetour().format(formatter) : null);
                                otherFields.put("NumeroPassport", beneficiaire.getNumeroPassport());
                                otherFields.put("Monnaie", beneficiaire.getMonnaie());
                                otherFields.put("Montant", beneficiaire.getMontant() != null ? beneficiaire.getMontant().toString() : null);
                                otherFields.put("Cours", beneficiaire.getCours() != null ? beneficiaire.getCours().toString() : null);
                                otherFields.put("ContreValeur", beneficiaire.getContreValeur() != null ? beneficiaire.getContreValeur().toString() : null);
                                otherFields.put("CodeMoyenTransport", beneficiaire.getCodeMoyenTransport());
                                otherFields.put("CodePaysVisiter", beneficiaire.getCodePaysVisiter());
                                int age=-1;
                                List<ValidationRuleEntity> rulesDBAge = validationRuleService.getRulesForField("AgeField");
                                if (rulesDBAge == null || rulesDBAge.isEmpty()) {
                                    LOGGER.info("Database comparison rule for AgeField is missing!");
                                    if (beneficiaire.getDateNaissanceBeneficiaire() != null &&  beneficiaire.getDateAllez()!=null ) {// removed 5/5/25 getDateOctroiChange() != null) {
  									  age = calculateAge(beneficiaire.getDateNaissanceBeneficiaire(),  beneficiaire.getDateAllez()); // removed 5/5/25getDateOctroiChange()); 
  								  }else
  								      { //businessErrors.  add("Cannot determine Beneficiaire's age due to missing date of birth or date of octroi."  ); 
  								        lowErrors.add(String.
  								  format("Impossible de déterminer l'âge du bénéficiaire %s avec le NIN %s en raison de l'absence de la date de naissance ou de la date allez."
  								  , beneficiaire.getNomBeneficiaire(), beneficiaire.getNinBeneficiaire()));
  								  
  								  }
                                } else {
                                    for (ValidationRuleEntity rule : rulesDBAge) {
                                        JsonNode ruleJson = parseJson(rule.getValidationRule());
                                        if (ruleJson == null || !ruleJson.has("between")) {
                                            LOGGER.info("Invalid or missing 'between' in AgeField rule");
                                            if (beneficiaire.getDateNaissanceBeneficiaire() != null &&  beneficiaire.getDateAllez()!=null ) {// removed 5/5/25 getDateOctroiChange() != null) {
          									  age = calculateAge(beneficiaire.getDateNaissanceBeneficiaire(),  beneficiaire.getDateAllez()); // removed 5/5/25getDateOctroiChange()); 
          								  }else
          								      { //businessErrors.  add("Cannot determine Beneficiaire's age due to missing date of birth or date of octroi."  ); 
          								        lowErrors.add(String.
          								  format("Impossible de déterminer l'âge du bénéficiaire %s avec le NIN %s en raison de l'absence de la date de naissance ou de la date allez."
          								  , beneficiaire.getNomBeneficiaire(), beneficiaire.getNinBeneficiaire()));
          								  
          								  }
                                            continue;
                                        }

                                        JsonNode between = ruleJson.get("between");
                                        if (between.isArray() && between.size() == 2) {
                                            String field1 = between.get(0).asText();
                                            String field2 = between.get(1).asText();

                                            LocalDate startDate = getDateFromBeneficiaire(beneficiaire, field1);
                                            LocalDate endDate = getDateFromBeneficiaire(beneficiaire, field2);

                                           // int age = -1;
                                            if (startDate != null && endDate != null) {
                                                age = calculateAge(startDate, endDate);
                                                LOGGER.info("Calculated age using fields {} and {}: {}", field1, field2, age);
                                            } else {
                                                lowErrors.add(String.format(
                                                    "Impossible de déterminer l'âge du bénéficiaire %s (NIN %s) car une des dates est manquante (%s ou %s).",
                                                    beneficiaire.getNomBeneficiaire(),
                                                    beneficiaire.getNinBeneficiaire(),
                                                    field1,
                                                    field2
                                                ));
                                            }
                                        } else {
                                            LOGGER.info("Invalid 'between' array size in AgeField rule");
                                            if (beneficiaire.getDateNaissanceBeneficiaire() != null &&  beneficiaire.getDateAllez()!=null ) {// removed 5/5/25 getDateOctroiChange() != null) {
          									  age = calculateAge(beneficiaire.getDateNaissanceBeneficiaire(),  beneficiaire.getDateAllez()); // removed 5/5/25getDateOctroiChange()); 
          								  }else
          								      { //businessErrors.  add("Cannot determine Beneficiaire's age due to missing date of birth or date of octroi."  ); 
          								        lowErrors.add(String.
          								  format("Impossible de déterminer l'âge du bénéficiaire %s avec le NIN %s en raison de l'absence de la date de naissance ou de la date allez."
          								  , beneficiaire.getNomBeneficiaire(), beneficiaire.getNinBeneficiaire()));
          								  
          								  }
                                        }
                                    }
                                }

						
								  
								 

                                otherFields.put("age", String.valueOf(age));
                               
                                boolean tuteurWasMandatory = handleTuteurValidation(beneficiaire, businessErrors, lowErrors, age,tuteurCache);
                            //  removed 22/05/25 LOGGER.info("before Otherfield Tuteur : " +tuteurWasMandatory);
                                Tuteur t = beneficiaire.getTuteur();
                                if (t != null && tuteurWasMandatory) {
                                //  removed 22/05/25 LOGGER.info("Other Fields tuteur not null et mandatory");
                                    otherFields.put("NinTuteur", t.getNinTuteur());
                                }
                             // removed 05/05/ 26   LOGGER.info("before Otherfield Tuteur null or not : " +(beneficiaire.getTuteur()));
								/* removed 05/05/26 
								 * Tuteur t = beneficiaire.getTuteur(); LOGGER.info("Tuteur NIN: {}", t != null
								 * ? t.getNinTuteur() : null); if(beneficiaire.getTuteur() != null &&
								 * tuteurWasMandatory) { //System.err.println("other fields tuteur not null ");
								 * LOGGER.info("Other Fields tuteur not null"); otherFields.put("NinTuteur",
								 * beneficiaire.getTuteur() != null ? beneficiaire.getTuteur().getNinTuteur() :
								 * null); }
								 */
                                
                               // otherFields.put("Tuteur", beneficiaire.getTuteur() != null ? "present" : "absent");

                             	
                             	/* end validation rules*/
                             	
                             // Check if beneficiaire exists in the fetched map  // e.g., "BOTH", "NIN", or "P"
                             //   List<Beneficiaire> dbBenefList = findMatchingBeneficiaires( beneficiaire, useBenefSearchMode,  existingBeneficiaireMap, existingBeneficiaireMapByPassport );

                                String nin = beneficiaire.getNinBeneficiaire();
//System.err.println("nin for compar: "+nin);
                                if (!compareFields.isEmpty() ) { // removed 30/09/25  && existingBeneficiaireMap.containsKey(nin)) { // Found in DB
                                  // removed 17/8/25 to use list benef  Beneficiaire dbBenef = existingBeneficiaireMap.get(nin);
                                  // removed 30/09/25   List<Beneficiaire> dbBenefList = existingBeneficiaireMap.get(nin);
                                 // Check if beneficiaire exists in the fetched map  // e.g., "BOTH", "NIN", or "P"
                                	
                                    // removed 11/06/26 List<Beneficiaire> dbBenefList = findMatchingBeneficiaires( beneficiaire, useBenefSearchMode,  existingBeneficiaireMap, existingBeneficiaireMapByPassport );
                                    List<BeneficiaireProjection> dbBenefList = findMatchingBeneficiaires( beneficiaire, useBenefSearchMode,  existingBeneficiaireMap, existingBeneficiaireMapByPassport );
                                    
                                   // removed 11/06/26  LOGGER.info("Found {} beneficiaire(s) in DB for NIN {} → IDs: {}", dbBenefList.size(), nin, dbBenefList.stream() .map(Beneficiaire::getIdBenef) .collect(Collectors.toList()));
                                    LOGGER.info("Found {} beneficiaire(s) in DB for NIN {} → IDs: {}", dbBenefList.size(), nin, dbBenefList.stream() .map(BeneficiaireProjection::getIdBenef) .collect(Collectors.toList()));
//System.err.println("list for that nin: "+dbBenefList.size());
                                
                                    // 1️ CAS NEW (prioritaire)
                                    if (dbBenefList == null || dbBenefList.isEmpty()) {

                                    //  removed 22/05/25System.err.println("New Beneficiaire (not found in DB)");
                                        addStatus(beneficiaire, "O");
                                        beneficiaire.setStatusBenefDesc(
                                            appendToStatusDesc(
                                                beneficiaire.getStatusBenefDesc(),
                                                "Nouveau bénéficiaire"
                                            )
                                        );

                                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));

                                    }// 2️⃣ CAS EXISTE EN DB
                                    else {
                                    
			                                    for (BeneficiaireProjection dbBenef : dbBenefList) {
			                                    	
			                                        List<String> differences = new ArrayList<>(); // <---- reset à chaque dbBenef
			                                                boolean hasDifferences = areFieldsDifferent(dbBenef, beneficiaire, compareFields, differences);
			                                                boolean samePassport = Objects.equals(dbBenef.getNumeroPassport(), beneficiaire.getNumeroPassport());
			                                                // removed 22/05/26 System.err.println("same pass: "+samePassport+", DB: "+dbBenef.getNumeroPassport()+", XML: "+ beneficiaire.getNumeroPassport());
			                                                boolean sameNin = Objects.equals(dbBenef.getNinBeneficiaire(), beneficiaire.getNinBeneficiaire());
			                                                // removed 22/05/26 System.err.println("same nin: "+sameNin+", DB: "+dbBenef.getNinBeneficiaire()+", XML: "+ beneficiaire.getNinBeneficiaire());
			                                                if (hasDifferences) {    //(!differences.isEmpty()) {
			                                                    // Case: The NIN exists, but some fields are different 
			                                                	// removed 22/05/26 System.err.println("The NIN exists, but some fields are different ");
			                                                	LOGGER.info("Differences found for Beneficiaire {}: {}", nin, differences);
			                                                	 // ---- Conflict detection ----
			                                                    if ((samePassport && !sameNin) || (sameNin && !samePassport)) {
			                                                        //  Suspicious conflict (DBCONFLICT)
			                                                        String msg;
			                                                        if (samePassport && !sameNin) {
			                                                            //msg = String.format(  "Conflit détecté : le passeport %s est utilisé pour deux NIN différents (DB: %s, XML: %s).", beneficiaire.getNumeroPassport(),dbBenef.getNinBeneficiaire(),beneficiaire.getNinBeneficiaire());
			                                                        	msg = String.format(
			                                                                    "Conflit détecté : le passeport %s est utilisé pour deux NIN différents (DB: %s, XML: %s). Veuillez vérifier avec votre agence.",
			                                                                    beneficiaire.getNumeroPassport(),
			                                                                    dbBenef.getNinBeneficiaire(),
			                                                                    beneficiaire.getNinBeneficiaire()
			                                                                );
			                                                        	beneficiaire.setFieldColor("NumeroPassport", "red");
			                                                        } else {
			                                                            //msg = String.format("Conflit détecté : le NIN %s est associé à deux passeports différents (DB: %s, XML: %s).",beneficiaire.getNinBeneficiaire(),dbBenef.getNumeroPassport(),beneficiaire.getNumeroPassport());
			                                                        	msg = String.format(
			                                                                    "Conflit détecté : le NIN %s est associé à deux passeports différents (DB: %s, XML: %s). Veuillez vérifier avec votre agence.",
			                                                                    beneficiaire.getNinBeneficiaire(),
			                                                                    dbBenef.getNumeroPassport(),
			                                                                    beneficiaire.getNumeroPassport()
			                                                                );
			                                                        }
			                                                        addError(dbCompareLevel, msg, businessErrors, lowErrors);
			                                                        LOGGER.info(msg);
			
			                                                        addStatus(beneficiaire, "DBCONFLICT");
			                                                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), msg));
			                                                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
			                                                    } // ---- Normal partial ----
			                                                    else {
			                                                      // removed 22/05/26 System.err.println("DBPARTIAL");                                  
			                                                	/*added 19/6/25 */
			                                                
			                                                	 addStatus(beneficiaire, "DBPARTIAL");   //beneficiaire.setStatusBenef("XML");
			                                                	 String msg = String.format(
			                                                	            "a déjà bénéficié pour l’année en cours, mais des différences détectées (NIN,Passeport...) à la date d’octroi %s",  dbBenef.getDateOctroiChange()     );
			                                                	 beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), msg));
			    	           			                         beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
			    	                                                                                       
			               			                         String errorMessage = String.format(
			                                                        "Le bénéficiaire avec le NIN: %s a déjà reçu son allocation pour l’année en cours, mais présente des différences: %s. Date Octroi: %s",beneficiaire.getNinBeneficiaire(),String.join(", ", differences),dbBenef.getDateOctroiChange()
			                                                    );
					               			                      if (Objects.equals(dbBenef.getCode_org_real(), codeOrg)) {
					               			                       addError(dbCompareLevel, errorMessage, businessErrors, lowErrors);
					               			                    LOGGER.info("Differences found for Beneficiaire {}: {}", nin, errorMessage);
					               			                   } else {
					               			                       LOGGER.info("Bénéficiaire avec NIN {} a des différences mais est rattaché à une autre banque (BD code_org_real = {}). Pas d'erreur ajoutée.",  nin, dbBenef.getCode_org_real());
					               			                   }
			                                                }
			                                                // removed 27/7/25     addError(dbCompareLevel, errorMessage, businessErrors, lowErrors);
			                                              // removed 27/7/25       LOGGER.info("Differences found for Beneficiaire {}: {}", nin, errorMessage);
			                                                    
			    												/*  removed 26/6/25
			    												 * 
			    												 * declaration.setFieldColor("benef_DBP", "red");
			    												 * addStatusDec(declaration, "DBPARTIAL");
			    												 * declaration.setStatusDecDescription(appendToStatusDesc(declaration.
			    												 * getStatusDecDescription(), "benef_DBP"));
			    												 * declaration.setColor(resolveColor(declaration.getStatusDeclaration())
			    												 * );
			    												 */
			                                                    // removed  25/6/25 declaration.setColor("red"); 
			                                                    //System.err.println("NIN some fields different: "+appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
			               			                            // removed 25/6/25 declaration.setStatusDeclaration("n"); 
			               			                            // removed 19/6/25 declaration.setStatusDecDescription(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
			               			                            //System.err.println("benf diff exist after append ,get status: "+beneficiaire.getStatusBenefDesc());
			                                                } else {
			                                                    // Case: The NIN exists and all fields match
			                                                	// removed 22/05/26 System.err.println("The NIN exists and all fields match ");
			                                                	LOGGER.info("Beneficiaire with NIN {} matches exactly with DB record", nin);
			                                                	// removed 19/6/25     beneficiaire.setStatusBenef("DB");
			                                                	//String newMessage = String.format("Already exists in database, a déjà bénéficié d’une allocation pour l’année en cours à la date d’octroi du : %s", dbBenef.getDateOctroiChange());
			                                                    //beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
			                                                	//beneficiaire.setStatusBenefDesc("Already exists in database, a déjà bénéficié d’une allocation pour l’année en cours à la date d’octroi du : "+dbBenef.getDateOctroiChange());
			                                                	//beneficiaire.setColorBenef("red"); // Marking as already existing
			
			                                                	addStatus(beneficiaire, "DBMATCH");
			                                                    String msg = String.format("Déjà existant en base, a déjà bénéficié pour l’année en cours et données identiques (Date Octroi : %s)",   dbBenef.getDateOctroiChange());
			                                                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), msg));
			                                                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
			                                                    if (Objects.equals(dbBenef.getCode_org_real(), codeOrg)) {
			                                                    	addError(dbCompareLevel, String.format( "Le bénéficiaire avec le NIN : %s a déjà bénéficié d’une allocation pour l’année en cours à la date d’octroi du %s.",beneficiaire.getNinBeneficiaire(),dbBenef.getDateOctroiChange()), businessErrors, lowErrors);
			                                                    	LOGGER.info("Match with DB found for Beneficiaire, ALL fields {}: {}", nin, differences);
			                                                    } else {
			                                                        LOGGER.info("Bénéficiaire avec NIN {} correspond exactement mais est rattaché à une autre banque (code_org_real = {}). Pas d'erreur ajoutée.",nin, dbBenef.getCode_org_real());
			                                                    }
			                                                    
			                                                  // removed 27/7/25   addError(dbCompareLevel, String.format("Le bénéficiaire avec le NIN : %s a déjà bénéficié d’une allocation pour l’année en cours à la date d’octroi du %s.",beneficiaire.getNinBeneficiaire(),dbBenef.getDateOctroiChange()), businessErrors, lowErrors);
			                                                    
			                                                  // removed 27/7/25   LOGGER.info("Match with DB found for Beneficiaire, ALL fields {}: {}", nin, differences);
			    												
			                                                    /*  removed 26/6/25
			                                                     * 
			    												 * declaration.setFieldColor("benef_DBM", "red");
			    												 * addStatusDec(declaration, "DBMATCH");
			    												 * declaration.setStatusDecDescription(appendToStatusDesc(declaration.
			    												 * getStatusDecDescription(), "benef_DBM"));
			    												 * declaration.setColor(resolveColor(declaration.getStatusDeclaration())
			    												 * );
			    												 */
			                                                    //System.err.println("NIN field match: "+appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
			                                                    // removed 25/6/25 declaration.setColor("red");   declaration.setStatusDeclaration("n"); 
			               			                            // removed 19/6/25 declaration.setStatusDecDescription(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
			                                                }
			                                            // for rules}
			                                        
			                                    // removed 14/8/25}  // end ELSE DB Rule
			                                        
			                                        
			                                        
			                                     // Track differences
			                                                                       // *************************************************** List<String> differences1 = new ArrayList<>();  removed 6/4/25 
			                                        
			                                        // Compare fields efficiently
			                                    //    boolean hasChanges = !Objects.equals(dbBenef.getNomBeneficiaire(), beneficiaire.getNomBeneficiaire()) || !Objects.equals(dbBenef.getPrenomBeneficiaire(), beneficiaire.getPrenomBeneficiaire()) || // !Objects.equals(dbBenef.getDateOctroiChange(), beneficiaire.getDateOctroiChange()) ||
			                                                             //!Objects.equals(dbBenef.getNumeroPassport(), beneficiaire.getNumeroPassport());                                
			
			                                    }
                                   
                                       }
                                    
                                } else {
                                    // Case: New Beneficiaire (not found in DB)
                                	
                                	/*  utimliser un param ùeùe vide verifer existance et mettre un autre etat par example: existe */
                                	
                                	LOGGER.warn("compareFields vide → skip DB comparison");

                                    // MAIS ça ne veut PAS dire NEW
                                    // 👉 on doit quand même vérifier existence minimale

									/*
									 * List<Beneficiaire> dbBenefList = findMatchingBeneficiaires( beneficiaire,
									 * useBenefSearchMode, existingBeneficiaireMap,
									 * existingBeneficiaireMapByPassport );
									 * 
									 * if (dbBenefList == null || dbBenefList.isEmpty()) { // NEW
									 * addStatus(beneficiaire, "O"); } else { // EXISTE mais sans comparaison fine
									 * addStatus(beneficiaire, "FOUND"); }
									 * 
									 * beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
									 */
                                	
                                	
                                	//System.err.println("New Beneficiaire (not found in DB) et compare fields est vide ");
                                	LOGGER.info("New Beneficiaire (not found in DB) et compare fields est vide ");
                                	addStatus(beneficiaire, "O");
                                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Nouveau bénéficiaire"));
                                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                                    
									/*  removed 26/6/25
									 * 
									 * declaration.setFieldColor("benef_OK", "green"); addStatusDec(declaration,
									 * "OK"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
									 * getStatusDecDescription(), "benef_OK"));
									 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
									 */
                                    
                                 //    beneficiaire.setStatusBenef("OK");
                                 //   String newMessage = "Not found, new Beneficiary";
                                //    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
                                 //   beneficiaire.setColorBenef("green");
                                    //System.err.println("new benef: "+appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
                                    
                                    //declaration.setColor("green"); 
			                        // removed 25/6/25 declaration.setStatusDeclaration("OK"); 
			                        // removed 19/6/25  declaration.setStatusDecDescription(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), newMessage));
                                }
								
								  // Proceed with processing new Beneficiaire }
								 
                             // Convert dates once before validation
                                // LocalDate birthDate = parseDate(beneficiaire.getDateNaissanceBeneficiaire(), businessErrors, "Date Naissance Beneficiaire");  99999999999999
                                // LocalDate OctroiDate = parseDate(beneficiaire.getDateOctroiChange(), businessErrors, "Date Octroi Change");    99999999999999999999999999999 enlever car date not string but Locadate
                            
                             // Validate Fields Dynamically
                                validationService.validateFields(otherFields, businessErrors, lowErrors,org_abreviation,userName,beneficiaire,liCodeMon,coursVenteEUR);  // *****************
                                
                                /*  validate Moyen transport and Poqste frontalier */
                            	validateMoyenTransport(beneficiaire.getCodeMoyenTransport(), beneficiaire.getMoyenTransport(), "CodeMoyenTransport", businessErrors, lowErrors, beneficiaire,normalizeCode);
                            	//validatePosteFrontalierAndMoyenTransport(beneficiaire, businessErrors, lowErrors, retD)
                            	validatePosteFrontalierAndMoyenTransport(beneficiaire, businessErrors, lowErrors, beneficiaire.getDesignationPosteFrontalier(),normalizeCode);
                            	// validate Pays
                            	validatePaysVisiter(beneficiaire, mapPays, businessErrors, lowErrors,normalizeCode);
                                
                             	//System.err.println("before validate benef old way, age: "+age);
                             	
              //  removed 5/5/25 validateBeneficiaire(beneficiaire, businessErrors, beneficiaire.getDateNaissanceBeneficiaire(), beneficiaire.getDateOctroiChange(),lowErrors)
                             	
                             	 // Validate montant for all cases
                             	 // Call montant validation only if age was determined
                          //      if (age >= 0) {
                                validateMontant(beneficiaire, age, businessErrors);
                           //     }
                                
                             // Validate and Save Tuteur if Needed
                               // removed 19/7/25  handleTuteurValidation(beneficiaire, businessErrors, lowErrors, age);
                                                               
                              // removed 5/5/25   Tuteur tuteur = beneficiaire.getTuteur();
                             /*  
                                if (tuteur != null && isTuteurValid(tuteur)) { // Check if Tuteur exists and is valid
                                    // Check if Tuteur already exists in the database
                                	System.err.println("tuteur in not null");
                                    Tuteur existingTuteur = tuteurRepo.findByNinTuteur(tuteur.getNinTuteur());
                                    if (existingTuteur != null) {
                                        // Use the existing Tuteur entity
                                    	System.err.println("yes tuteur exist in db");
                                        beneficiaire.setTuteur(existingTuteur);
                                    } else {
                                        // Save the new Tuteur entity
                                    	System.err.println("tuteur not in database");
                                    	Tuteur savedTuteur =tuteurRepo.save(tuteur);
                                        beneficiaire.setTuteur(savedTuteur);
                                    }
                                }else {
                                    System.err.println("tuteur is null or invalid");
                                    beneficiaire.setTuteur(null); // Explicitly set it to null if no valid Tuteur is provided
                                    validateBeneficiaireAge(beneficiaire, businessErrors,age);
                                }
                              */  
                                
                                
                            }  /* end for Beneficiaire */
                        	 Instant endB = Instant.now();
                      	   Duration elapsed = Duration.between(startBenef, endB);   long totalSeconds = elapsed.getSeconds();   long minutes = totalSeconds / 60;  long secondsPart = totalSeconds % 60;   long millis = elapsed.toMillis();  
                      	   LOGGER.info("Benef Processing took {} min {} sec ({} ms)", minutes, secondsPart, millis);
                        }/* End agence get Benef */
                    }  /* End detail Get Agence */
                	Instant endBB = Instant.now();
               	   Duration elapsed = Duration.between(startBB, endBB);   long totalSeconds = elapsed.getSeconds();   long minutes = totalSeconds / 60;  long secondsPart = totalSeconds % 60;   long millis = elapsed.toMillis();  
                LOGGER.info("Agence  Processing took {} min {} sec ({} ms)", minutes, secondsPart, millis);
                }else {
                	//System.err.println("detail.get agence is null");
                	LOGGER.info("Detail.get Agences is null");
                }
            }
        }/* END declaration get detail */
    	
    //  removed 22/05/25	Instant endDecDetail = Instant.now();
    //  removed 22/05/25	   Duration elapsedDecDetail = Duration.between(startDecDetail, endDecDetail);   long totalSecondsDecDetail = elapsedDecDetail.getSeconds();   long minutesDecDetail = totalSecondsDecDetail / 60;  long secondsPartDecDetail = totalSecondsDecDetail % 60;   long millisDecDetail = elapsedDecDetail.toMillis();  
    //  removed 22/05/25	   LOGGER.info("DecDetail Processing took {} min {} sec ({} ms)", minutesDecDetail, secondsPartDecDetail, millisDecDetail);
    	
   	Instant startDecObjectMapper = Instant.now(); 
   	   ObjectMapper objectMapper = new ObjectMapper();

    	
    	String montantByMonnaieJson = "{}"; // Default empty JSON
    	String beneficiairesByAgenceJson = "{}";
    	try {
    	    montantByMonnaieJson = objectMapper.writeValueAsString(montantByMonnaie);
    	    beneficiairesByAgenceJson = objectMapper.writeValueAsString(beneficiairesByAgence);
    	} catch (Exception e) {
    	    LOGGER.info("Error converting montantByMonnaie to JSON", e);
    	}
    	
    	declaration.setTotalContreValeur(totalContreValeur);
    	declaration.setMontantByMonnaie(montantByMonnaieJson);
    	// Set the total number of beneficiaires **after** the loop
    	declaration.setNbrBeneficiaire(totalBeneficiaires);
    	// Truncate if JSON exceeds DB limit (2500 chars)
    	int maxLength = 3500;
    	// Store truncated version in VARCHAR2(2500)
    	if (beneficiairesByAgenceJson.length() > maxLength) {
    	    declaration.setBeneficiairesByAgence(beneficiairesByAgenceJson.substring(0, maxLength));
    	} else {
    	    declaration.setBeneficiairesByAgence(beneficiairesByAgenceJson);
    	}
    	// removed 29/7/25 declaration.setBeneficiairesByAgence(beneficiairesByAgenceJson);
    	// Store full version in new CLOB field
    	// removed 30/7/25 declaration.setBeneficiairesByAgenceFull(beneficiairesByAgenceJson);    //  added 29/7/25 
    	declaration.setDateDeclaration(decDateArreter);
    	declaration.setDateTimeUpDeclaration(LocalDateTime.now());
    	
		/*
		 * declaration.setEnvoi(totalBeneficiaires)
		 * declaration.setFilename(beneficiairesByAgenceJson)
		 * declaration.setNewFilename(beneficiairesByAgenceJson)
		 * declaration.setNumUpload(numUpload)
		 * 
		 */
    //  removed 22/05/25	Instant endDecObjectMapper = Instant.now();
    //  removed 22/05/25   Duration elapsedDecObjectMapper = Duration.between(startDecObjectMapper, endDecObjectMapper);   long totalSecondsDecObjectMapper = elapsedDecObjectMapper.getSeconds();   long minutesDecObjectMapper = totalSecondsDecObjectMapper / 60;  long secondsPartDecObjectMapper = totalSecondsDecObjectMapper % 60;   long millisDecObjectMapper = elapsedDecObjectMapper.toMillis();  
    	//  removed 22/05/25LOGGER.info("DecObjectMapper Processing took {} min {} sec ({} ms)", minutesDecObjectMapper, secondsPartDecObjectMapper, millisDecObjectMapper);
    }
    
	private void updateProgress() {
        if (totalBeneficiairesProgress > 0) {
            progressPercentage = (int) ((processedBeneficiaires * 100.0) / totalBeneficiairesProgress);
            currentStatus = "Processing beneficiaire " + processedBeneficiaires + " of " + totalBeneficiairesProgress;
         //  System.err.println("progress percent: "+progressPercentage); System.err.println("current stat: "+currentStatus); 
            // Log progress every 100 beneficiaires or at key points
            if (processedBeneficiaires % 100 == 0 || processedBeneficiaires == totalBeneficiairesProgress) {
                LOGGER.info("Progress: {}% ({}/{})", progressPercentage, processedBeneficiaires, totalBeneficiairesProgress);
            }
        }
    }

	private boolean isTuteurValid(Tuteur tuteur) {
        if (tuteur == null) {
            return false;
        }
        // Check if mandatory fields of Tuteur are not null or empty
        return tuteur.getNinTuteur() != null && !tuteur.getNinTuteur().isEmpty();
          //  && tuteur.getNomTuteur() != null && !tuteur.getNomTuteur().isEmpty()   removed 16/02/25
          //  && tuteur.getPrenomTuteur() != null && !tuteur.getPrenomTuteur().isEmpty();
    }
    
    
    private void validateEntete(Entete entete, List<String> errors,String codeOrg,List<String> lowErrors,Declaration declaration) {
        //System.err.println("validate entete");
    	if (entete == null) {
    		errors.add("X CRTICAL : L'élément Entete est manquant");      //  removed 16/6/25  lowErrors.add("! WARNING : L'élément Entete est manquant");
    		declaration.setFieldColor("Entete", "red"); // full entete missing
    		addStatusDec(declaration, "METIER");
            declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "Entete_vide"));    
            declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
            return;
        }
        
        // Validation DateArrete
        //String dateArrete = entete.getDateArrete();   999999999999999999999999999
        LocalDate dateArrete = entete.getDateArrete();  
        if (dateArrete != null && dateArrete.isAfter(LocalDate.now())) {
        	 errors.add("X CRTICAL : Date Arrete ne peut pas être future: " + dateArrete.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))); // removed 16/6/25  lowErrors.add("! WARNING : Date Arrete ne peut pas être future: " + dateArrete.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        	 declaration.setFieldColor("DateArrete", "red");
        	 //declaration.setColor("red");
             addStatusDec(declaration, "METIER");
             declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "DateArrete"));    
             declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
             
                
           
        }
		/*  removed when date is now of type LocalDAte
		 * 
		 * if (ente != null) { dateArrete = dateArrete.trim(); if
		 * (!isValidDate(dateArrete)) { errors.add("Format de Date Arrete invalide: " +
		 * dateArrete); } else if (isFutureDate(dateArrete)) {
		 * errors.add("Date Arrete ne peut pas être future: " + dateArrete); } }
		 */
        
        // Validation EtablissementDeclarant
        String etablissement = entete.getEtablissementDeclarant();
        //System.err.println("etablis: "+etablissement);
        if (etablissement != null) {
            etablissement = etablissement.trim();
            if (etablissement.length() != 3) {
                //errors.add("Etablissement Declarant doit avoir 3 caractères");
            }
            
            if(! etablissement.equalsIgnoreCase(codeOrg)) {
            	//System.err.println("not equal code org: "+codeOrg);
            	lowErrors.add(String.format("! WARNING : L'établissement déclarant est : %s mais l'utilisateur appartient à l'établissement %s", etablissement, codeOrg));
            	declaration.setFieldColor("EtablissementDeclarant", "orange");
            	addStatusDec(declaration, "N");
                declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "etablissement"));    
                declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
            }
        }
    }
    
    private String validateDetails(Collection<Detail> collection, List<String> errors) {
        if (collection == null || collection.isEmpty()) {
            errors.add("X CRITICAL ERROR: L'élément <Details> est manquant dans le fichier XML.");
            
            return "x";
        }
         return "o";
		/*
		 * for (Detail detail : details) { validateAgences(detail.getAgences(), errors);
		 * // Validate Agences inside Details }
		 */
    }

    private void validateAgences(Collection<Agence> agences, List<String> errors, Declaration declaration) {
        if (agences == null || agences.isEmpty()) {
            errors.add("X CRITICAL ERROR: L'élément <Agence> est manquant dans le fichier XML.");
            declaration.setFieldColor("Agence", "red");
        	addStatusDec(declaration, "METIER");
            declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "agence_vide"));    
            declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
            return;
        }

		/*
		 * for (Agence agence : agences) {
		 * validateBeneficiairesExist(agence.getBeneficiaires(), agence.getCodeAgence(),
		 * errors); }
		 */
    }
    
    private void validateAgence(Agence agence, List<String> errors,List<String> lowErrors,String id_organisme, Declaration declaration,String codeOrg) {
        // Validation CodeAgence
        String codeAgence = agence.getCodeAgence();
        agence.setOriginCodeAgence(codeAgence);
        //System.err.println("id organisme: "+id_organisme);
     // Fetch validation rules for CodeAgence
        List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("CodeAgence");

        if (!rules.isEmpty()) {
            for (ValidationRuleEntity rule : rules) {
                JsonNode ruleJson = parseJson(rule.getValidationRule());

                if (ruleJson == null) {
                    //lowErrors.add("Erreur: la règle JSON pour CodeAgence est invalide.");
                    continue;
                }
String level=rule.getValidationLevel();
                int expectedLength = ruleJson.has("length") ? ruleJson.get("length").asInt() : 6;
                String regexPattern = ruleJson.has("regex") ? ruleJson.get("regex").asText() : "^[0-9]{6}$";
                String defaultValue = ruleJson.has("defaultValue") ? ruleJson.get("defaultValue").asText() : "000000";
                String errorMessage = ruleJson.has("errorMessage") ? ruleJson.get("errorMessage").asText() : "! WARNING : CodeAgence invalide.";
//System.err.println("expected length: "+expectedLength); System.err.println("regex : "+regexPattern);System.err.println("default val: "+defaultValue);System.err.println("eror message: "+errorMessage);
                boolean checkDb = ruleJson.has("checkDB") && ruleJson.get("checkDB").asBoolean();
                
                boolean checkAgence = ruleJson.has("checkAgence") && ruleJson.get("checkAgence").asBoolean();
                boolean usedLength = ruleJson.has("usedLength") && ruleJson.get("usedLength").asBoolean();
                boolean usedRegex = ruleJson.has("usedRegex") && ruleJson.get("usedRegex").asBoolean();
                if (!checkAgence) {
                    // Skip validation if checkAgence is false
                	LOGGER.info("Agence validation skipped");
                    continue;
                }
                Set<String> orgUsed = new HashSet<>();
                if (ruleJson.has("orgUsed")) {
                    for (JsonNode orgNode : ruleJson.get("orgUsed")) {
                        orgUsed.add(orgNode.asText());
                    }
                }
                boolean isInvalid = false;
                if (codeAgence != null) {
                    codeAgence = codeAgence.trim();
                 // DB check if enabled in rule
                    if (checkDb && !agenceBanqueService.isValidCodeAgence(codeAgence)) {
                        // removed  29/6/25 lowErrors.add("! WARNING : CodeAgence " + codeAgence + " n'existe pas .");
                    	LOGGER.info("Le Code Agence " + codeAgence + " n'existe pas .");
                        addError(level, "Le Code Agence " + codeAgence + " n'existe pas .", errors, lowErrors);
                        isInvalid = true;
                    }
                    // Check length
                    if (usedLength && codeAgence.length() != expectedLength) {
                        
                    	//  ***************   removed 29+/6/25 lowErrors.add(errorMessage + " Longueur attendue: " + expectedLength);
                    	LOGGER.info(errorMessage + " Longueur attendue: " + expectedLength);
                    	addError(level, errorMessage + " Longueur attendue: " + expectedLength, errors, lowErrors);
                    	isInvalid = true;
						/*
						 * declaration.setFieldColor("agence", "orange"); addStatusDec(declaration,
						 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
						 * getStatusDecDescription(), "agence_length"));
						 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
						 */
                    }

                    // Check regex pattern
                    if (usedRegex && !codeAgence.matches(regexPattern)) {
                    	LOGGER.info(errorMessage + " Format attendu: " + expectedLength);
                    	// lowErrors.add(errorMessage + " Format attendu: " + regexPattern);
                    	addError(level, errorMessage + " Format attendu: " + regexPattern, errors, lowErrors);
                    	isInvalid = true;
						/*
						 * declaration.setFieldColor("agence", "orange"); addStatusDec(declaration,
						 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
						 * getStatusDecDescription(), "agence_regex"));
						 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
						 */
                    }
                    
                //  **Comparaison avec id_organisme**
                    if (usedLength && codeAgence.length() >= 3) { // Vérifier que codeAgence est assez long                  ************************** **************   usedLength added 14/10/25
                    	
                    	if (orgUsed.contains(codeOrg)) {
                            // If the provided id_organisme is in orgUsed: check first 3 digits
                    		//LOGGER.info("code ORG: "+codeOrg+", is in the set --> we fetch the first THREE");
                            String firstThree = codeAgence.substring(0, 3);
                            
                            if (!codeOrg.equalsIgnoreCase(firstThree)) {
                                addError(level,
                                    String.format("Le code BANK (%s) n'est pas egale a l'organisme (%s).",
                                        firstThree, codeOrg),
                                    errors, lowErrors);
                                isInvalid = true;
                                LOGGER.info("code ORG: "+codeOrg+", is in the set --> we fetch the first THREE");
                            }
                    	}else {
                    		LOGGER.info("code ORG: "+codeOrg+", is not in the set --> we fetch substring(2, 4)");
                    		if (codeAgence.length() >= 4) {
                    			String extractedCodeOrganisme = codeAgence.substring(2, 4); //
                                //System.err.println("agence extracted rule not null: "+extractedCodeOrganisme);
                                
                        		if (!extractedCodeOrganisme.equalsIgnoreCase(id_organisme)) {
                                    String errorMessage1 = String.format("Le code organisme extrait du Code Agence \"%s\" (%s) est différent du code organisme attendu (%s).",
                                        codeAgence, extractedCodeOrganisme, id_organisme
                                    );
                                    //System.err.println("agence not equal rule nit null , id: "+id_organisme);
                                    //System.err.println(errorMessage1);
                                    
                                    //lowErrors.add(errorMessage1);
                                    addError(level, errorMessage1, errors, lowErrors);
                                    isInvalid = true;
        							/*
        							 * declaration.setFieldColor("agence", "orange"); addStatusDec(declaration,
        							 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
        							 * getStatusDecDescription(), "agence_ORG"));
        							 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
        							 */
                                }
                    		}
                    		
                    		
                    	}
                        
                    } else if (usedLength && codeAgence.length() < 3) {  //                                               *********************** **************   usedLength added 14/10/25
                        //lowErrors.add("Impossible d'extraire le code organisme du CodeAgence: " + codeAgence);
                        addError(level, "Impossible d'extraire le code organisme du Code Agence: " + codeAgence, errors, lowErrors);
                        LOGGER.info("Impossible d'extraire le code organisme du Code Agence: " + codeAgence);
                        isInvalid = true;
						/*
						 * declaration.setFieldColor("agence", "orange"); addStatusDec(declaration,
						 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
						 * getStatusDecDescription(), "agence_length4"));
						 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
						 */
                    }

                } else {
                   // lowErrors.add("! WARNING : CodeAgence est null ");// removed 26/6/25  , attribution de la valeur par défaut: " + defaultValue);
                    addError(level, "Le Code Agence est null .", errors, lowErrors);
                    LOGGER.info("Le Code Agence est null .");
                	isInvalid = true;
                    agence.setCodeAgence(defaultValue);
                    
					/*
					 * declaration.setFieldColor("agence", "orange"); addStatusDec(declaration,
					 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
					 * getStatusDecDescription(), "agence_vide"));
					 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
					 */
                }
                
             //  If anything was invalid, assign default value
                if (isInvalid) {
                    //lowErrors.add("! WARNING : CodeAgence invalide"); // removed 26/6/25, attribution de la valeur par défaut: " + defaultValue);
                    addError(level, "Le Code Agence est invalide: "+agence.getOriginCodeAgence(), errors, lowErrors);
                	agence.setCodeAgence(defaultValue);
                	if ("H".equalsIgnoreCase(level)) {
                		// removed 29/6/25 declaration.setFieldColor("Agence", "red");
                		agence.setColorAgence("red");
                	}else {
                		// removed 29/6/25 declaration.setFieldColor("Agence", "orange");
                		agence.setColorAgence("orange");
                	}
                    //declaration.setFieldColor("Agence", "orange");
                	addStatusDec(declaration, "N");
                    declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "agence"));    
                    declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
                }
            }
        } else {
            // No rules found, apply default length check and default value
        	LOGGER.info("No rules found for validating Agence");
        	
        /*	boolean isInvalid = false;   removed 19/7/25 
        	if (codeAgence != null) {
        		codeAgence = codeAgence.trim();

                //  Always check DB in fallback
                if (!agenceBanqueService.isValidCodeAgence(codeAgence)) {
                    lowErrors.add("! WARNING : Le Code Agence " + codeAgence + " n'existe pas .");
                    //addError(id_organisme, codeAgence, errors, lowErrors)
                    isInvalid = true;
                }
                // check length
                if (codeAgence.length() != 6 || !codeAgence.matches("^[0-9]{6}$")) {
                    lowErrors.add("! WARNING : Code Agence invalide ou absent "); // removed 26/6/25, valeur par défaut appliquée.");
					
					 * agence.setCodeAgence("000000"); declaration.setFieldColor("Agence",
					 * "orange"); addStatusDec(declaration, "N");
					 * declaration.setStatusDecDescription(appendToStatusDesc(declaration.
					 * getStatusDecDescription(), "agence"));
					 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
					 
                    isInvalid = true;
                }
            //  **Comparaison avec id_organisme**
                if (codeAgence.length() >= 4) { // Vérifier que codeAgence est assez long
                    String extractedCodeOrganisme = codeAgence.substring(2, 4); //
                    //System.err.println("extracted: "+extractedCodeOrganisme);
                    if (!extractedCodeOrganisme.equalsIgnoreCase(id_organisme)) {
                        String errorMessage = String.format("! WARNING : Le code organisme extrait du CodeAgence \"%s\" (%s) est différent du code organisme attendu (%s).",
                            codeAgence, extractedCodeOrganisme, id_organisme
                        );
                        //System.err.println("not equal, id: "+id_organisme);
                        //System.err.println(errorMessage);
                        lowErrors.add(errorMessage);
						
						 * declaration.setFieldColor("Agence", "orange"); addStatusDec(declaration,
						 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
						 * getStatusDecDescription(), "agence_ORG"));
						 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
						 
                        isInvalid = true;
                    }
                } else {
                    lowErrors.add("! WARNING : Impossible d'extraire le code organisme du CodeAgence car la longueur est < 4: " + codeAgence);  // modified 15/4/25
					
					 * declaration.setFieldColor("Agence", "orange"); addStatusDec(declaration,
					 * "N"); declaration.setStatusDecDescription(appendToStatusDesc(declaration.
					 * getStatusDecDescription(), "agence_ORG"));
					 * declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
					 
                    isInvalid = true;
                }
                
        	}else {
                lowErrors.add("! WARNING : CodeAgence est null.");
                isInvalid = true;
                agence.setCodeAgence("000000");
            }
            
        	if (isInvalid) {
                agence.setCodeAgence("000000");
                //declaration.setFieldColor("Agence", "orange");
                agence.setColorAgence("orange");
            	
                addStatusDec(declaration, "N");
                declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "agence"));
                declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
            }
   removed 19/7/25      */ 
        	
        }
        
		/*
		 * if (codeAgence != null) { codeAgence = codeAgence.trim(); if
		 * (codeAgence.length() != 6) {
		 * errors.add("Code Agence doit contenir 6 caractères: " + codeAgence); }else {
		 * // Extract the two middle characters (positions 3 & 4, 0-based index) String
		 * extractedCode = codeAgence.substring(2, 4);
		 * 
		 * System.err.println("validate agence id organisme: " + id_organisme);
		 * System.err.println("Extracted CodeAgence part: " + extractedCode);
		 * 
		 * // Compare with id_organisme if (!extractedCode.equals(id_organisme)) {
		 * errors.add("Mismatch: Les caractères 3 et 4 du CodeAgence (" + extractedCode
		 * + ") ne correspondent pas à id_organisme (" + id_organisme + ")."); } } }else
		 * { errors.add("CodeAgence ne peut pas être null.");
		 * agence.setCodeAgence("000000"); }
		 */
         
    }
    
    public boolean validateAgenceBanqueDB(String codeAgence) {
    	return agenceBanqueService.isValidCodeAgence(codeAgence);
    }

    private void validateBeneficiairesExist(Collection<Beneficiaire> beneficiaires, String codeAgence, List<String> errors,Declaration declaration) {
        if (beneficiaires == null || beneficiaires.isEmpty()) {
            errors.add(String.format("X CRITICAL ERROR: L'élément <Beneficiaires> est manquant pour l'agence %s.", codeAgence));
            declaration.setFieldColor("Beneficiaires", "red");
        	addStatusDec(declaration, "METIER");
            declaration.setStatusDecDescription(appendToStatusDesc(declaration.getStatusDecDescription(), "benef_vide"));    
            declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
            return;
        }
    }
 

    private boolean isFutureDate(String dateStr) {
        if (dateStr == null) return false;
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

        try {
            LocalDate inputDate = LocalDate.parse(dateStr.trim(), formatter);
            return inputDate.isAfter(LocalDate.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }       
        
        private void validateBeneficiaire(Beneficiaire benef, List<String> errors, LocalDate naissanceDate, LocalDate octroiDate,List<String> lowErrors) {
           
        	// Validation NIN
            String nin = benef.getNinBeneficiaire();
            if (nin != null) {
                nin = nin.trim();
                if (nin.length() != 18) {
                   // errors.add("NIN Beneficiaire doit contenir 18 caractères: " + nin);
                }
                
               // validateField("NIN Beneficiaire", nin, errors, lowErrors);
				/*
				 * String ruleJson =
				 * validationRuleService.getValidationRuleJson("NINBeneficiaire"); // Fetch rule
				 * String level = validationRuleService.getValidationLevel("NINBeneficiaire");
				 * // 'H' or 'L'
				 * 
				 * if (ruleJson != null) { ValidationRule rule = parseValidationRule(ruleJson);
				 * 
				 * if (rule.getLength() != null && nin.length() != rule.getLength()) {
				 * addError(level,
				 * String.format("NIN Beneficiaire doit contenir %d caractères: %s",
				 * rule.getLength(), nin), errors, lowErrors); } }
				 */
                
            }
            
            // Validation Numéro Passeport
            String passport = benef.getNumeroPassport();
            if (passport != null) {
                passport = passport.trim();
                if (passport.length() != 9) {
                    errors.add("Numero Passport doit contenir 9 caractères: " + passport);
                }
            }
        	
        	// 1. Validation basique des dates (format et présence)
            
              //boolean isValidOctroi = validateDate(benef.getDateOctroiChange(), "Date Octroi Change", errors);  99999999999999999999999999999999999999
        
            //   boolean isValidAllez = validateDate(benef.getDateAllez(), "Date Allez", errors);  999999999999999999999999999999    les date ne sont plus des string
            //   boolean isValidRetour = validateDate(benef.getDateRetour(), "Date Retour", errors);  99999999999999999999999999999
           //boolean isValidNaissance = validateDate(benef.getDateNaissanceBeneficiaire(), "Date Naissance", errors);   999999999999999999999999999999999

            // Si une date est invalide, on arrête les validations supplémentaires
     //      if (!isValidOctroi || !isValidAllez || !isValidRetour) return;********************************************************  revoir

            // Conversion en LocalDate
      //      LocalDate octroiDate = parseDate(benef.getDateOctroiChange().trim(),errors,"Date Octroi Change");
            // LocalDate allezDate = parseDate(benef.getDateAllez().trim(),errors,"Date Allez");  9999999999999999999999999999999999999999999999
            // LocalDate retourDate = parseDate(benef.getDateRetour().trim(),errors,"Date Retour"); 99999999999999999999999999999999999999999999
            
       //     LocalDate naissanceDate = parseDate(benef.getDateNaissanceBeneficiaire(), errors, "Date Naissance");
           
         // If any date is null (invalid), stop further validation
      
			/*
			 * if (octroiDate == null || allezDate == null || retourDate == null) { return;
			 * }
			 */

            // 2. Validation DateOctroiChange < DateAllez et DateRetour
            if (octroiDate != null && benef.getDateAllez() != null) {  
	            if (octroiDate.isAfter(benef.getDateAllez()) || octroiDate.isEqual(benef.getDateAllez())) {
	                errors.add("Date Octroi Change doit être antérieure à Date Allez");
	            }
            }

            if (octroiDate != null && benef.getDateRetour() != null) {
	            if (octroiDate.isAfter(benef.getDateRetour()) || octroiDate.isEqual(benef.getDateRetour())) {
	                errors.add("Date Octroi Change doit être antérieure à Date Retour");
	            }
            }

            // 3. Validation DateAllez < DateRetour avec 3 jours d'écart
            if (benef.getDateAllez() != null && benef.getDateRetour() != null) {
	            if (benef.getDateAllez().isAfter(benef.getDateRetour())) {
	                errors.add("Date Allez doit être antérieure à Date Retour");
	            } else {
	                long joursDifference = ChronoUnit.DAYS.between(benef.getDateAllez(), benef.getDateRetour());
	                if (joursDifference < 4) {
	                    errors.add("Date Retour doit être au moins 4 jours après Date Allez");
	                }
	            }
            }
            
         //  Validation : DateNaissance doit être avant toutes les autres dates
           // System.err.println("before naissance: "+naissanceDate);
            if (naissanceDate != null) {
            	//System.err.println("naissance not null");
            	if (octroiDate != null && naissanceDate.isAfter(octroiDate)) {
                    errors.add("Date Naissance doit être antérieure à Date Octroi Change.");
                   // System.err.println(" naissance after octroi");
                }
                if (benef.getDateAllez() != null && naissanceDate.isAfter(benef.getDateAllez())) {
                    errors.add("Date Naissance doit être antérieure à Date Allez.");
                   // System.err.println("naissance after allez");
                }
                if (benef.getDateRetour() != null && naissanceDate.isAfter(benef.getDateRetour())) {
                    errors.add("Date Naissance doit être antérieure à Date Retour.");
                   // System.err.println("naissance after retour");
                }
                
                
                
                
            }
        }

        // Méthode de validation basique (format et présence uniquement)
        private boolean validateDate(String dateValue, String fieldName, List<String> errors) {
            if (dateValue == null || dateValue.trim().isEmpty()) {
                errors.add(fieldName + " est requis");
                return false;
            }
            
            String trimmedDate = dateValue.trim();
            if (!isValidDate(trimmedDate)) {
                errors.add(fieldName + " format invalide (JJ/MM/AAAA requis) : " + trimmedDate);
                return false;
            }
            return true;
        }
        
        private boolean isValidDate(String dateStr) {
            List<String> tempErrors = new ArrayList<>(); // Temporary list to avoid adding errors
            return parseDate(dateStr, tempErrors, "Validation Check") != null;
        }


        // Méthode de parsing
        private LocalDate parseDate(String dateStr, List<String> errors, String fieldName) {
            if (dateStr == null || dateStr.trim().isEmpty()) {
                errors.add(fieldName + " is missing.");
                return null;
            }

            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
                return LocalDate.parse(dateStr.trim(), formatter);
            } catch (Exception e) {
                errors.add("Invalid date format for " + fieldName + ": " + dateStr + " (Expected format: dd/MM/yyyy)");
                return null;
            }
        }
        
               
               
		/*
		 * private LocalDate parseDate(String dateStr) { DateTimeFormatter formatter =
		 * DateTimeFormatter.ofPattern("dd/MM/uuuu")
		 * .withResolverStyle(ResolverStyle.STRICT); return LocalDate.parse(dateStr,
		 * formatter); }
		 */

        
        
        private void validateBeneficiaireAge(Beneficiaire beneficiaire, List<String> errors,int age) {
           
                    if (age < 18 && beneficiaire.getTuteur() == null) {
                    	errors.add(String.format(
                    	        "Beneficiaire %s avec le NIN %s is under 18 years old and the Tuteur is not provided.",
                    	        beneficiaire.getNomBeneficiaire(),
                    	        beneficiaire.getNinBeneficiaire()
                    	    ));
                    	}           
        }
        
        private int calculateAge(LocalDate birthDate, LocalDate referenceDate) {
            return Period.between(birthDate, referenceDate).getYears();
        }
        
        private void validateMontant(Beneficiaire beneficiaire, int age, List<String> errors) {
            
        	if (age < 0) {
                //errors.add("Cannot validate montant: Age could not be determined.");
        		errors.add(String.format("Impossible de valider le montant pour le bénéficiaire %s avec le NIN %s : l'âge n'a pas pu être déterminé.",  
        				beneficiaire.getNomBeneficiaire(), beneficiaire.getNinBeneficiaire()));  
                return; // Stop validation
            }

        	if ("EUR".equals(beneficiaire.getMonnaie()) && beneficiaire.getMontant() != null) {
                BigDecimal montant = beneficiaire.getMontant();

                if (age < 18 && montant.compareTo(BigDecimal.valueOf(300)) > 0) {
                   // errors.add(String.format("Le bénéficiaire %s avec le NIN %s a moins de 18 ans, le montant doit être de 300 EUR au Max.",  
                    //  removed 6/4/25  ****************		beneficiaire.getNomBeneficiaire(), beneficiaire.getNinBeneficiaire()));  
                } else if (age >= 18 && montant.compareTo(BigDecimal.valueOf(750)) > 0) {
                 //   errors.add(String.format("Le bénéficiaire %s avec le NIN %s a 18 ans ou plus, le montant doit être de 750 EUR au Max.",  
                       // removed 6/4/25  ***************** beneficiaire.getNomBeneficiaire(), beneficiaire.getNinBeneficiaire()));  
                }
            }
        }
        
        
        public void validateField(String fieldName, String fieldValue,List<String> businessErrors,List<String> lowErrors) {
			/*
			 * if (fieldValue == null || fieldValue.trim().isEmpty()) { return; // Skip
			 * validation if field is null or empty }
			 */
        	
        	// Get validation level (H or L)
            String level = validationRuleService.getValidationLevel(fieldName);  
//System.err.println("validat field : "+fieldName+" value: "+fieldValue);
        	 
        	 // If the field is missing, still validate it based on the level
        	    if (fieldValue == null || fieldValue.trim().isEmpty()) {
        	        addError(level, String.format("%s est requis mais est manquant.", fieldName), businessErrors, lowErrors);
        	        return; // Don't continue further validation since the value is missing
        	    }
        	
        	
            // Fetch JSON validation rule for this field
            String jsonRule = validationRuleService.getValidationRuleJson(fieldName); 
            //System.err.println("validate field json rule: "+jsonRule);
            ValidationRule rule = parseValidationRule(jsonRule);

            if (rule != null) {
            	 // Check length constraint
                if (rule.getLength() != null && fieldValue.length() != rule.getLength()) {
                    addError(level, String.format("%s doit contenir exactement %d caractères: %s", fieldName, rule.getLength(), fieldValue), businessErrors, lowErrors);
                }

                // Check regex constraint
                if (rule.getRegex() != null && !fieldValue.matches(rule.getRegex())) {
                    addError(level, String.format("%s format invalide: %s", fieldName, fieldValue), businessErrors, lowErrors);
                }

                // Check min/max (for numbers)
                if (rule.getMin() != null || rule.getMax() != null) {
                    try {
                        BigDecimal value = new BigDecimal(fieldValue);
                        if (rule.getMin() != null && value.compareTo(BigDecimal.valueOf(rule.getMin())) < 0) {
                            addError(level, String.format("%s doit être supérieur ou égal à %d", fieldName, rule.getMin()), businessErrors, lowErrors);
                        }
                        if (rule.getMax() != null && value.compareTo(BigDecimal.valueOf(rule.getMax())) > 0) {
                            addError(level, String.format("%s ne doit pas dépasser %d", fieldName, rule.getMax()), businessErrors, lowErrors);
                        }
                    } catch (NumberFormatException e) {
                        addError(level, String.format("%s n'est pas un nombre valide: %s", fieldName, fieldValue), businessErrors, lowErrors);
                    }
                }
            
            }
        }
        
        private ValidationRule parseValidationRule(String jsonRule) {
            try {
            	//System.err.println("json rule parse Validation: "+jsonRule);
            	return objectMapper.readValue(jsonRule, ValidationRule.class);
            } catch (Exception e) {
                //e.printStackTrace();
            	LOGGER.info("Exception in parseValidationRule: "+e.getMessage());
                return null;
            }
        }

        private void addError(String level, String errorMessage,List<String> businessErrors,List<String> lowErrors) {
            //System.err.println("add error: "+level+" error messa : "+errorMessage );
        	if ("H".equals(level)) {
                businessErrors.add(errorMessage);
            } else {
                lowErrors.add(errorMessage);
            }
        }
        
        private void addErrorValidService(String level, String message, List<String> businessErrors, List<String> lowErrors,String ninBeneficiaire) {
        	//System.err.println("inside add error message: "+message);
        	String fullMessage = String.format("Bénéficiaire NIN %s - %s", ninBeneficiaire, message);
        	//System.err.println("inside add error full message: "+fullMessage);
        	if ("H".equals(level)) {
        		businessErrors.add("X CRITICAL ERROR: " + fullMessage);
                // businessErrors.add(fullMessage);  //message);
            } else {
            	lowErrors.add("! WARNING: " + fullMessage);
                  //lowErrors.add(fullMessage);
            }
        }
        
        
        private boolean handleTuteurValidation(Beneficiaire beneficiaire, List<String> businessErrors, List<String> lowErrors, int age, Map<String, Tuteur> tuteurCache) {
        	LOGGER.info("Handle Tuteur validation...");
        	boolean tuteurIsMandatory = false;
        	Tuteur tuteur = beneficiaire.getTuteur();
            //System.err.println("alc service handle tuteur with beneficiaire nin: " + beneficiaire.getNinBeneficiaire() + " and Tuteur: " + tuteur);

            // 🚀 Step 1: Check if Tuteur is mandatory (e.g., minor beneficiary)
            // (Fetch rules only once)
        	LOGGER.info("Check if Tuteur is mandatory");
            List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("Tuteur");
            //boolean tuteurIsMandatory = false;
            ValidationRuleEntity mandatoryRule = null;  // Track the triggering rule
            String levelTuteur="L";
            if (rules != null) {
                for (ValidationRuleEntity rule : rules) {
                    JsonNode ruleJson = parseJson(rule.getValidationRule());
                    levelTuteur=rule.getValidationLevel();
                    if (ruleJson != null && ruleJson.has("mandatoryIf")) {
                        JsonNode mandatoryIf = ruleJson.get("mandatoryIf");
                        if (mandatoryIf.has("age")) {
                            String ageCondition = mandatoryIf.get("age").asText();
                            if (evaluateAgeCondition(age, ageCondition)) {
                            	LOGGER.info("Handle Tuteur validation, Tuteur is mandatory with rule level: "+rule.getValidationLevel());
                            	tuteurIsMandatory = true;
                                mandatoryRule = rule;  //  Save this rule for later (for level!)
                                break; // If any rule says Tuteur is mandatory, no need to check further
                            }
                        }
                    }
                }
            }

            // 🚀 Step 2: If Tuteur is missing but mandatory, add error and exit
            if (tuteurIsMandatory && tuteur == null) {
            	String validationLevel = (mandatoryRule != null && mandatoryRule.getValidationLevel() != null) ? mandatoryRule.getValidationLevel() : "H";  // fallback if no level found
            	    //System.err.println("Tuteur is mandatory but missing — adding error with level: " + validationLevel);
            	    LOGGER.info("Tuteur is mandatory but missing — adding error with level: " + validationLevel);
            	    addErrorValidService(validationLevel,  String.format("Le Tuteur est obligatoire pour les bénéficiaires mineurs (âge : %d ans).",age), businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
            	    beneficiaire.setTuteur(null);
            	   // addStatus(beneficiaire, "METIER");
                   // beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Tuteur_vide"));
                   // beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    
                    if ("H".equalsIgnoreCase(validationLevel)) {
            	        beneficiaire.setFieldColor("Tuteur", "red");
            	        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "Tuteur_vide"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));

            	    } else if ("L".equalsIgnoreCase(validationLevel)) {
            	        beneficiaire.setFieldColor("Tuteur", "orange");
            	        beneficiaire.setFieldColor("TuteurText", "mandatoryL");  // ex: « obligatoire mais niveau L »
            	    }
                    
                    // removed 14/7/25  beneficiaire.setFieldColor("Tuteur", "red");  // added 9/7/25 
                return tuteurIsMandatory;
            }

            // 🚀 Step 3: If Tuteur is not required and missing, skip validation
            if (tuteur == null) {
                //System.err.println("Tuteur not required and missing — skipping.");
                LOGGER.info("Tuteur not required and missing — skipping.");
                beneficiaire.setTuteur(null);
                tuteurIsMandatory=false;
                return tuteurIsMandatory;
            }

            // 🚀 Step 4: If Tuteur exists, collect fields
            Map<String, String> tuteurFields = new HashMap<>();
           // System.err.println("alc service handle tuteur not null, nin: " + trimOrNull(tuteur.getNinTuteur()));
            tuteurFields.put("NinTuteur", trimOrNull(tuteur.getNinTuteur()));
            tuteurFields.put("NomTuteur", trimOrNull(tuteur.getNomTuteur()));
            tuteurFields.put("PrenomTuteur", trimOrNull(tuteur.getPrenomTuteur()));

            // 🚀 Step 5: Validate dynamically
            //boolean isValidTuteur = isTuteurValidRules(tuteur, tuteurFields, age, businessErrors, lowErrors, beneficiaire);
            boolean isValidTuteur = isTuteurValidRules(tuteur, tuteurFields, age, businessErrors, lowErrors, beneficiaire, rules);
            //System.err.println("Is valid Tuteur: " + isValidTuteur);
            LOGGER.info("Is valid Tuteur: " + isValidTuteur);
            if (isValidTuteur) {
            	if (tuteur.getNinTuteur() != null && !tuteur.getNinTuteur().trim().isEmpty()) {
                    String ninTuteur = tuteur.getNinTuteur().trim();
                    
                    if (beneficiaire.getNinBeneficiaire() != null && beneficiaire.getNinBeneficiaire().equals(tuteur.getNinTuteur())) {

                            LOGGER.info("Beneficiaire cannot be his own tuteur → NIN {}", beneficiaire.getNinBeneficiaire());
                           // beneficiaire.setTuteur(null);
                            addErrorValidService(
                                    "L",
                                    "Incohérence Tuteur : le bénéficiaire (NIN: " + beneficiaire.getNinBeneficiaire() +
                                    ") est identique au NIN du tuteur",
                                    businessErrors,
                                    lowErrors,
                                    beneficiaire.getNinBeneficiaire()
                            );
                    }
                    // Vérification du cache local d'abord :
                    // Si le même tuteur NIN a déjà été traité plus tôt dans ce fichier XML,
                    // on réutilise l'entité déjà sauvegardée → évite un double-INSERT → corrige ORA-02049
                    if (tuteurCache != null && tuteurCache.containsKey(ninTuteur)) {
                        beneficiaire.setTuteur(tuteurCache.get(ninTuteur));
                        LOGGER.info("Tuteur trouvé dans le cache local (NIN: {})", ninTuteur);
                    } else {
                        Tuteur existingTuteur = tuteurRepo.findByNinTuteur(ninTuteur);
                        if (existingTuteur != null) {
                            beneficiaire.setTuteur(existingTuteur);
                            if (tuteurCache != null) tuteurCache.put(ninTuteur, existingTuteur);
                            LOGGER.info("Tuteur existe en BD (NIN: {})", ninTuteur);
                        } else {
                            Tuteur savedTuteur = tuteurRepo.save(tuteur);
                            beneficiaire.setTuteur(savedTuteur);
                            if (tuteurCache != null) tuteurCache.put(ninTuteur, savedTuteur);
                            LOGGER.info("Tuteur non existant → SAVE et mis en cache (NIN: {})", ninTuteur);
                        }
                    }
                } else {
                    //System.err.println("Tuteur NIN is empty, removing...");
                    LOGGER.info("Tuteur is valid and not REQUIRED but NIN is empty, removing...");
                    beneficiaire.setTuteur(null);
                    beneficiaire.setFieldColor("Tuteur", "orange");  // added 14/7/25
                    beneficiaire.setFieldColor("TuteurText", "notRequiredButPresent");
                }
            } else {
                //System.err.println("Tuteur is invalid or missing fields, removing...");
                LOGGER.info("Tuteur is invalid or missing fields, removing...");
                beneficiaire.setTuteur(null);
            }
            	
            	/*
			 * if (tuteur.getNinTuteur() != null && !tuteur.getNinTuteur().trim().isEmpty())
			 * { Tuteur existingTuteur = tuteurRepo.findByNinTuteur(tuteur.getNinTuteur());
			 * if (existingTuteur != null) { beneficiaire.setTuteur(existingTuteur);
			 * LOGGER.info("Tuteur existe: " + existingTuteur); } else {
			 * beneficiaire.setTuteur(tuteurRepo.save(tuteur));
			 * LOGGER.info("Tuteur not existe ---> SAVE Tuteur"); } } else {
			 * //System.err.println("Tuteur NIN is empty, removing...");
			 * LOGGER.info("Tuteur is valid and not REQUIRED but NIN is empty, removing..."
			 * ); beneficiaire.setTuteur(null); beneficiaire.setFieldColor("Tuteur",
			 * "orange"); // added 14/7/25 beneficiaire.setFieldColor("TuteurText",
			 * "notRequiredButPresent"); } } else {
			 * //System.err.println("Tuteur is invalid or missing fields, removing...");
			 * LOGGER.info("Tuteur is invalid or missing fields, removing...");
			 * beneficiaire.setTuteur(null); }
			 */
            
          return  tuteurIsMandatory;
        }

        
        /**
         * Helper method to trim and return null if the string is empty
         */
        private String trimOrNull(String value) {
           //  removed  20/03/25   return (value == null || value.trim().isEmpty()) ? null : value.trim();
        	return (value == null) ? null : value.trim();
        }
        
        private boolean isTuteurValidRules_old(Tuteur tuteur, Map<String, String> tuteurFields,int age, List<String> businessErrors, List<String> lowErrors,Beneficiaire beneficiaire) {
           
        	 // ** Step 1: If Tuteur is missing and age < 18, validation fails**
        //    if (age < 18 && (tuteur == null || tuteurFields.isEmpty())) {
         //       return false;
         //   }
        	
		/*  removed 18/03/25
		 * 
		 * if (tuteur == null || tuteurFields.isEmpty()) { return age >= 18; // If age <
		 * 18, Tuteur must exist }
		 */
           
            // Retrieve required fields for Tuteur dynamically from DB
            //   removed  17 /03/25   String ruleJson = validationRuleService.getValidationRuleJson("Tuteur");
         // Step 1: Retrieve all rules for "Tuteur"
            List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("Tuteur");
            //System.err.println("alc service Tuteur validation rule json: "+ruleJson);
            if (rules == null ) {
                //System.err.println("Tuteur validation rule is missing in DB!");
                LOGGER.info("Tuteur validation rule is missing in DB!");
                return false;
            }

            
            /*    added 17/03/25  */
            
         // Step 2: Check if "Tuteur" is mandatory based on age
            boolean isValid = true;
            for (ValidationRuleEntity rule : rules) {
                JsonNode ruleJson = parseJson(rule.getValidationRule());
//System.err.println("rule json 1: "+ruleJson);
                if (ruleJson.has("mandatoryIf")) {
                    JsonNode mandatoryIf = ruleJson.get("mandatoryIf");
                    //System.err.println("in mandatory: "+mandatoryIf);
                    if (mandatoryIf.has("age")) {   // removed 5/5/25   && mandatoryIf.get("age").asText().equals("<18") && age < 18) {
                        // If age < 18 and Tuteur is missing, return false
                    	String ageCondition = mandatoryIf.get("age").asText(); // e.g. "<18", ">=21"
                       if (evaluateAgeCondition(age, ageCondition)) {
	                    	if (tuteur == null || tuteurFields.isEmpty()) {
	                           // System.err.println("is tuteur valid rule, tuteur is null or fields are empty");
	                            addErrorValidService(rule.getValidationLevel(), "Le Tuteur est obligatoire pour les bénéficiaires mineurs.", businessErrors, lowErrors,beneficiaire.getNinBeneficiaire());
	                        	return false;
	                        }
                       }else {
                    	   //System.err.println("first evaluate condiftion:");
                       }
                    }else {
                    	//System.err.println("tuteur is valid age ");
                    }
                }

                // Step 3: Validate required fields if Tuteur is present

                // removed 5/5/25 if (age < 18 && ruleJson.has("requiredFields") && tuteur != null) {
                
                if (ruleJson.has("requiredFields") && tuteur != null) {
                    
                	JsonNode mandatoryIf = ruleJson.get("mandatoryIf");
                    boolean shouldValidate = true;

                    if (mandatoryIf != null && mandatoryIf.has("age")) {
                        shouldValidate = evaluateAgeCondition(age, mandatoryIf.get("age").asText());
                        //System.err.println("should validate: "+shouldValidate);
                    }                   
                    
                    if (shouldValidate) {
                    	JsonNode requiredFields = ruleJson.get("requiredFields");
                       // System.err.println("is tuteur valid , required field "+requiredFields);
                    	for (JsonNode field : requiredFields) {
	                        String fieldName = field.asText();
	                        String fieldValue = tuteurFields.get(fieldName);
	                        //System.err.println("ALC service tuteur valid required field: "+fieldName);
	    					//System.err.println("ALC service tuteur vali required value: "+fieldValue);
	    					
	                        if (fieldValue == null || fieldValue.trim().isEmpty()) {
	                        	//System.err.println("ALC service tuteur valid required field: "+fieldName);
	        					//System.err.println("ALC service tuteur vali required value: "+fieldValue);
	                        	addErrorValidService(rule.getValidationLevel(), "Le champ " + fieldName + " est obligatoire pour le Tuteur car le bénéficiaire est un mineur.", businessErrors, lowErrors,beneficiaire.getNinBeneficiaire());
	                        	//  removed 18/03/25 return false; // If any required field is missing, return false
	                        	isValid = false; 
	                        }
	                    }
                    
                    }
                }
            }
            
            return  isValid;   //  removed  18/03/25 true; // Tuteur is valid if all conditions pass
            
            /*    added 17/03/25 */
            
      /*    removed  17/03/25
       * 
       *       
            JsonNode rule = parseJson(ruleJson);

            if (rule != null && rule.has("requiredFields")) {
                JsonNode requiredFields = rule.get("requiredFields");

                for (JsonNode field : requiredFields) {
                    String fieldName = field.asText();
                    String fieldValue = tuteurFields.get(fieldName);

                    if (fieldValue == null || fieldValue.trim().isEmpty()) {
                        return false; // If any required field is missing, Tuteur is invalid
                    }
                }
            }
            
         // Validate "mandatoryIf" (e.g., if age < 18, Tuteur must exist)
            if (rule.has("mandatoryIf") && rule.get("mandatoryIf").has("age")) {
                if ("<18".equals(rule.get("mandatoryIf").get("age").asText()) && age < 18) {
                    if (tuteurFields.isEmpty()) {
                        return false; // Tuteur is mandatory but missing
                    }
                }
            }
            return true;   */
    }
        
        
        private boolean isTuteurValidRules(Tuteur tuteur, Map<String, String> tuteurFields, int age, List<String> businessErrors, List<String> lowErrors, Beneficiaire beneficiaire, List<ValidationRuleEntity> rules  // 🚀 Add this
        	) {
        	    if (rules == null || rules.isEmpty()) {
        	        //System.err.println("No validation rules found for Tuteur");
        	        LOGGER.info("No validation rules found for Tuteur");
        	        return true;
        	    }

        	    boolean isValid = true;

        	    for (ValidationRuleEntity rule : rules) {
        	        JsonNode ruleJson = parseJson(rule.getValidationRule());
        	        if (ruleJson == null) {
        	            //System.err.println("Invalid JSON in DB for rule: " + rule.getValidationRule());
        	            continue;
        	        }
String level=rule.getValidationLevel();
        	        // Step 3: Only validate requiredFields if Tuteur is mandatory
        	        boolean tuteurIsMandatory = false;
        	        JsonNode mandatoryIf = ruleJson.get("mandatoryIf");
        	        if (mandatoryIf != null && mandatoryIf.has("age")) {
        	            String ageCondition = mandatoryIf.get("age").asText();
        	            tuteurIsMandatory = evaluateAgeCondition(age, ageCondition);
        	            LOGGER.info("Tuteur mandatory: "+tuteurIsMandatory+" with age rule of: "+ageCondition);
        	        }

        	        if (ruleJson.has("requiredFields") && tuteur != null && tuteurIsMandatory) {
        	            JsonNode requiredFields = ruleJson.get("requiredFields");
        	            for (JsonNode field : requiredFields) {
        	                String fieldName = field.asText();
        	                String fieldValue = tuteurFields.get(fieldName);
        	                if (fieldValue == null || fieldValue.trim().isEmpty()) {
        	                    addErrorValidService(rule.getValidationLevel(), "Le champ " + fieldName + " est obligatoire pour le Tuteur car le bénéficiaire est un mineur.", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
        	                    LOGGER.info("Le champ " + fieldName + " est obligatoire pour le Tuteur car le bénéficiaire est un mineur: "+beneficiaire.getNinBeneficiaire());
        	                    isValid = false;
        	                    
                                if ("H".equalsIgnoreCase(level)) {
                                    beneficiaire.setFieldColor(fieldName, "red");
                                    addStatus(beneficiaire, "METIER");
                                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), fieldName+"_Inva"));
                                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                                } else if ("L".equalsIgnoreCase(level)) {
                                    beneficiaire.setFieldColor(fieldName, "orange");
                                }
        	                }
        	            }
        	        }
        	    }

        	    return isValid;
        	}


        
        private boolean evaluateAgeCondition(int actualAge, String condition) {
            // Split multiple conditions by "&&"
            String[] parts = condition.split("&&");
//System.err.println("evaluate, parts : "+parts+ " , actual age: "+actualAge);
            for (String part : parts) {
                part = part.trim();
               // System.err.println("part: "+part);
                Pattern pattern = Pattern.compile("([<>]=?|==)\\s*(\\d+)");
                Matcher matcher = pattern.matcher(part);

                if (matcher.matches()) {
                    String operator = matcher.group(1);
                    //System.err.println("matcher match, operator: "+operator);
                    int threshold = Integer.parseInt(matcher.group(2));
//System.err.println("matcher match, threshold: "+threshold);
                    boolean result = false;
                    switch (operator) {
                        case "<":
                            result = actualAge < threshold;
                            //System.err.println("switch <: "+result);
                            LOGGER.info("Evaluate age Condition, switch <: "+", Actual Age: "+actualAge+", threshold: "+threshold+", result : "+result );
                            break;
                        case "<=":
                            result = actualAge <= threshold;
                           // System.err.println("switch <=: "+result);
                            LOGGER.info("Evaluate age Condition, switch <=: "+", Actual Age: "+actualAge+", threshold: "+threshold+", result : "+result );
                            break;
                        case ">":
                            result = actualAge > threshold;
                            //System.err.println("switch >: "+result);
                            LOGGER.info("Evaluate age Condition, switch >: "+", Actual Age: "+actualAge+", threshold: "+threshold+", result : "+result );
                            break;
                        case ">=":
                            result = actualAge >= threshold;
                            //System.err.println("switch >=: "+result);
                            LOGGER.info("Evaluate age Condition, switch >=: "+", Actual Age: "+actualAge+", threshold: "+threshold+", result : "+result );
                            break;
                        case "==":
                            result = actualAge == threshold;
                            //System.err.println("switch =: "+result);
                            LOGGER.info("Evaluate age Condition, switch ==: "+", Actual Age: "+actualAge+", threshold: "+threshold+", result : "+result );
                            break;
                        default:
                            result = false;
                    }

                    if (!result) {
                        return false; // One condition fails, entire condition fails
                    }

                } else {
                    //System.err.println("Invalid age sub-condition format: " + part);
                    LOGGER.info("Invalid age sub-condition format part: " + part);
                    return false;
                }
            }

            return true; // All conditions passed
        }

        
        private JsonNode parseJson(String jsonString) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readTree(jsonString);
            } catch (Exception e) {
                //System.err.println("Error parsing JSON rule: " + jsonString);
                LOGGER.info("ALC Service Error parsing JSON rule: " + jsonString);
                //e.printStackTrace();
                return null;
            }
        }

       
        
        public void validateMoyenTransport(String code, String expectedLibelle, String fieldName, List<String> businessErrors, List<String> lowErrors, Beneficiaire beneficiaire,String normalizeCode) {
        	
        	//String defaultValue = "01"; // You can change this default value if needed
			
        	List<ValidationRuleEntity> rules = validationRuleService.getRulesForField(fieldName);
			
			if (rules == null || rules.isEmpty()) {
				//System.err.println("Moyen Validation rule for " + fieldName + " is missing in DB!");
				LOGGER.info("Moyen Validation rule for " + fieldName + " is missing in DB!");
				return;
			}
			
			for (ValidationRuleEntity rule : rules) {
				//System.err.println("Moyen Validation rule : "+rule);	
				JsonNode ruleJson = parseJson(rule.getValidationRule());
				//System.err.println("Moyen Validation rule Json : "+ruleJson);
				    if (ruleJson == null) {
				    	//System.err.println("Moyen Validation rule null ");
				    	LOGGER.info("Moyen Validation rule null ");
				    	continue;
				    }
				String level=rule.getValidationLevel();
				String validationSource = ruleJson.has("validationSource") ? ruleJson.get("validationSource").asText() : "LOCAL_DB";
				//System.err.println("Moyen validation source : "+validationSource);
			//  removed 22/05/25 LOGGER.info("Moyen validation source : "+validationSource);
				
				// Extract `defaultValue`
			    String defaultValue = ruleJson.has("defaultValue") ? ruleJson.get("defaultValue").asText(): "01"; // Fallback default
			    //System.err.println(" Default Value: " + defaultValue);
			//  removed 22/05/25 LOGGER.info("Moyen validation Default Value: " + defaultValue);
				boolean checkLibele = ruleJson.has("checkLibele")  && ruleJson.get("checkLibele").asBoolean(false);
     		    String levelLibele = ruleJson.has("levelLibele")      ? ruleJson.get("levelLibele").asText() : "L";  // Valeur par défaut si tu veux
     		//  removed 22/05/25 LOGGER.info("Check Libele: {}", checkLibele);
     		//  removed 22/05/25 LOGGER.info("Level Libele: {}", levelLibele);
				
				beneficiaire.setOrigin_codeMoyenTransport(code);
				
				if ("NORMALIZE".equalsIgnoreCase(validationSource)) {
					//System.err.println("validate Moyen trans NORMALiZE : "); 
					code = normalizeCode(fieldName, code, rule, businessErrors, lowErrors, beneficiaire);
							//normalizeCode(code);
					//System.err.println("post and Moyen code normalize : "+code);
					if (code != null && !code.isEmpty()) {
				        if (fieldName.equals("CodeMoyenTransport")) {
				            beneficiaire.setCodeMoyenTransport(code);
				        } else if (fieldName.equals("CodePostFrontalier")) {
				            beneficiaire.setCodePostFrontalier(code);
				        }
				    }else {
				    	//System.err.println("moyen normalize is null or empty add default value: "+defaultValue); 
				    	beneficiaire.setCodeMoyenTransport(defaultValue);
				    }
					
				}else {
					// **Fetch Validation Map**
					Map<String, String> validationMap = fetchValidationMap(fieldName, validationSource);
				//  removed 22/05/25 LOGGER.info(" Validation map fetched for {}: {} entries.", fieldName, validationMap.size());

					if (validationMap.containsKey(code)) {
					//  removed 22/05/25 LOGGER.info(" {} found in map: {}", fieldName, code);

					    
						/*
						 * System.err.println("moyen xml  libele: "+expectedLibelle);
						 * System.err.println("moyen normalize xml: "+actualLibXML);
						 * System.err.println("moyen  db: "+(validationMap.get(code)));
						 * System.err.println("moyen normalize  DB: "+expectedLibDB);
						 */
					   

					    if (checkLibele) {
					    //  removed 22/05/25 LOGGER.info("Libelé doit être vérifié avec le niveau spécifique: {}", levelLibele);
					     // **Validate Libellé (Designation)**
						    String expectedLibDB = normalizeString(validationMap.get(code));
						    String actualLibXML = normalizeString(expectedLibelle);
						//  removed 22/05/25 LOGGER.info(" {} - Expected Lib (DB): {}, Actual Lib (XML): {}", fieldName, expectedLibDB, actualLibXML);
					        if (!expectedLibDB.equalsIgnoreCase(actualLibXML)) {
						        addErrorValidService(levelLibele, "Le champ " + fieldName + " (" + code + ") ne correspond pas à la désignation attendue: " +  validationMap.get(code) + ", et la valeur XML est: "+expectedLibelle, 
						            businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
						        LOGGER.info(" {} libellé mismatch: expected '{}', got '{}'", fieldName, expectedLibDB, actualLibXML);
						       					       
						            //beneficiaire.setFieldColor(fieldName, "orange");
						            beneficiaire.setFieldColor("MoyenTransport", "orange");
						     
						    }
					    }
					   

					} else {
					    // **Code Not Found - Log & Add Error**
					    LOGGER.error(" {} ({}) not found in validation map.", fieldName, code);
					    addErrorValidService(rule.getValidationLevel(), "Le champ " + fieldName + " (" + code + ") est invalide.", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
                       // beneficiaire.setColorBenef(fieldName);   

						    if("o".equalsIgnoreCase(normalizeCode)) {
						    	 // **Normalize Code**
							    String originalCode = code;
							    code = normalizeCode(fieldName, code, rule, businessErrors, lowErrors, beneficiaire);
							//  removed 22/05/25 LOGGER.info(" {} normalized: {} → {}", fieldName, originalCode, code);
							    
							    // **Second Check After Normalization**
							    if (!validationMap.containsKey(code)) {
							        LOGGER.error(" {} ({}) still invalid after normalization.", fieldName, code);
	
		// removed 12/6/25	*******************				        addErrorValidService("L", "Après normalisation, le champ " + fieldName + " (" + code + ") reste invalide.", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
	
							        // **Set Default Value**
							        if ("H".equalsIgnoreCase(level)) {
		                                beneficiaire.setFieldColor(fieldName, "red");
		                                addStatus(beneficiaire, "METIER");
		                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodeMoyenTransport"));
		                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
		                            } else if ("L".equalsIgnoreCase(level)) {
		                                beneficiaire.setFieldColor(fieldName, "orange");
		                            }
						            //beneficiaire.setFieldColor("MoyenTransport", "orange");
							    //  removed 22/05/25 LOGGER.info(" Setting default {} to {}", fieldName, defaultValue);
	
							        if (fieldName.equals("CodeMoyenTransport")) {
							            beneficiaire.setCodeMoyenTransport(defaultValue);
							        } else if (fieldName.equals("CodePostFrontalier")) {
							            beneficiaire.setCodePostFrontalier(defaultValue);
							        }
							    } else {
							        
							    //  removed 22/05/25 LOGGER.info(" Code Moyen Transport found after normalization: {}", code);
				                    
				                    beneficiaire.setCodeMoyenTransport(code);  ///   added 8/4/25
				                    if (checkLibele) {
				                    //  removed 22/05/25 LOGGER.info("Libelé doit être vérifié avec le niveau spécifique: {}", levelLibele);
								     // **Validate Libellé (Designation)**
									    String expectedLibDB = normalizeString(validationMap.get(code));
									    String actualLibXML = normalizeString(expectedLibelle);
									//  removed 22/05/25 LOGGER.info(" {} - Expected Lib (DB): {}, Actual Lib (XML): {}", fieldName, expectedLibDB, actualLibXML);
									    if (!expectedLibDB.equalsIgnoreCase(actualLibXML)) {
								            addErrorValidService(levelLibele, "Le champ " + fieldName + " (" + code + ") ne correspond pas à la désignation attendue: " + validationMap.get(code) + ", et la valeur XML est: "+expectedLibelle, 
								                businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
								            LOGGER.info(" {} libellé mismatch after normalization: expected '{}', got '{}'", fieldName, expectedLibDB, actualLibXML);
								            //beneficiaire.setFieldColor(fieldName, "orange");
								            beneficiaire.setFieldColor("MoyenTransport", "orange");
								        }
				                    }
				                    
				                    
	
							       
							    }
								
		// removed 23/3/25						else if (!validationMap.get(code).equalsIgnoreCase(expectedLibelle)) { 			addErrorValidService("L",	  "Le champ " + fieldName + " (" + code + ") ne correspond pas à la désignation attendue: " + expectedLibelle + ".", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());						}
	
						    }else {
						    	    if (fieldName.equals("CodeMoyenTransport")) {
							            beneficiaire.setCodeMoyenTransport(defaultValue);
							        } else if (fieldName.equals("CodePostFrontalier")) {
							            beneficiaire.setCodePostFrontalier(defaultValue);
							        }
						    	    
						    	    if ("H".equalsIgnoreCase(level)) {
		                                beneficiaire.setFieldColor(fieldName, "red");
		                                addStatus(beneficiaire, "METIER");
		                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodeMoyenTransport"));
		                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
		                            } else if ("L".equalsIgnoreCase(level)) {
		                                beneficiaire.setFieldColor(fieldName, "orange");
		                            }
						    	    
						            //beneficiaire.setFieldColor("MoyenTransport", "orange");
						    }
					   	}
			
			 }
				
			}
		}
        
        public void validatePosteFrontalierAndMoyenTransport(Beneficiaire beneficiaire, List<String> businessErrors,List<String> lowErrors, String expectedLibelle,String normalizeCode) {
				String codeMoyenTransport = beneficiaire.getCodeMoyenTransport();
				String codePostFrontalier = beneficiaire.getCodePostFrontalier();
				String fieldName="CodePostFrontalier";
				//String defaultPosteFrontierCode = "01"; // Define your default value
				if (codeMoyenTransport == null || codePostFrontalier == null) {
				   LOGGER.info("codeMoyenTransport == null || codePostFrontalier == null");
					return; // Skip validation if either is null
				}
				//System.err.println("validation code post frontalier: "+codePostFrontalier);
				
				// Fetch the validation source from the database rule
			    List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("CodePostFrontalier");
			    //String validationSource = (rules != null && !rules.isEmpty())         ? parseJson(rules.get(0).getValidationRule()).get("validationSource").asText("LOCAL_DB")     : "LOCAL_DB";

			    
			    if (rules == null || rules.isEmpty()) {
			        //System.err.println("Poste & Moyen validation rule for " + fieldName + " is missing in DB!");
			    	LOGGER.info("Poste & Moyen validation rule for " + fieldName + " is missing in DB!");
			        return;
			    }

			    for (ValidationRuleEntity rule : rules) {
			        //System.err.println("Poste & Moyen Validation rule: " + rule);

			        JsonNode ruleJson = parseJson(rule.getValidationRule());
			        if (ruleJson == null) {
			            //System.err.println("Poste & Moyen Validation rule JSON is null");
			            LOGGER.info("Poste & Moyen Validation rule JSON is null, continue");
			            continue;
			        }

			        String validationSource = ruleJson.has("validationSource") ? ruleJson.get("validationSource").asText() : "LOCAL_DB";
			        String level=rule.getValidationLevel();
			        //System.err.println("Poste & Moyen validation source: " + validationSource);
			    //  removed 22/05/25 LOGGER.info("Poste & Moyen validation source: " + validationSource);
			     // Extract `defaultValue`
				    String defaultPosteFrontierCode = ruleJson.has("defaultValue") ? ruleJson.get("defaultValue").asText(): "00"; // Fallback default
				    boolean checkLibele = ruleJson.has("checkLibele")  && ruleJson.get("checkLibele").asBoolean(false);
	     		    String levelLibele = ruleJson.has("levelLibele")      ? ruleJson.get("levelLibele").asText() : "L";  // Valeur par défaut si tu veux
	     		//  removed 22/05/25 LOGGER.info("Check Libele: {}", checkLibele);
	     		//  removed 22/05/25 LOGGER.info("Level Libele: {}", levelLibele);
	     		    
	     		   boolean checkCodeMoyen = ruleJson.has("checkCodeMoyen") && ruleJson.get("checkCodeMoyen").asBoolean(false);
	     		   String levelCodeMoyen = ruleJson.has("levelCodeMoyen")      ? ruleJson.get("levelCodeMoyen").asText() : "L";
	     		//  removed 22/05/25 LOGGER.info("Check Code Moyen: {}", checkCodeMoyen);
	     		//  removed 22/05/25 LOGGER.info("Level Code Moyen: {}", levelCodeMoyen);
				    
				    beneficiaire.setOrigin_codePostFrontalier(codePostFrontalier);
				    
				    //System.err.println(" Default Value: " + defaultPosteFrontierCode);
				//  removed 22/05/25 LOGGER.info("Poste & Moyen validation Default Value: " + defaultPosteFrontierCode);
			        if ("NORMALIZE".equalsIgnoreCase(validationSource)) {
			            //System.err.println("Poste & Moyen Validation NORMALIZE");
			        	beneficiaire.setOrigin_codePostFrontalier(codePostFrontalier);
			            codePostFrontalier = normalizeCode(fieldName, codePostFrontalier, rule, businessErrors, lowErrors, beneficiaire);
			            
			           // System.err.println("Poste & Moyen normalized code: " + codePostFrontalier);
			        //  removed 22/05/25 LOGGER.info("Poste & Moyen normalized code: " + codePostFrontalier);
			            if (codePostFrontalier != null && !codePostFrontalier.isEmpty()) {
			                beneficiaire.setCodePostFrontalier(codePostFrontalier);
			            }else {
			            	//System.err.println("moyen normalize is empty or null:"+defaultPosteFrontierCode); 
			            	LOGGER.info("Poste & Moyen normalized is empty or null, set Default Value: "+defaultPosteFrontierCode);
			            	beneficiaire.setCodePostFrontalier(defaultPosteFrontierCode);
			            }
			            return; // If normalization is applied, no further validation is needed
			        } else {
			    
			        	// Fetch PosteFrontiere map based on source
			            Map<String, PosteFrontiere> posteFrontiereMap = fetchPosteFrontiereMap(validationSource);

			            // **First check before normalization**
			            if (posteFrontiereMap.containsKey(codePostFrontalier)) {
			                //System.err.println("CodePostFrontalier found in map: " + codePostFrontalier);
			            //  removed 22/05/25  LOGGER.info("CodePostFrontalier found in map: {}", codePostFrontalier);

			                // **Retrieve PosteFrontiere**
			                PosteFrontiere posteFrontiere = posteFrontiereMap.get(codePostFrontalier);

			                // **Validate CodeMoyenTransport**
			                if (checkCodeMoyen) {
			                //  removed 22/05/25  LOGGER.info(" Poste Frontalier, Vérification du code moyen avec niveau {}", levelCodeMoyen);
			                    if (!posteFrontiere.getCodeMoyen().equals(codeMoyenTransport)) {
				                    addErrorValidService(levelCodeMoyen, "Le CodeMoyenTransport (" + codeMoyenTransport + ") ne correspond pas au CodePostFrontalier (" + codePostFrontalier + ").",
				                        businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
				                    LOGGER.info(" Mismatch: CodeMoyenTransport ({}) does not match CodePostFrontalier ({})", codeMoyenTransport, codePostFrontalier);
				                    beneficiaire.setFieldColor("CodeMoyenTransport", "orange");
						            //beneficiaire.setFieldColor("MoyenTransport", "orange");
				                    if ("H".equalsIgnoreCase(levelCodeMoyen)) {
		                                beneficiaire.setFieldColor("CodeMoyenTransport", "red");
		                                addStatus(beneficiaire, "METIER");
		                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePostFrontalier_CodeMoyenTransport"));
		                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
		                            } else if ("L".equalsIgnoreCase(levelCodeMoyen)) {
		                                beneficiaire.setFieldColor("CodeMoyenTransport", "orange");
		                            }
				                }
			                }
			               

			                if (checkLibele) {
			                //  removed 22/05/25 LOGGER.info("Libelé DesignationPosteFrontalier doit être vérifié avec le niveau spécifique: {}", levelLibele);
						     // **Validate Libellé (Designation)**
							    String expectedLibDB = normalizeString(posteFrontiere.getLibelle());
							    String actualLibXML = normalizeString(expectedLibelle);
							//  removed 22/05/25 LOGGER.info(" {} - Expected Lib (DB): {}, Actual Lib (XML): {}", fieldName, expectedLibDB, actualLibXML);
							    if (expectedLibelle != null && !normalizeString(posteFrontiere.getLibelle()).equalsIgnoreCase(normalizeString(expectedLibelle))) {
				                    addErrorValidService(levelLibele, "Le CodePostFrontalier (" + codePostFrontalier + ") ne correspond pas à la désignation attendue: " + posteFrontiere.getLibelle() + ", et la valeur XML est : "+expectedLibelle,
				                        businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
				                    LOGGER.info(" Mismatch: CodePostFrontalier ({}) libellé does not match expected: {}", codePostFrontalier, expectedLibelle);
				                    beneficiaire.setFieldColor("DesignationPosteFrontalier", "orange");
				                    
				                }
							    
			                }
			                

			            } else {
			                
			            	// **CodePostFrontalier NOT found - Add error & normalize**
			                //System.err.println("CodePostFrontalier not found, attempting normalization: " + codePostFrontalier);
			                LOGGER.error(" CodePostFrontalier ({}) not found in map.", codePostFrontalier);
			                addErrorValidService(rule.getValidationLevel(), "Le CodePostFrontalier (" + codePostFrontalier + ") est invalide.", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
			                
			                if("o".equalsIgnoreCase(normalizeCode)) {
			                	 // **Normalize CodePostFrontalier**
				                String originalCode=codePostFrontalier;
				                codePostFrontalier = normalizeCode("CodePostFrontalier", codePostFrontalier, rule, businessErrors, lowErrors, beneficiaire);
				                //System.err.println("Normalized CodePostFrontalier: " + codePostFrontalier);
				            //  removed 22/05/25 LOGGER.info(" {} normalized: {} → {}", fieldName, originalCode, codePostFrontalier);
				                //  removed 8/4/25  LOGGER.info(" Normalized CodePostFrontalier: {}", codePostFrontalier);
				             // **Second check after normalization**
				                if (posteFrontiereMap.containsKey(codePostFrontalier)) {
				                    //System.err.println("CodePostFrontalier found after normalization: " + codePostFrontalier);
				                //  removed 22/05/25 LOGGER.info(" CodePostFrontalier found after normalization: {}", codePostFrontalier);
				                    
				                    beneficiaire.setCodePostFrontalier(codePostFrontalier);  ///   added 8/4/25
				                    
				                    PosteFrontiere posteFrontiere = posteFrontiereMap.get(codePostFrontalier);

				                    // **Validate CodeMoyenTransport**
				                    if (checkCodeMoyen) {
				                    //  removed 22/05/25 LOGGER.info(" Poste Frontalier, Vérification du code moyen avec niveau {}", levelCodeMoyen);
					                    if (!posteFrontiere.getCodeMoyen().equals(codeMoyenTransport)) {
					                        addErrorValidService(levelCodeMoyen, "Le CodeMoyenTransport (" + codeMoyenTransport + ") ne correspond pas au CodePostFrontalier (" + codePostFrontalier + ").",
					                            businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
					                        LOGGER.info("Mismatch: CodeMoyenTransport ({}) does not match normalized CodePostFrontalier ({})", codeMoyenTransport, codePostFrontalier);
					                        // removed 9/7/25 beneficiaire.setFieldColor("CodeMoyenTransport", "orange");
					                        if ("H".equalsIgnoreCase(levelCodeMoyen)) {
				                                beneficiaire.setFieldColor("CodeMoyenTransport", "red");
				                                addStatus(beneficiaire, "METIER");
				                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePostFrontalier_CodeMoyenTransport"));
				                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
				                            } else if ("L".equalsIgnoreCase(levelCodeMoyen)) {
				                                beneficiaire.setFieldColor("CodeMoyenTransport", "orange");
				                            }
					                    }
					                    
				                    }
				                   

				                    // **Validate Libellé (Designation)**
									/*
									 * if (expectedLibelle != null &&
									 * !normalizeString(posteFrontiere.getLibelle()).equalsIgnoreCase(
									 * normalizeString(expectedLibelle))) {
									 * addErrorValidService(rule.getValidationLevel(), "Le CodePostFrontalier (" +
									 * codePostFrontalier + ") ne correspond pas à la désignation attendue: " +
									 * posteFrontiere.getLibelle() + ", et la valeur XML est : "+expectedLibelle,
									 * businessErrors, lowErrors, beneficiaire.getNinBeneficiaire()); LOGGER.
									 * info("Mismatch after normalization: CodePostFrontalier ({}) libellé does not match expected: {}"
									 * , codePostFrontalier, expectedLibelle);
									 * beneficiaire.setFieldColor("DesignationPosteFrontalier", "orange"); }
									 */
				                    
				                    if (checkLibele) {
				                    //  removed 22/05/25 LOGGER.info("Libelé DesignationPosteFrontalier doit être vérifié avec le niveau spécifique: {}", levelLibele);
								     // **Validate Libellé (Designation)**
									    String expectedLibDB = normalizeString(posteFrontiere.getLibelle());
									    String actualLibXML = normalizeString(expectedLibelle);
									//  removed 22/05/25 LOGGER.info(" {} - Expected Lib (DB): {}, Actual Lib (XML): {}", fieldName, expectedLibDB, actualLibXML);
									    if (expectedLibelle != null && !normalizeString(posteFrontiere.getLibelle()).equalsIgnoreCase(normalizeString(expectedLibelle))) {
						                    addErrorValidService(levelLibele, "Le CodePostFrontalier (" + codePostFrontalier + ") ne correspond pas à la désignation attendue: " + posteFrontiere.getLibelle() + ", et la valeur XML est : "+expectedLibelle,
						                        businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
						                    LOGGER.info(" Mismatch after normalization: CodePostFrontalier ({}) libellé does not match expected: {}", codePostFrontalier, expectedLibelle);
						                    beneficiaire.setFieldColor("DesignationPosteFrontalier", "orange");
						                    
						                }
									    
					                }

				                } else {
				                    // **Still invalid after normalization - Add another error & set default**
				                    //System.err.println("CodePostFrontalier still invalid after normalization: " + codePostFrontalier);
				                    LOGGER.error("CodePostFrontalier ({}) still invalid after normalization.", codePostFrontalier);
	  
	//   removed 12/6/25  ******      addErrorValidService(rule.getValidationLevel(), "Après normalisation, le CodePostFrontalier (" + codePostFrontalier + ") reste invalide.", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
				                    

				                    // **Set default value**
				                    
				                   // System.err.println("Setting default CodePostFrontalier: " + defaultPosteFrontierCode);
				                //  removed 22/05/25 LOGGER.info("Setting default CodePostFrontalier: {}", defaultPosteFrontierCode);
				                    beneficiaire.setCodePostFrontalier(defaultPosteFrontierCode);
				                    if ("H".equalsIgnoreCase(level)) {
		                                beneficiaire.setFieldColor(fieldName, "red");
		                                addStatus(beneficiaire, "METIER");
		                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePostFrontalier"));
		                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
		                            } else if ("L".equalsIgnoreCase(level)) {
		                                beneficiaire.setFieldColor(fieldName, "orange");
		                            }
				                }
			                }else {
			                	/* do not normalize */
			                //  removed 22/05/25 LOGGER.info("Setting default CodePostFrontalier: {}", defaultPosteFrontierCode);
			                    beneficiaire.setCodePostFrontalier(defaultPosteFrontierCode);
			                    //beneficiaire.setOrigin_codePostFrontalier(codePostFrontalier);
			                    if ("H".equalsIgnoreCase(level)) {
	                                beneficiaire.setFieldColor(fieldName, "red");
	                                addStatus(beneficiaire, "METIER");
	                                beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePostFrontalier"));
	                                beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
	                            } else if ("L".equalsIgnoreCase(level)) {
	                                beneficiaire.setFieldColor(fieldName, "orange");
	                            }
			                }

			               

			                
			            }   
			
			    
			       }
			    }	
				
		}

        
        
        public String normalizeCode(String fieldName, String code, ValidationRuleEntity rule, List<String> businessErrors, List<String> lowErrors, Beneficiaire beneficiaire) {
			if (code == null || code.trim().isEmpty()) {
				addErrorValidService(rule.getValidationLevel(), 	"Le champ " + fieldName + " est obligatoire.",		businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
				return ""; // Return empty to indicate a missing value
			}
			
			try {
			
				int numericValue = Integer.parseInt(code.trim());
				
				if (numericValue < 1 || numericValue > 99) {
					addErrorValidService(rule.getValidationLevel(),   "Le champ " + fieldName + " a une valeur invalide : " + code,    businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
					return code; // Return original invalid value
				}
			
			    return String.format("%02d", numericValue); // Format as two-digit string
			    
			} catch (NumberFormatException e) {
				addErrorValidService(rule.getValidationLevel(),	"Le champ " + fieldName + " contient une valeur non numérique : " + code,	businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
				LOGGER.info("NumberFormat Exception, Le champ " + fieldName + " contient une valeur non numérique : " + code+ " EXCEPTION: "+e.getMessage());
				return code; // Return original invalid value
			}
		}
        
        public static String normalizeString(String input) {
            if (input == null) return "";
            
            // Normalize accents (é → e, ô → o, etc.)
            //System.err.println("normalize string: "+input);
            if (input.contains("\uFFFD")) {
                LOGGER.info("Detected invalid character (�) in input string: " + input);
            }
         // 1️ Normaliser les accents (é → e, ô → o)
            String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);

            // 2️ Enlever les diacritiques
            normalized = normalized.replaceAll("\\p{M}", "");

            // 3️ Remplacer les tirets typographiques par tiret ASCII simple
            normalized = normalized
                    .replace("\u2013", "-") // tiret moyen
                    .replace("\u2014", "-"); // tiret long

            // 4️ Remplacer les espaces insécables par un espace normal
            normalized = normalized.replace("\u00A0", " ");

            // 5️ Remplacer tous les espaces multiples / tabulations / retours chariot par un seul espace
            normalized = normalized.replaceAll("\\s+", " ");

            // 6️ Trim et passer en minuscule
            normalized = normalized.trim().toLowerCase(Locale.ROOT);

            // removed 22/05/26 LOGGER.info("Normalize String: [{}]", normalized);
            return normalized;
        }
			                   
        public String normalizeCode(String code) {
            if (code == null || code.trim().isEmpty()) {
                return ""; // Or throw an exception if necessary
            }

            try {
                int numericValue = Integer.parseInt(code.trim());

                if (numericValue < 1 || numericValue > 99) {
                    LOGGER.info("Normalize Code, numericValue < 1 || numericValue > 99, return code: "+code);
                	return code; // Return original if out of expected range
                }
                LOGGER.info("Normalize Code, numericValue, return Numeric value: "+(String.format("%02d", numericValue)));
                return String.format("%02d", numericValue); // Format as two-digit string
            } catch (NumberFormatException e) {
                LOGGER.info("Normalize Code Exception: "+e.getMessage());
            	return code; // Return as is if not a valid number
            }
        }
        
        public Map<String, String> fetchValidationMap(String fieldName, String source) {
            if ("DISTANT_DB".equalsIgnoreCase(source)) {
                return fetchFromDistantDB(fieldName);
            } else {
                return fetchFromLocalDB(fieldName);
            }
        }

        private Map<String, String> fetchFromLocalDB(String fieldName) {
            if ("CodeMoyenTransport".equals(fieldName)) {
            	
            	// removed 29/03/26 return moyenTransportRepository.findAll().stream().collect(Collectors.toMap(MoyenTransport::getCode, MoyenTransport::getLibelle));
         // removed 26/03/26    	return referentialCache.get(CacheKey.MOYEN_TRANSPORT).stream().collect(Collectors.toMap(MoyenTransport::getCode, MoyenTransport::getLibelle));
            	
            	ensureReferentialCacheLoaded(CacheKey.MOYEN_TRANSPORT);   // added 22/05/26 
            	
            	List<MoyenTransport> list = referentialCache.get(CacheKey.MOYEN_TRANSPORT, MoyenTransport.class);
            //	return list.stream().collect(Collectors.toMap(MoyenTransport::getCode, MoyenTransport::getLibelle));
            	return list.stream()
            		    .collect(Collectors.toMap(
            		    		MoyenTransport::getCode,
            		    		MoyenTransport::getLibelle,
            		        (existing, replacement) -> existing // protection doublon
            		    ));
            } else if ("CodePostFrontalier".equals(fieldName)) {
                // removed 29/03/26 return posteFrontiereRepository.findAll().stream().collect(Collectors.toMap(PosteFrontiere::getCode, PosteFrontiere::getLibelle));
            // removed 29/03/26	return referentialCache.get(CacheKey.POSTE_FRONTIERE).stream().collect(Collectors.toMap(PosteFrontiere::getCode, PosteFrontiere::getLibelle));
            	List<PosteFrontiere> list = referentialCache.get(CacheKey.POSTE_FRONTIERE, PosteFrontiere.class);
            	//return list.stream().collect(Collectors.toMap(PosteFrontiere::getCode, PosteFrontiere::getLibelle));
            	return list.stream()
            		    .collect(Collectors.toMap(
            		        PosteFrontiere::getCode,
            		        PosteFrontiere::getLibelle,
            		        (existing, replacement) -> existing // protection doublon
            		    ));
            	
            }
            return new HashMap<>();
        }

        private Map<String, String> fetchFromDistantDB(String fieldName) {
            String query = "";
            
            if ("CodeMoyenTransport".equals(fieldName)) {
                query = "SELECT CODE, LIBELLE FROM MOYEN_TRANSPORT@droit_change_dev";
            } else if ("CodePostFrontalier".equals(fieldName)) {
                query = "SELECT CODE, LIBELLE FROM POSTE_FRONTIERE@droit_change_dev";
            }

            Map<String, String> results = new HashMap<>();
            jdbcTemplate.query(query, (ResultSet rs) -> {
                while (rs.next()) {
                    results.put(rs.getString("CODE"), rs.getString("LIBELLE"));
                }
                return results;
            });

            return results;
        }
        
        
        public Map<String, PosteFrontiere> fetchPosteFrontiereMap(String source) {
            if ("DISTANT_DB".equalsIgnoreCase(source)) {
                return fetchPosteFrontiereFromDistantDB();
            } else {
                return fetchPosteFrontiereFromLocalDB();
            }
        }

        private Map<String, PosteFrontiere> fetchPosteFrontiereFromLocalDB() {
            // removed 29/03/26 return posteFrontiereRepository.findAll().stream().collect(Collectors.toMap(PosteFrontiere::getCode, pf -> pf));
         // removed 29/03/26    return referentialCache.get(CacheKey.POSTE_FRONTIERE).stream().collect(Collectors.toMap(PosteFrontiere::getCode, PosteFrontiere::getLibelle));
        	ensureReferentialCacheLoaded(CacheKey.POSTE_FRONTIERE);
        	
        	List<PosteFrontiere> list = referentialCache.get(CacheKey.POSTE_FRONTIERE, PosteFrontiere.class);
        	if (list == null || list.isEmpty()) {

                LOGGER.warn(
                    "Cache POSTE_FRONTIERE vide après tentative de reload"
                );

                return Collections.emptyMap();
            }
        	return list.stream().collect(Collectors.toMap(
        		    PosteFrontiere::getCode,  // se proteger des doublons code
        		    Function.identity(),
        		    (existing, replacement) -> existing
        		));
        			//collect(Collectors.toMap(PosteFrontiere::getCode, Function.identity()));
        			// same collect(Collectors.toMap(PosteFrontiere::getCode, pf -> pf));
        }

        private Map<String, PosteFrontiere> fetchPosteFrontiereFromDistantDB() {
            String query = "SELECT CODE, CODE_MOYEN FROM POSTE_FRONTIERE@droit_change_dev";
            Map<String, PosteFrontiere> results = new HashMap<>();

            jdbcTemplate.query(query, (ResultSet rs) -> {
                while (rs.next()) {
                    PosteFrontiere posteFrontiere = new PosteFrontiere();
                    posteFrontiere.setCode(rs.getString("CODE"));
                    posteFrontiere.setCodeMoyen(rs.getString("CODE_MOYEN"));
                    results.put(rs.getString("CODE"), posteFrontiere);
                }
                return results;
            });

            return results;
        }
        
        
        
        public void validatePaysVisiter(Beneficiaire beneficiaire,Map<String, String> mapPays, List<String> businessErrors, List<String> lowErrors,String normalizeCode) {
			String codePaysVisiter = beneficiaire.getCodePaysVisiter();
			String paysVisiter = beneficiaire.getDesignationPays();
			
			// 1️ Fetch validation rules for `CodePaysVisiter`
		    List<ValidationRuleEntity> rules = validationRuleService.getRulesForField("CodePaysVisiter");
		    String defaultCodePays = "275"; // Default fallback
		    String level="L";
		    boolean checkLibele=false;
		    String levelLibele="L";
		    for (ValidationRuleEntity rule : rules) {
		        JsonNode ruleJson = parseJson(rule.getValidationRule());
		        if (ruleJson == null) continue;

		        // 2️ Extract defaultValue if it exists
		        if (ruleJson.has("defaultValue")) {
		            defaultCodePays = ruleJson.get("defaultValue").asText();
		        }
		         checkLibele = ruleJson.has("checkLibele")  && ruleJson.get("checkLibele").asBoolean(false);
     		     levelLibele = ruleJson.has("levelLibele")      ? ruleJson.get("levelLibele").asText() : "L";  // Valeur par défaut si tu veux
// removed 22/05/26 LOGGER.info("Check Libele: {}", checkLibele);
     		 // removed 22/05/26     		    LOGGER.info("Level Libele: {}", levelLibele);
		        level=rule.getValidationLevel();
		    }

			
		 // removed 22/05/26 LOGGER.info("Checking CodePaysVisiter: {}", codePaysVisiter);
			String iSoNormalize=normalizeIsoCode(codePaysVisiter);
			// removed 22/05/26 LOGGER.info("IsoNormalize code pay, not Normalize code param: "+iSoNormalize);
            beneficiaire.setOrigin_codePaysVisiter(codePaysVisiter);
            if (iSoNormalize == null) {
                // Invalid code → handle once, then exit
                LOGGER.error("CodePaysVisiter ({}) is invalid", codePaysVisiter);

                addErrorValidService(
                    level,
                    "Le code pays visité (" + beneficiaire.getOrigin_codePaysVisiter() + ") n’est pas valide.",
                    businessErrors, lowErrors,
                    beneficiaire.getNinBeneficiaire()
                );
                beneficiaire.setCodePaysVisiter(defaultCodePays);
                if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor("CodePaysVisiter", "red");
                    beneficiaire.setFieldColor("PaysVisiter", "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePaysVisiter"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor("CodePaysVisiter", "orange");
                    beneficiaire.setFieldColor("PaysVisiter", "orange");
                }
                return;
            }
		    // **First Check: Raw Code**
		    if (mapPays.containsKey( iSoNormalize)) { //  removed 14/7/25   codePaysVisiter)) {
		    	// removed 22/05/26 LOGGER.info(" CodePaysVisiter found as is: {}", codePaysVisiter);
		    	// removed 22/05/26 LOGGER.info("Setting ISO Normalize code pay from: {}, to {}",codePaysVisiter,iSoNormalize);
		        //System.err.println("code pay: "+codePaysVisiter); System.err.println("ISO code pay: "+iSoNormalize);
		        beneficiaire.setCodePaysVisiter(iSoNormalize);
		       // System.err.println("code pay found");
		        if (checkLibele) {
		        	// removed 22/05/26 LOGGER.info("Libelé PaysVisiter doit être vérifié avec le niveau spécifique: {}", levelLibele);
			        validatePaysLibelle(iSoNormalize, paysVisiter, mapPays, businessErrors, lowErrors, beneficiaire,levelLibele);
		        }
		       //removed 10/7/25   validatePaysLibelle(codePaysVisiter, paysVisiter, mapPays, businessErrors, lowErrors, beneficiaire,level);
		        return; // Stop further processing
		    }

		    if("o".equalsIgnoreCase(normalizeCode)) {
		    	//System.err.println("before normalize the code pay because it was not found: "+codePaysVisiter);
			    // **Normalize Only If Not Found**
			    String normalizedCodePays = removeLeadingZeros(codePaysVisiter);
			    //System.err.println("after normalize the code pay because it was not found: "+normalizedCodePays);
			 // removed 22/05/26 LOGGER.info("Normalized CodePaysVisiter: {} → {}", codePaysVisiter, normalizedCodePays);

			    // **Second Check: After Normalization**
			    if (mapPays.containsKey(normalizedCodePays)) {
			    	// removed 22/05/26 LOGGER.info(" CodePaysVisiter validated after normalization: {}", normalizedCodePays);
			        //System.err.println("after normalization code pay found now in the map");
			        beneficiaire.setCodePaysVisiter(normalizedCodePays);
			        if (checkLibele) {
			        	// removed 22/05/26 LOGGER.info("Libelé PaysVisiter doit être vérifié avec le niveau spécifique: {}", levelLibele);
				        validatePaysLibelle(codePaysVisiter, paysVisiter, mapPays, businessErrors, lowErrors, beneficiaire,levelLibele);
			        }
			        // removed 10/7/25 validatePaysLibelle(normalizedCodePays, paysVisiter, mapPays, businessErrors, lowErrors, beneficiaire,level);
			    } else {
			        LOGGER.error("CodePaysVisiter ({}) is invalid even after normalization, affecting the default value", normalizedCodePays);
			       // System.err.println("after normalization but the code pay is still not found");
			        beneficiaire.setCodePaysVisiter(defaultCodePays);
			       
			        if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor("CodePaysVisiter", "red");
                        beneficiaire.setFieldColor("PaysVisiter", "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePaysVisiter"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor("CodePaysVisiter", "orange");
                        beneficiaire.setFieldColor("PaysVisiter", "orange");
                    }
			        
	 // removed 12/6/25 ***************************************************    addErrorValidService("H", "Le CodePaysVisiter (" + codePaysVisiter + ") est invalide.", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
			    
			    }
		    }else {
		    	LOGGER.error("CodePaysVisiter ({}) is invalid , affecting the default value", defaultCodePays);
		    	addErrorValidService(
		    		    level,
		    		    "Le code pays visité (" + beneficiaire.getOrigin_codePaysVisiter() + ") n’est pas valide.",
		    		    businessErrors,
		    		    lowErrors,
		    		    beneficiaire.getNinBeneficiaire()
		    		);

			       // System.err.println("after normalization but the code pay is still not found");
			        beneficiaire.setCodePaysVisiter(defaultCodePays);
			        //beneficiaire.setOrigin_codePaysVisiter(codePaysVisiter);
			        if ("H".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor("CodePaysVisiter", "red");
                       // beneficiaire.setFieldColor("PaysVisiter", "red");
                        addStatus(beneficiaire, "METIER");
                        beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "CodePaysVisiter"));
                        beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                    } else if ("L".equalsIgnoreCase(level)) {
                        beneficiaire.setFieldColor("CodePaysVisiter", "orange");
                        //beneficiaire.setFieldColor("PaysVisiter", "orange");
                    }
			        
		    }
		    
		}

		/**
		 * Validates if the PaysVisiter (Libellé) matches the expected one.
		 */
		private void validatePaysLibelle(String codePays, String paysVisiter, Map<String, String> mapPays, 
		                                 List<String> businessErrors, List<String> lowErrors, Beneficiaire beneficiaire,String level) {
			//System.err.println("pay label before : "+mapPays.get(codePays));
			String expectedLibelle = normalizeString(mapPays.get(codePays));
			//System.err.println("pay label after: "+expectedLibelle);
			
			//System.err.println("pay label actual before : "+paysVisiter);
		    String actualLibelle = normalizeString(paysVisiter);
		    //System.err.println("pay label actual after : "+actualLibelle);

		 // removed 22/05/26 LOGGER.info("Expected PaysVisiter: '{}', Actual PaysVisiter: '{}'", mapPays.get(codePays), paysVisiter);   // removed  10/7/25 expectedLibelle, actualLibelle);

		    if (!expectedLibelle.equalsIgnoreCase(actualLibelle)) {
		        addErrorValidService(level, "Le PaysVisiter (" + paysVisiter + ") ne correspond pas au code (" + codePays + ").", businessErrors, lowErrors, beneficiaire.getNinBeneficiaire());
		        LOGGER.info("PaysVisiter mismatch: expected '{}', got '{}'", mapPays.get(codePays), paysVisiter);  // removed  10/7/25 expectedLibelle, actualLibelle);
		        if ("H".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor("PaysVisiter", "red");
                    addStatus(beneficiaire, "METIER");
                    beneficiaire.setStatusBenefDesc(appendToStatusDesc(beneficiaire.getStatusBenefDesc(), "PaysVisiter"));
                    beneficiaire.setColorBenef(resolveColor(beneficiaire.getStatusBenef()));
                } else if ("L".equalsIgnoreCase(level)) {
                    beneficiaire.setFieldColor("PaysVisiter", "orange");
                }
		    }
		}

		/**
		 * Removes leading zeros from a numeric string.
		 */
		private String removeLeadingZeros(String value) {
		   // if (value == null || value.isEmpty()) return value; // Handle null or empty case
		    //return String.valueOf(Integer.parseInt(value)); // Convert to int and back to string
			
			if (value == null || value.isEmpty()) return value; // Handle null or empty case

		    // Check if the string is fully numeric
		    if (value.matches("\\d+")) { 
		        return value.replaceFirst("^0+(?!$)", ""); // Remove leading zeros if numeric
		    }

		    return value; // Return as is if it's not numeric (e.g., "ALG")
		}
		
		private static final int STATUS_DESC_MAX_LENGTH = 2500; // Max column size

		// Helper method to append text safely
		public String appendToStatusDesc(String existingDesc, String newMessage) {
		    if (existingDesc == null || existingDesc.isEmpty()) {
		        return newMessage;
		    }
		    
		    // Avoid adding duplicate messages
		    if (existingDesc.contains(newMessage)) {
		        return existingDesc; // Return as-is if the message already exists
		    }
		    StringBuilder sb = new StringBuilder(existingDesc);
 		    sb.append(" | ").append(newMessage);

 		    if (sb.length() > STATUS_DESC_MAX_LENGTH) {
 		        return sb.substring(0, STATUS_DESC_MAX_LENGTH - 3) + "...";
 		    }

 		    return sb.toString();
		    
		    // Append newMessage if it fits within 3000 chars
			/*
			 * String updatedDesc = existingDesc + " | " + newMessage;
			 * 
			 * // Ensure we do not exceed the max length if (updatedDesc.length() >
			 * STATUS_DESC_MAX_LENGTH) { return updatedDesc.substring(0,
			 * STATUS_DESC_MAX_LENGTH - 3) + "..."; // Truncate safely }
			 * 
			 * return updatedDesc;
			 */
		}
		
		
		private boolean areFieldsDifferent(BeneficiaireProjection dbBenef, Beneficiaire xmlBenef, List<String> fields, List<String> differences) {
		    for (String field : fields) {
		        switch (field) {
		        
		        case "NINBeneficiaire":
	                if (!Objects.equals(dbBenef.getNinBeneficiaire(), xmlBenef.getNinBeneficiaire())) {
	                    differences.add(String.format("NIN différent (DB: %s, XML: %s)", dbBenef.getNinBeneficiaire(), xmlBenef.getNinBeneficiaire()));
	                }
	                break;
		        case "NumeroPassport":
	                if (!Objects.equals(dbBenef.getNumeroPassport(), xmlBenef.getNumeroPassport())) {
	                    differences.add(String.format("N° Passeport différent (DB: %s, XML: %s)", dbBenef.getNumeroPassport(), xmlBenef.getNumeroPassport()));
	                }
	                break;
	            case "NomBeneficiaire":
	                if (!Objects.equals(dbBenef.getNomBeneficiaire(), xmlBenef.getNomBeneficiaire())) {
	                    differences.add(String.format("Nom différent (DB: %s, XML: %s)", dbBenef.getNomBeneficiaire(), xmlBenef.getNomBeneficiaire()));
	                }
	                break;
	            case "PrenomBeneficiaire":
	                if (!Objects.equals(dbBenef.getPrenomBeneficiaire(), xmlBenef.getPrenomBeneficiaire())) {
	                    differences.add(String.format("Prénom différent (DB: %s, XML: %s)", dbBenef.getPrenomBeneficiaire(), xmlBenef.getPrenomBeneficiaire()));
	                }
	                break;
	            case "DateNaissanceBeneficiaire":
	                if (!Objects.equals(dbBenef.getDateNaissanceBeneficiaire(), xmlBenef.getDateNaissanceBeneficiaire())) {
	                    differences.add(String.format("Date de naissance différente (DB: %s, XML: %s)", dbBenef.getDateNaissanceBeneficiaire(), xmlBenef.getDateNaissanceBeneficiaire()));
	                }
	                break; 
	            case "DateOctroiChange":
	                if (!Objects.equals(dbBenef.getDateOctroiChange(), xmlBenef.getDateOctroiChange())) {
	                    differences.add(String.format("Date d'octroi différente (DB: %s, XML: %s)", dbBenef.getDateOctroiChange(), xmlBenef.getDateOctroiChange()));
	                }
	                break; 
	            case "CodeMoyenTransport":
	                if (!Objects.equals(dbBenef.getCodeMoyenTransport(), xmlBenef.getCodeMoyenTransport())) {
	                    differences.add(String.format("Code Moyen Transport différent (DB: %s, XML: %s)", dbBenef.getCodeMoyenTransport(), xmlBenef.getCodeMoyenTransport()));
	                }
	                break;
	            case "MoyenTransport":
	                if (!Objects.equals(dbBenef.getMoyenTransport(), xmlBenef.getMoyenTransport())) {
	                    differences.add(String.format("Moyen de transport différent (DB: %s, XML: %s)", dbBenef.getMoyenTransport(), xmlBenef.getMoyenTransport()));
	                }
	                break;
	            case "CodePostFrontalier":
	                if (!Objects.equals(dbBenef.getCodePostFrontalier(), xmlBenef.getCodePostFrontalier())) {
	                    differences.add(String.format("Code Poste Frontalier différent (DB: %s, XML: %s)", dbBenef.getCodePostFrontalier(), xmlBenef.getCodePostFrontalier()));
	                }
	                break;
	            case "DesignationPosteFrontalier":
	                if (!Objects.equals(dbBenef.getDesignationPosteFrontalier(), xmlBenef.getDesignationPosteFrontalier())) {
	                    differences.add(String.format("Désignation Poste Frontalier différente (DB: %s, XML: %s)", dbBenef.getDesignationPosteFrontalier(), xmlBenef.getDesignationPosteFrontalier()));
	                }
	                break;
	            case "DateAllez":
	                if (!Objects.equals(dbBenef.getDateAllez(), xmlBenef.getDateAllez())) {
	                    differences.add(String.format("Date Allez différente (DB: %s, XML: %s)", dbBenef.getDateAllez(), xmlBenef.getDateAllez()));
	                }
	                break;
	            case "DateRetour":
	                if (!Objects.equals(dbBenef.getDateRetour(), xmlBenef.getDateRetour())) {
	                    differences.add(String.format("Date Retour différente (DB: %s, XML: %s)", dbBenef.getDateRetour(), xmlBenef.getDateRetour()));
	                }
	                break;
	            case "CodePaysVisiter":
	                if (!Objects.equals(dbBenef.getCodePaysVisiter(), xmlBenef.getCodePaysVisiter())) {
	                    differences.add(String.format("Code Pays Visiter différent (DB: %s, XML: %s)", dbBenef.getCodePaysVisiter(), xmlBenef.getCodePaysVisiter()));
	                }
	                break;
	            case "PaysVisiter":
	                if (!Objects.equals(dbBenef.getDesignationPays(), xmlBenef.getDesignationPays())) {
	                    differences.add(String.format("Pays Visiter différent (DB: %s, XML: %s)", dbBenef.getDesignationPays(), xmlBenef.getDesignationPays()));
	                }
	                break;
	            case "Monnaie":
	                if (!Objects.equals(dbBenef.getMonnaie(), xmlBenef.getMonnaie())) {
	                    differences.add(String.format("Monnaie différente (DB: %s, XML: %s)", dbBenef.getMonnaie(), xmlBenef.getMonnaie()));
	                }
	                break;
	            case "Montant":
	            	if (different(dbBenef.getMontant(), xmlBenef.getMontant())) {
	            		differences.add(String.format("Montant différent (DB: %s, XML: %s)", dbBenef.getMontant(), xmlBenef.getMontant()));
	            	}
	            	
	            	// removed 11/06/26 if (dbBenef.getMontant().compareTo(xmlBenef.getMontant()) != 0){// removed 5/5/25 (!Objects.equals(dbBenef.getMontant(), xmlBenef.getMontant())) {
	                //    differences.add(String.format("Montant différent (DB: %s, XML: %s)", dbBenef.getMontant(), xmlBenef.getMontant()));
	                //}
	                break;
	            case "ContreValeur":
	            	if (different(dbBenef.getContreValeur(), xmlBenef.getContreValeur())) {
	            		 differences.add(String.format("Contre Valeur différente (DB: %s, XML: %s)", dbBenef.getContreValeur(), xmlBenef.getContreValeur()));
	            	}
	            	
	            	// removed 11/06/26 if (dbBenef.getContreValeur().compareTo(xmlBenef.getContreValeur()) != 0) {
	                //    differences.add(String.format("Contre Valeur différente (DB: %s, XML: %s)", dbBenef.getContreValeur(), xmlBenef.getContreValeur()));
	                //}
	                break;
	            case "Cours":
	            	if (different(dbBenef.getCours(), xmlBenef.getCours())) {
	            		differences.add(String.format("Cours différent (DB: %s, XML: %s)", dbBenef.getCours(), xmlBenef.getCours()));
	            	}
	            // removed 11/06/26 	if (dbBenef.getCours().compareTo(xmlBenef.getCours()) != 0) {
	             //       differences.add(String.format("Cours différent (DB: %s, XML: %s)", dbBenef.getCours(), xmlBenef.getCours()));
	             //   }
	                break;
				/*
				 * case "NINTuteur": // Handle potential null values for Tuteur if
				 * (dbBenef.getTuteur() == null || xmlBenef.getTuteur() == null) {
				 * 
				 * if (dbBenef.getTuteur() != xmlBenef.getTuteur()) {
				 * differences.add(String.format("NIN Tuteur différent (DB: %s, XML: %s)",
				 * dbBenef.getTuteur() == null ? "null" : dbBenef.getTuteur().getNinTuteur(),
				 * xmlBenef.getTuteur() == null ? "null" :
				 * xmlBenef.getTuteur().getNinTuteur())); } } else if
				 * (!Objects.equals(dbBenef.getTuteur().getNinTuteur(),
				 * xmlBenef.getTuteur().getNinTuteur())) {
				 * differences.add(String.format("NIN Tuteur différent (DB: %s, XML: %s)",
				 * dbBenef.getTuteur().getNinTuteur(), xmlBenef.getTuteur().getNinTuteur())); }
				 * break;
				 */
	                
	            case "NINTuteur":
	            	String xmlNinTuteur = getXmlNinTuteur(xmlBenef);

	                if (!Objects.equals(dbBenef.getNinTuteur(), xmlNinTuteur)) {

	                    differences.add(
	                            String.format(
	                                    "NIN Tuteur différent (DB: %s, XML: %s)",
	                                    dbBenef.getNinTuteur(),
	                                    xmlNinTuteur));
	                }
	                break;

				/*
				 * case "NomTuteur": // Handle potential null values for Tuteur if
				 * (dbBenef.getTuteur() == null || xmlBenef.getTuteur() == null) { if
				 * (dbBenef.getTuteur() != xmlBenef.getTuteur()) {
				 * differences.add(String.format("Nom Tuteur différent (DB: %s, XML: %s)",
				 * dbBenef.getTuteur() == null ? "null" : dbBenef.getTuteur().getNomTuteur(),
				 * xmlBenef.getTuteur() == null ? "null" :
				 * xmlBenef.getTuteur().getNomTuteur())); } } else if
				 * (!Objects.equals(dbBenef.getTuteur().getNomTuteur(),
				 * xmlBenef.getTuteur().getNomTuteur())) {
				 * differences.add(String.format("Nom Tuteur différent (DB: %s, XML: %s)",
				 * dbBenef.getTuteur().getNomTuteur(), xmlBenef.getTuteur().getNomTuteur())); }
				 * break;
				 */
	            case "NomTuteur":

	            	String xmlNomTuteur = getXmlNomTuteur(xmlBenef);

	                if (!Objects.equals(dbBenef.getNomTuteur(), xmlNomTuteur)) {

	                    differences.add(
	                            String.format(
	                                    "Nom Tuteur différent (DB: %s, XML: %s)",
	                                    dbBenef.getNomTuteur(),
	                                    xmlNomTuteur));
	                }

	                break;

				/*
				 * case "PrenomTuteur": // Handle potential null values for Tuteur if
				 * (dbBenef.getTuteur() == null || xmlBenef.getTuteur() == null) { if
				 * (dbBenef.getTuteur() != xmlBenef.getTuteur()) {
				 * differences.add(String.format("Prénom Tuteur différent (DB: %s, XML: %s)",
				 * dbBenef.getTuteur() == null ? "null" : dbBenef.getTuteur().getPrenomTuteur(),
				 * xmlBenef.getTuteur() == null ? "null" :
				 * xmlBenef.getTuteur().getPrenomTuteur())); } } else if
				 * (!Objects.equals(dbBenef.getTuteur().getPrenomTuteur(),
				 * xmlBenef.getTuteur().getPrenomTuteur())) {
				 * differences.add(String.format("Prénom Tuteur différent (DB: %s, XML: %s)",
				 * dbBenef.getTuteur().getPrenomTuteur(),
				 * xmlBenef.getTuteur().getPrenomTuteur())); } break;
				 */
	            case "PrenomTuteur":

	            	String xmlPrenomTuteur = getXmlPrenomTuteur(xmlBenef);

	                if (!Objects.equals(dbBenef.getPrenomTuteur(), xmlPrenomTuteur)) {

	                    differences.add(
	                            String.format(
	                                    "Prénom Tuteur différent (DB: %s, XML: %s)",
	                                    dbBenef.getPrenomTuteur(),
	                                    xmlPrenomTuteur));
	                }

	                break;
	            // Add more cases as needed
	            default:
	                //System.err.println("Field " + field + " not recognized for comparison.");
	                break;
	        }
	    }
		    return !differences.isEmpty();
		}
		
		private boolean different(BigDecimal a, BigDecimal b) {

		    if (a == null && b == null)
		        return false;

		    if (a == null || b == null)
		        return true;

		    return a.compareTo(b) != 0;
		}
		
		private String getXmlNinTuteur(Beneficiaire benef) {
		    return benef.getTuteur() == null
		            ? null
		            : benef.getTuteur().getNinTuteur();
		}

		private String getXmlNomTuteur(Beneficiaire benef) {
		    return benef.getTuteur() == null
		            ? null
		            : benef.getTuteur().getNomTuteur();
		}

		private String getXmlPrenomTuteur(Beneficiaire benef) {
		    return benef.getTuteur() == null
		            ? null
		            : benef.getTuteur().getPrenomTuteur();
		}
		public static void addStatus(Beneficiaire b, String newStatus) {
		    String current = b.getStatusBenef();
		 // removed 22/05/26 System.err.println("addstatu current: "+current); System.err.println("add status new: "+newStatus);
		    Set<String> set = new LinkedHashSet<>();
		    if (current != null && !current.trim().isEmpty()) {
		    	// removed 22/05/26  System.err.println("current not nul, not empty");
		    	set.addAll(Arrays.asList(current.split(",\\s*")));
		    }
		    set.add(newStatus);
		 // removed 22/05/26 System.err.println("add status set : "+set.toString()+" , size: "+set.size());
		    b.setStatusBenef(String.join(", ", set));
		}
		
		public static String resolveColor(String statusBenef) {
		    if (statusBenef == null) return "green";
		    if (statusBenef.contains("METIER")) return "red"; // ← highest priority
		    if (statusBenef.contains("XML") && statusBenef.contains("DBPARTIAL")) return "red";
		    if (statusBenef.contains("XML") && statusBenef.contains("DBMATCH")) return "red";

		    if (statusBenef.contains("XML")) return "red";
		    if (statusBenef.contains("DBPARTIAL")) return "orange";
		    if (statusBenef.contains("DBCONFLICT")) return "red";
		    if (statusBenef.contains("DBMATCH")) return "red";
            if (statusBenef.equalsIgnoreCase("N")) return "orange";
		    return "green"; // OK or unknown
		}

		public static void addStatusDec(Declaration b, String newStatus) {
		    String current = b.getStatusDeclaration();
		    Set<String> set = new LinkedHashSet<>();
		    if (current != null && !current.trim().isEmpty()) {
		        set.addAll(Arrays.asList(current.split(",\\s*")));
		    }
		    set.add(newStatus);
		    b.setStatusDeclaration(String.join(", ", set));
		}

		
		private Object getFieldValue(Beneficiaire benef, String fieldName) {
		    try {
		        Field field = Beneficiaire.class.getDeclaredField(fieldName);
		        field.setAccessible(true);
		        return field.get(benef);
		    } catch (NoSuchFieldException | IllegalAccessException e) {
		        LOGGER.error("Error accessing field: " + fieldName, e);
		        System.err.println("error fields accessing");
		        return null;
		    }
		}
			
			
		public Tuteur findOrCreateTuteur(Tuteur xmlTuteur) {
	        if (xmlTuteur == null) {
	            return null;
	        }

	        String nin = xmlTuteur.getNinTuteur();
	        boolean isValidNin = nin != null && !nin.trim().isEmpty();

	        if (!isValidNin) {
	            return null;
	        }

	        Tuteur existing = tuteurRepo.findByNinTuteur(nin);
	        if (existing != null) {
	            return existing;
	        }

	        Tuteur newTuteur = new Tuteur();
	        newTuteur.setNinTuteur(nin);
	        newTuteur.setNomTuteur(xmlTuteur.getNomTuteur());
	        newTuteur.setPrenomTuteur(xmlTuteur.getPrenomTuteur());

	        return tuteurRepo.save(newTuteur);
	    }
		
		public void finalizeDeclarationStatus(Declaration declaration) {
		    String overrideColor = declaration.resolveFieldLevelColorOverride();

		    boolean hasRed = "red".equalsIgnoreCase(overrideColor);
		    boolean hasOrange = "orange".equalsIgnoreCase(overrideColor);

		    // Analyze nested beneficiaires
		    for (Detail detail : declaration.getDetail()) {
		        for (Agence agence : detail.getAgences()) {
		            for (Beneficiaire b : agence.getBeneficiaires()) {
		                String benefColor = b.getColorBenef();
		                if ("red".equalsIgnoreCase(benefColor)) {
		                    hasRed = true;
		                } else if ("orange".equalsIgnoreCase(benefColor)) {
		                    hasOrange = true;
		                }

		                // Optional: check each field color in the benef
		                String benefOverride = b.resolveFieldLevelColorOverride();
		                if ("red".equalsIgnoreCase(benefOverride)) {
		                    hasRed = true;
		                } else if ("orange".equalsIgnoreCase(benefOverride)) {
		                    hasOrange = true;
		                }
		            }
		        }
		    }

		    // Now determine declaration status
		    if (hasRed) {
		        addStatusDec(declaration, "METIER");
		        declaration.setStatusDecDescription(appendToStatusDesc(
		            declaration.getStatusDecDescription(), "erreurs_metier"
		        ));
		    } else if (hasOrange) {
		        addStatusDec(declaration, "N");
		        declaration.setStatusDecDescription(appendToStatusDesc(
		            declaration.getStatusDecDescription(), "warnings"
		        ));
		    }else {
		        addStatusDec(declaration, "O");
		        declaration.setStatusDecDescription(appendToStatusDesc(
		            declaration.getStatusDecDescription(), "aucune_erreur"
		        ));
		    }

		    declaration.setColor(resolveColor(declaration.getStatusDeclaration()));
		}
		
		
		private LocalDate getDateFromBeneficiaire(Beneficiaire b, String fieldName) {
		    switch (fieldName) {
		        case "DateNaissanceBeneficiaire":
		            return b.getDateNaissanceBeneficiaire();
		        case "DateAllez":
		            return b.getDateAllez();
		        case "DateRetour":
		            return b.getDateRetour();
		        case "DateOctroiChange":
		            return b.getDateOctroiChange();
		        default:
		            LOGGER.info("Unknown date field requested: {}", fieldName);
		            return null;
		    }
		}

		public static String normalizeIsoCode(String code) {
			if (code == null) return null;
		    code = code.trim();
		    if (code.isEmpty()) return null;
		    //return String.valueOf(Integer.parseInt(code));
		    try {
		        return String.valueOf(Integer.parseInt(code));
		    } catch (NumberFormatException ex) {
		        // Not a number → return null to signal invalid code
		    	LOGGER.info("Code Pays :"+code+" est invalid");
		        return null;
		    }
		}
		
		
		private BigDecimal getCoursVenteEURFromDB(JsonNode conditional) {
		    // Get the query from the JSON rule
		    String query = null;
		    if (conditional.has("cotation") && conditional.get("cotation").has("query")) {
		        query = conditional.get("cotation").get("query").asText();
		    } else {
		        LOGGER.info("No cotation query found in rules. Returning ZERO.");
		        return BigDecimal.ZERO;
		    }

		    try {
		        // Use jdbcTemplate to run the query (no bind needed because a.mon = 'EUR' is hardcoded)
		        return jdbcTemplate.query(query, rs -> {
		            if (rs.next()) {
		                // Example: you decide which column to use, for example the CoursVente: `cv`
		                BigDecimal cv = rs.getBigDecimal("cv");
		                LOGGER.info("Fetched EUR CoursVente from DB: {}", cv);
		                return cv;
		            } else {
		                LOGGER.info("No cotation row found for EUR. Returning ZERO.");
		                return BigDecimal.ZERO;
		            }
		        });
		    } catch (Exception e) {
		        LOGGER.info("Error while fetching CoursVenteEUR from DB", e);
		        return BigDecimal.ZERO;
		    }
		}
		
		private BigDecimal getCoursVenteEURByReferenceDateFromDB(JsonNode conditional, LocalDate referenceDate,String monnaie) {
		    String query = null;
		    if (conditional.has("cotationByReferenceDate") && conditional.get("cotationByReferenceDate").has("query")) {
		        query = conditional.get("cotationByReferenceDate").get("query").asText();
		    } else {
		        LOGGER.info("No cotationByReferenceDate query found in rules. Returning ZERO.");
		        return BigDecimal.ZERO;
		    }

		    try {
		        Date sqlDate = Date.valueOf(referenceDate);
		        return jdbcTemplate.query(query, ps -> {
		            ps.setDate(1, sqlDate);
		            ps.setDate(2, sqlDate);
		            ps.setString(3, monnaie);//"EUR"); // hardcoded monnaie
		        }, rs -> {
		            if (rs.next()) {
		                BigDecimal cv = rs.getBigDecimal("cv");
		                LOGGER.info("Fetched "+monnaie+" CoursVente by DateArrete: {}", cv);
		                return cv;
		            } else {
		                LOGGER.info("No cotation row found for "+monnaie+" on DateArrete. Returning ZERO.");
		                return BigDecimal.ZERO;
		            }
		        });
		    } catch (Exception e) {
		        LOGGER.info("Error while fetching CoursVenteEUR by DateArrete", e);
		        return BigDecimal.ZERO;
		    }
		}
		
		private Map<String, BigDecimal> getCoursForMonnaiesTemplate(
		        JsonNode conditional,
		        LocalDate referenceDate,
		        List<String> monnaies,
		        boolean useToday) {

		    if (monnaies == null || monnaies.isEmpty()) {
		        return Collections.emptyMap();
		    }

		    String queryTemplate;
		    
		 // ✅ Fail fast with a clear message instead of NPE
		    String nodeKey = useToday ? "cotationTodayIN" : "cotationByReferenceDateIN";
		    JsonNode templateNode = conditional.get(nodeKey);
		    if (templateNode == null || templateNode.get("query") == null) {
		        LOGGER.error("getCoursForMonnaiesTemplate: règle JSON manquante pour la clé '{}'. " +
		                     "Vérifier la configuration en base (ValidationRuleEntity champ=Cotation).", nodeKey);
		        // Return ZERO for all currencies so processing continues
		        Map<String, BigDecimal> fallback = new HashMap<>();
		        monnaies.forEach(m -> fallback.put(m, BigDecimal.ZERO));
		        return fallback;
		    }

		    if (useToday) {
		        queryTemplate = conditional.get("cotationTodayIN").get("query").asText();
		    } else {
		        queryTemplate = conditional.get("cotationByReferenceDateIN").get("query").asText();
		    }

		    String inSql = monnaies.stream()
		            .map(m -> "?")
		            .collect(Collectors.joining(","));

		    String query = String.format(queryTemplate, inSql);
		    try {
		    	
		    
		    return jdbcTemplate.query(query, ps -> {

		        int index = 1;

		        if (!useToday) {
		            Date sqlDate = Date.valueOf(referenceDate);
		            ps.setDate(index++, sqlDate);
		            ps.setDate(index++, sqlDate);
		        }

		        for (String m : monnaies) {
		            ps.setString(index++, m);
		        }

		    }, rs -> {

		        Map<String, BigDecimal> result = new HashMap<>();

		        while (rs.next()) {
		            String mon = rs.getString("mon");
		            BigDecimal cv = rs.getBigDecimal("cv");

		            result.put(mon, cv);
		        }

		        // 🔒 sécurisation (important)
		        for (String m : monnaies) {
		            result.putIfAbsent(m, BigDecimal.ZERO);
		        }

		        return result;
		    });
		    
		    } catch (org.springframework.jdbc.UncategorizedSQLException e) {
		        // ORA-12170 TNS timeout ou tout problème réseau sur le DB link
		        LOGGER.info("getCoursForMonnaiesTemplate: DB link timeout ou réseau — " + ". monnaies={} ref={} msg={}",  monnaies, referenceDate, e.getMessage());
		        // Retourner ZERO pour toutes les monnaies demandées — le traitement continue
		        Map<String, BigDecimal> fallback = new HashMap<>();
		        for (String m : monnaies) {
		            fallback.put(m, BigDecimal.ZERO);
		        }
		        return fallback;

		    } catch (Exception e) {
		        LOGGER.warn("getCoursForMonnaiesTemplate: erreur inattendue — " + "cotation ignorée. monnaies={} msg={}", monnaies, e.getMessage());
		        Map<String, BigDecimal> fallback = new HashMap<>();
		        for (String m : monnaies) {
		            fallback.put(m, BigDecimal.ZERO);
		        }
		        return fallback;
		    }
		}
		
		private Map<String, BigDecimal> getCoursByDateForMonnaies(JsonNode conditional, LocalDate referenceDate, List<String> monnaies) {

		    if (monnaies == null || monnaies.isEmpty()) {
		        return Collections.emptyMap();
		    }

		    String baseQuery = conditional.get("cotationByReferenceDateIN").get("query").asText();

		    //  Remplacer "a.mon = ?" par "a.mon IN (...)"
		    String inSql = monnaies.stream()
		            .map(m -> "?")
		            .collect(Collectors.joining(","));

		   // String query = baseQuery.replace("a.mon = ?", "a.mon IN (" + inSql + ")");
		    String query = String.format(baseQuery, inSql);

		    Date sqlDate = Date.valueOf(referenceDate);

		    return jdbcTemplate.query(query, ps -> {

		        ps.setDate(1, sqlDate);
		        ps.setDate(2, sqlDate);

		        int index = 3;
		        for (String m : monnaies) {
		            ps.setString(index++, m);
		        }

		    }, rs -> {

		        Map<String, BigDecimal> result = new HashMap<>();

		        while (rs.next()) {
		            String mon = rs.getString("mon");
		            BigDecimal cv = rs.getBigDecimal("cv");

		            result.put(mon, cv);
		        }

		        return result;
		    });
		}


		
		public UpdateValidationResult validateUpdateRulesNoReflection(   List<BeneficiaireMatchResult> resultBenef,  List<ValidationRuleEntity> rules) {

		    UpdateValidationResult result = new UpdateValidationResult();
		    ObjectMapper mapper = new ObjectMapper();

		    Map<String, ValidationRuleEntity> ruleMap = rules.stream()
		        .collect(Collectors.toMap(r -> r.getFieldName().toLowerCase(), r -> r));

		    for (BeneficiaireMatchResult match : resultBenef) {
		       // removed 27/08/2025  Beneficiaire dbB = match.getSelectedMatchB(); // or auto-selected
		        Beneficiaire dbB = match.getSelectedMatch(); 
		        Beneficiaire xmlB = match.getXmlBeneficiaire();
		        if (dbB == null || xmlB == null) continue;

		        BeneficiaryValidationResult perBenef = result.getOrCreate(match);

		        for (Map.Entry<String, ValidationRuleEntity> entry : ruleMap.entrySet()) {
		            String field = entry.getKey();
		            ValidationRuleEntity rule = entry.getValue();

		            try {
		                JsonNode jsonRule = mapper.readTree(rule.getValidationRule());
		                boolean blockOnChange = jsonRule.path("blockOnChange").asBoolean(false);
		                boolean requireDoc = jsonRule.path("requireDocument").asBoolean(false);
		                String message = jsonRule.path("message").asText("Modification non autorisée");

		                Object oldVal = null;
		                Object newVal = null;

		                switch (field) {
		                case "ninbeneficiaire":
	                        oldVal = normalizeStringUpdate(dbB.getNinBeneficiaire());
	                        newVal = normalizeStringUpdate(xmlB.getNinBeneficiaire());
	                        break;
	                    case "nombeneficiaire":
	                        oldVal = normalizeStringUpdate(dbB.getNomBeneficiaire());
	                        newVal = normalizeStringUpdate(xmlB.getNomBeneficiaire());
	                        break;
	                    case "prenombeneficiaire":
	                        oldVal = normalizeStringUpdate(dbB.getPrenomBeneficiaire());
	                        newVal = normalizeStringUpdate(xmlB.getPrenomBeneficiaire());
	                        break;
	                    case "numeropassport":
	                        oldVal = normalizeStringUpdate(dbB.getNumeroPassport());
	                        newVal = normalizeStringUpdate(xmlB.getNumeroPassport());
	                        break;
	                    case "dateoctroichange":
	                    	//oldVal = dbB.getDateOctroiChange();
	                        //newVal = xmlB.getDateOctroiChange();
	                        validateDates(dbB, xmlB, field, message, blockOnChange, requireDoc, perBenef);
	                        break;
	                    case "dateallez":
	                        oldVal = dbB.getDateAllez();
	                        newVal = xmlB.getDateAllez();
	                        break;
	                    case "dateretour":
	                        oldVal = dbB.getDateRetour();
	                        newVal = xmlB.getDateRetour();
	                        break;
	                    case "datenaissancebeneficiaire":
	                        oldVal = dbB.getDateNaissanceBeneficiaire();
	                        newVal = xmlB.getDateNaissanceBeneficiaire();
	                        break;
	                    case "codemoyentransport":
	                        oldVal = normalizeStringUpdate(dbB.getCodeMoyenTransport());
	                        newVal = normalizeStringUpdate(xmlB.getCodeMoyenTransport());
	                        break;
	                    case "moyentransport":
	                        oldVal = normalizeStringUpdate(dbB.getMoyenTransport());
	                        newVal = normalizeStringUpdate(xmlB.getMoyenTransport());
	                        break;
	                    case "codepostfrontalier":
	                        oldVal = normalizeStringUpdate(dbB.getCodePostFrontalier());
	                        newVal = normalizeStringUpdate(xmlB.getCodePostFrontalier());
	                        break;
	                    case "designationpostefrontalier":
	                        oldVal = normalizeStringUpdate(dbB.getDesignationPosteFrontalier());
	                        newVal = normalizeStringUpdate(xmlB.getDesignationPosteFrontalier());
	                        break;
	                    case "codepaysvisiter":
	                        oldVal = normalizeStringUpdate(dbB.getCodePaysVisiter());
	                        newVal = normalizeStringUpdate(xmlB.getCodePaysVisiter());
	                        break;
	                    case "paysvisiter":
	                        oldVal = normalizeStringUpdate(dbB.getDesignationPays());
	                        newVal = normalizeStringUpdate(xmlB.getDesignationPays());
	                        break;
	                    case "monnaie":
	                        oldVal = normalizeStringUpdate(dbB.getMonnaie());
	                        newVal = normalizeStringUpdate(xmlB.getMonnaie());
	                        break;
	                    case "montant":
	                        oldVal = dbB.getMontant();
	                        newVal = xmlB.getMontant();
	                        break;
	                    case "contrevaleur":
	                        oldVal = dbB.getContreValeur();
	                        newVal = xmlB.getContreValeur();
	                        break;
	                    case "nintuteur":
	                        oldVal = (dbB.getTuteur() != null) ? normalizeStringUpdate(dbB.getTuteur().getNinTuteur()) : null;
	                        newVal = (xmlB.getTuteur() != null) ? normalizeStringUpdate(xmlB.getTuteur().getNinTuteur()) : null;
	                        break;
	                    case "nomtuteur":
	                        oldVal = (dbB.getTuteur() != null) ? normalizeStringUpdate(dbB.getTuteur().getNomTuteur()) : null;
	                        newVal = (xmlB.getTuteur() != null) ? normalizeStringUpdate(xmlB.getTuteur().getNomTuteur()) : null;
	                        break;
	                    case "prenomtuteur":
	                        oldVal = (dbB.getTuteur() != null) ? normalizeStringUpdate(dbB.getTuteur().getPrenomTuteur()) : null;
	                        newVal = (xmlB.getTuteur() != null) ? normalizeStringUpdate(xmlB.getTuteur().getPrenomTuteur()) : null;
	                        break;

	                    case "cours":
	                        oldVal = dbB.getCours();
	                        newVal = xmlB.getCours();
	                        validateDates(dbB, xmlB, field, message, blockOnChange, requireDoc, perBenef);
	                        if (!areEqual(oldVal, newVal)) {
	                            // Choisir la date de référence (XML dateArrete > sinon DB dateOctroi)
	                            LocalDate referenceDate = null;
	                            if (xmlB.getAgence() != null && xmlB.getAgence().getDetail() != null) {
	                                Declaration dec = xmlB.getAgence().getDetail().getDeclaration();
	                                if (dec != null && dec.getEntete() != null) {
	                                    referenceDate = dec.getEntete().getDateArrete();
	                                }
	                            }
	                            if (referenceDate == null) {
	                                referenceDate = dbB.getDateOctroiChange();
	                            }

	                            // Normaliser à lundi de la semaine
	                            LocalDate weekStart = (referenceDate != null)
	                                    ? referenceDate.with(java.time.DayOfWeek.SATURDAY)
	                                    : null;

	                            BigDecimal coursDB = BigDecimal.ZERO;
	                            if (weekStart != null) {
	                                coursDB = getCoursVenteEURByReferenceDateFromDB(jsonRule, weekStart, "EUR");
	                            }

	                            if (newVal != null && coursDB != null
	                                    && ((BigDecimal) newVal).compareTo(coursDB) == 0) {
	                                // Cours correct → rien à signaler
	                                break;
	                            } else {
	                                perBenef.addViolation(
	                                        String.format("%s : %s → %s (cours attendu=%s)",
	                                                message, oldVal, newVal, coursDB),
	                                        blockOnChange, field, requireDoc
	                                );
	                             // 🚫 On note ce champ comme interdit
	                                perBenef.addForbiddenField(field);
	                            }
	                        }
	                        break;
	                    // add more fields as needed...
	                }


		                if (!"cours".equals(field) && !areEqual(oldVal, newVal)) {
		                    perBenef.addViolation(
		                        String.format("%s : %s → %s", message, oldVal, newVal),
		                        blockOnChange, field, requireDoc
		                    );
		                 // 🚫 On note ce champ comme interdit
		                    perBenef.addForbiddenField(field);
		                }

		            } catch (Exception e) {
		                e.printStackTrace();
		            }
		        }
		    }

		    return result;
		}
		
		/* to avoid null use this  after the switch*/
		//if (!Objects.equals(oldVal, newVal)) {    perBenef.addViolation(      String.format("%s : %s → %s", message, safeStr(oldVal), safeStr(newVal)),      blockOnChange, field, requireDoc   );		}

		private String safeStr(Object val) {
		    return (val == null) ? "∅" : val.toString();
		}
		private boolean areEqual(Object oldVal, Object newVal) {
		    if (oldVal == null && newVal == null) return true;
		    if (oldVal == null || newVal == null) return false;

		    if (oldVal instanceof BigDecimal && newVal instanceof BigDecimal) {
		        return ((BigDecimal) oldVal).compareTo((BigDecimal) newVal) == 0;
		    }
		    return Objects.equals(oldVal, newVal);
		}

		/** ✅ Normalise String : trim + convertit "" en null */
		private String normalizeStringUpdate(String s) {
		    return (s == null || s.trim().isEmpty()) ? null : s.trim();
		}

		private void validateDates(Beneficiaire dbB, Beneficiaire xmlB,
                String field, String message,
                boolean blockOnChange, boolean requireDoc,
                BeneficiaryValidationResult perBenef) {
LocalDate dateArreteXml = null;
if (xmlB.getAgence() != null && xmlB.getAgence().getDetail() != null) {
Declaration decXml = xmlB.getAgence().getDetail().getDeclaration();
if (decXml != null && decXml.getEntete() != null) {
 dateArreteXml = decXml.getEntete().getDateArrete();
}
}

LocalDate dateArreteDb = null;
if (dbB.getAgence() != null && dbB.getAgence().getDetail() != null) {
Declaration decDb = dbB.getAgence().getDetail().getDeclaration();
if (decDb != null && decDb.getEntete() != null) {
 dateArreteDb = decDb.getEntete().getDateArrete();
}
}

LocalDate dateOctroiDb = dbB.getDateOctroiChange();
LocalDate dateOctroiXml = xmlB.getDateOctroiChange();

// 🔹 Règle 1 : DateArrete XML doit être = DateOctroi XML
if (dateArreteXml != null && dateOctroiXml != null && !dateArreteXml.equals(dateOctroiXml)) {
perBenef.addViolation(
 String.format("Erreur: DateArrete XML (%s) ≠ DateOctroi XML (%s)",
     dateArreteXml, dateOctroiXml),
 true, field, requireDoc
);
return; // stop ici
}

// 🔹 Règle 2 : DateArrete XML ≠ DateArrete DB → blocage
if (dateArreteXml != null && dateArreteDb != null && !dateArreteXml.equals(dateArreteDb)) {
perBenef.addViolation(
 String.format("Blocage: DateArrete XML (%s) ≠ DateArrete DB (%s)",
     dateArreteXml, dateArreteDb),
 true, field, requireDoc
);
return;
}

// 🔹 Règle 3 : cas spécial → on autorise la maj mais on trace
if (dateArreteXml != null && dateArreteDb != null
&& dateArreteXml.equals(dateArreteDb)
&& dateArreteXml.equals(dateOctroiXml)
&& dateOctroiDb != null && !dateOctroiDb.equals(dateOctroiXml)) {

perBenef.addViolation(
 String.format("Modification DateOctroi autorisée: DB=%s → XML=%s",
     dateOctroiDb, dateOctroiXml),
 blockOnChange, field, requireDoc
);
}
}

		
		public UpdateValidationResult validateUpdateRulesNoReflection_1( List<BeneficiaireMatchResult> resultBenef,    List<ValidationRuleEntity> rules ) {
		    UpdateValidationResult result = new UpdateValidationResult();
		    ObjectMapper mapper = new ObjectMapper();

		    Map<String, ValidationRuleEntity> ruleMap = rules.stream()
		            .collect(Collectors.toMap(r -> r.getFieldName().toLowerCase(), r -> r));

		    for (BeneficiaireMatchResult match : resultBenef) {
		        Beneficiaire dbB = match.getSelectedMatchB();
		        Beneficiaire xmlB = match.getXmlBeneficiaire();
		        if (dbB == null || xmlB == null) continue;

		        for (Map.Entry<String, ValidationRuleEntity> entry : ruleMap.entrySet()) {
		            String field = entry.getKey();
		            ValidationRuleEntity rule = entry.getValue();

		            try {
		                JsonNode jsonRule = mapper.readTree(rule.getValidationRule());
		                boolean blockOnChange = jsonRule.path("blockOnChange").asBoolean(false);
		                boolean requireDoc = jsonRule.path("requireDocument").asBoolean(false);
		                String message = jsonRule.path("message").asText("Modification non autorisée");

		                Object oldVal = null;
		                Object newVal = null;

		                switch (field) {
		                    case "ninbeneficiaire":
		                        oldVal = dbB.getNinBeneficiaire();
		                        newVal = xmlB.getNinBeneficiaire();
		                        break;
		                    case "nombeneficiaire":
		                        oldVal = dbB.getNomBeneficiaire();
		                        newVal = xmlB.getNomBeneficiaire();
		                        break;
		                    case "prenombeneficiaire":
		                        oldVal = dbB.getPrenomBeneficiaire();
		                        newVal = xmlB.getPrenomBeneficiaire();
		                        break;
		                    case "numeropassport":
		                        oldVal = dbB.getNumeroPassport();
		                        newVal = xmlB.getNumeroPassport();
		                        break;
		                    case "dateallez":
		                        oldVal = dbB.getDateAllez();
		                        newVal = xmlB.getDateAllez();
		                        break;
		                    case "dateretour":
		                        oldVal = dbB.getDateRetour();
		                        newVal = xmlB.getDateRetour();
		                        break;
		                    case "cours":
		                        oldVal = dbB.getCours();
		                        newVal = xmlB.getCours();
		                        if (jsonRule.path("checkCotation").asBoolean(false)) {
		                     //       if (!isCoursValidForDate(xmlB)) {
		                      //          result.addViolation(message, blockOnChange, field, requireDoc);
		                       //         continue;
		                        //    }
		                        }
		                        break;
		                    // add more fields as needed...
		                }

		                if (!Objects.equals(oldVal, newVal)) {
		                    // removed 19/8/25 result.addViolation(               String.format("%s : %s → %s", message, oldVal, newVal),                 blockOnChange, field, requireDoc              );
		                }

		            } catch (Exception e) {
		                e.printStackTrace();
		            }
		        }
		    }

		    return result;
		}


		// ─────────────────────────────────────────────────────────────────────────
		// 1. SET anneeAllocation on each XML beneficiaire → based on dateAllez
//		    anchor MM-dd is extracted from alc_start_date automatically every year
		//
//		    dateAllez = 2026-06-24 → anchor = 2026-07-20 → 06-24 < 07-20 → 2025
//		    dateAllez = 2026-07-20 → anchor = 2026-07-20 → equal           → 2026
//		    dateAllez = 2025-08-01 → anchor = 2025-07-20 → 08-01 >= 07-20  → 2025
//		    dateAllez = 2027-03-10 → anchor = 2027-07-20 → 03-10 < 07-20   → 2026
		// ─────────────────────────────────────────────────────────────────────────
		public static int computeAnneeAllocation(LocalDate dateAllez, String alcStartDate) {
		    LocalDate base = LocalDate.parse(alcStartDate); // 2025-07-20 → anchor MM-dd = 07-20

		    // Rebuild the anchor date in the same calendar year as dateAllez
		    LocalDate anchor = LocalDate.of(
		            dateAllez.getYear(),
		            base.getMonthValue(),   // 7
		            base.getDayOfMonth());  // 20

		    // Before the anchor → still previous cycle; on/after → current cycle
		    return dateAllez.isBefore(anchor)
		            ? dateAllez.getYear() - 1
		            : dateAllez.getYear();
		}
		

		// ─────────────────────────────────────────────────────────────────────────
		// 2. FETCH WINDOW for DB duplicate check → based on today, not dateAllez
//		    Returns [cycleStart inclusive, exclusiveEnd exclusive]
//		    Used once per upload, before the beneficiaire loop
		//
//		    today = 2026-06-24 → [2025-07-20, 2026-07-20)
//		    today = 2026-07-20 → [2026-07-20, 2027-07-20)
//		    today = 2026-01-10 → [2025-07-20, 2026-07-20)
		// ─────────────────────────────────────────────────────────────────────────
		public static LocalDate[] computeAllocationPeriod(String alcStartDate) {
		    LocalDate base  = LocalDate.parse(alcStartDate); // 2025-07-20
		    LocalDate today = LocalDate.now();

		    // Anchor for this calendar year
		    LocalDate anchor = LocalDate.of(
		            today.getYear(),
		            base.getMonthValue(),
		            base.getDayOfMonth());

		    LocalDate cycleStart = today.isBefore(anchor)
		            ? anchor.minusYears(1)  // still in previous year's cycle
		            : anchor;               // in current year's cycle

		    return new LocalDate[]{ cycleStart, cycleStart.plusYears(1) }; // exclusive end for < in query
		}
		
		private LocalDate[] computeActiveAllocationPeriod(
		        LocalDate baseStartDate, LocalDate today) {

		    LocalDate start = baseStartDate.withYear(today.getYear());

		    if (today.isBefore(start)) {
		        start = start.minusYears(1);
		    }

		    LocalDate end = start.plusYears(1); // ← was .minusDays(1) — removed

		    return new LocalDate[]{ start, end };
		}
		
		
			
			// Check if the code exists in the map
			/*
			 * if (!mapPays.containsKey(codePaysVisiter)) { addErrorValidService("H",
			 * "Le CodePaysVisiter (" + codePaysVisiter + ") est invalide.", businessErrors,
			 * lowErrors, beneficiaire.getNinBeneficiaire()); } // Check if the expected
			 * country name matches the one in the map else if
			 * (!normalizeString(mapPays.get(codePaysVisiter)).equalsIgnoreCase(
			 * normalizeString(paysVisiter))) { addErrorValidService("L", "Le PaysVisiter ("
			 * + paysVisiter + ") ne correspond pas au code (" + codePaysVisiter +
			 * ").",businessErrors, lowErrors, beneficiaire.getNinBeneficiaire()); }
			 */
		//}





     // Méthode de validation de format
		/*
		 * private boolean isValidDate(String dateStr) { try { parseDate(dateStr);
		 * return true; } catch (DateTimeParseException e) { return false; } }
		 */
        
		/*
		 * private boolean isValidDate(String dateStr) { if (dateStr == null) return
		 * false;
		 * 
		 * DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
		 * .withResolverStyle(ResolverStyle.STRICT); // Validation stricte des dates
		 * 
		 * try { LocalDate.parse(dateStr.trim(), formatter); return true; } catch
		 * (DateTimeParseException e) { return false; } }
		 */
        
		/*
		 * private void validateBeneficiaire(Beneficiaire benef, List<String> errors) {
		 * // Validation NIN String nin = benef.getNinBeneficiaire(); if (nin != null) {
		 * nin = nin.trim(); if (nin.length() != 18) {
		 * errors.add("NIN Beneficiaire doit contenir 18 caractères: " + nin); } }
		 * 
		 * // Validation Numéro Passeport String passport = benef.getNumeroPassport();
		 * if (passport != null) { passport = passport.trim(); if (passport.length() !=
		 * 9) { errors.add("Numero Passport doit contenir 9 caractères: " + passport); }
		 * }
		 * 
		 * // Validation Dates validateDate(benef.getDateOctroiChange(),
		 * "Date Octroi Change", errors); validateDate(benef.getDateAllez(),
		 * "Date Allez", errors); validateDate(benef.getDateRetour(), "Date Retour",
		 * errors); }
		 */
        
    
	//@Transactional
	public Declaration parseAndSaveXml_1(InputStream xmlFile,Long numUpload) throws JAXBException {
		String idD=null;
		System.err.println("in alc service parse methode");
		JAXBContext context = JAXBContext.newInstance(Declaration.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();

        // Unmarshal the XML file to Java objects
        Declaration declaration = (Declaration) unmarshaller.unmarshal(xmlFile);
        //idD=formatDate(declaration.getEntete().getDateArrete(), declaration.getEntete().getEtablissementDeclarant());
        
        //idD=formatDate(declaration.getEntete().getDateArrete(), declaration.getEntete().getEtablissementDeclarant());   removed 12/03/25 after date arreter is now LocalDate not String
        //System.err.println("id declaration xml: "+idD);
       
        
        Declaration decTable= new Declaration(); // 22/01/25    aded new to avoid dead code but it is ----> getDeclarationById(idD);
        //System.err.println("id declaration BD"+decTable.getId());
       
        
        if(decTable!=null && decTable.getId()!=null) {
        	System.err.println("declaration existe en bd");
        	idD=incrementId(idD);
        	System.err.println("new id: "+idD);
        	//idD=idD+"_"+1;
        }else {
        	System.err.println("decla not in db");
        	//idD=idD
        }
        
        if(idD!=null) {
      // 22/01/25 	System.err.println("idD not null"); 22/01/25
      //  22/01/25	declaration.setId(idD);  22/01/25
       // 22/01/25 	declaration.setNumUpload(numUpload);22/01/25
        	
        }
        
     // Set ID for Entete
        if (declaration.getEntete() != null) {
         //   declaration.getEntete().setId(idD);  22/01/25
        }
        
        if(declaration.getDetail()!=null) {
        	for (Detail detail : declaration.getDetail()) {
         //22/01/25       detail.setId(idD + "_" + detail.hashCode()); // Unique ID for each Detail
                detail.setDeclaration(declaration); // Ensure bi-directional mapping
                
                if(detail.getAgences()!=null) {
                	for(Agence agence:detail.getAgences()) {
                		agence.setDetail(detail);
           //  22/01/25   		agence.setIdAgence(agence.getCodeAgence()+"_"+idD); 
                		for(Beneficiaire beneficiaire: agence.getBeneficiaires()) {
                			beneficiaire.setAgence(agence);
            //22/01/25    			beneficiaire.setIdBenef(beneficiaire.getNinBeneficiaire()+"_"+idD);
                		}
                	}
                }
            }
        }

        // Save the parsed data to the database
        declarationRepository.save(declaration);

       // System.out.println("XML data successfully saved to the database.");
        LOGGER.info("XML data successfully saved to the database.");
		return declaration;
    }
	
	public  String formatDate(String rawDate, String org) {
	    // Remove unwanted characters from the date
	    String normalizedDate = rawDate.replace("/", "").replace(".", "").replace("-", "");

	    // Extract the day, month, and last two digits of the year
	    String dayMonth = normalizedDate.substring(0, 4); // "3103" (Day + Month)
	    String lastTwoDigitsOfYear = normalizedDate.substring(6); // "24" (Last 2 digits of Year)

	    return dayMonth + lastTwoDigitsOfYear+"_"+org+"_001"; // Combine to get "310324"
	}
	
	public String incrementId(String id) {
		if (id != null && !id.isEmpty()) {
            // Split the string by '_'
            String[] parts = id.split("_");

            if (parts.length == 3) { // Ensure the expected format
                try {
                    // Parse the last part as an integer and increment it
                    int lastPart = Integer.parseInt(parts[2]);
                    lastPart++;

                    // Reconstruct the string with zero-padded incremented value
                    id = String.format("%s_%s_%03d", parts[0], parts[1], lastPart);

                   // System.out.println("Incremented String: " + id);
                } catch (NumberFormatException e) {
                   // System.err.println("Error: The last part of the string is not a valid number.");
                }
            } else {
                //System.err.println("Error: The string format is not valid.");
            }
        } else {
           // System.err.println("Error: The string is null or empty.");
        }
		
		return id;
	}
	
	private List<BeneficiaireProjection> findMatchingBeneficiaires(Beneficiaire xmlBenef, String searchMode,  Map<String, List<BeneficiaireProjection>> benefByNinMap, Map<String, List<BeneficiaireProjection>> benefByPassportMap) {

	    

	    if (xmlBenef == null) return Collections.emptyList();
	    
	 // LinkedHashMap: deduplicates by idBenef, preserves NIN-first insertion order
	    Map<Long, BeneficiaireProjection> resultMap = new LinkedHashMap<>();
	    
	   // removed 14/06/26  Set<BeneficiaireProjection> resultSet = new HashSet<>();

	    String nin = xmlBenef.getNinBeneficiaire();
	    String passport = xmlBenef.getNumeroPassport();

	    // 1️ Lookup by NIN if allowed and valid
	    if (!"P".equalsIgnoreCase(searchMode) && nin != null && !nin.isEmpty()) {
	        List<BeneficiaireProjection> byNin = benefByNinMap.get(nin);
	      // removed 14/06/26   if (byNin != null) resultSet.addAll(byNin);
	        if (byNin != null) byNin.forEach(b -> resultMap.put(b.getIdBenef(), b));
	    }

	    // 2️ Lookup by Passport if allowed and valid
	    if (!"NIN".equalsIgnoreCase(searchMode) && passport != null && !passport.isEmpty()) {
	        List<BeneficiaireProjection> byPassport = benefByPassportMap.get(passport);
	       // removed 14/06/26  if (byPassport != null) resultSet.addAll(byPassport);
	        if (byPassport != null) byPassport.forEach(b -> resultMap.put(b.getIdBenef(), b));
	    }

	    //return new ArrayList<>(resultSet);
	    return new ArrayList<>(resultMap.values());
	}
	
	
	private void ensureReferentialCacheLoaded(CacheKey key) {
		List<?> cached = referentialCache.get(key);
		if (cached == null || cached.isEmpty()) {
			LOGGER.warn("ReferentialCache [{}] vide — tentative de rechargement", key);
			try {
				referentialCacheLoader.reload(key);
				LOGGER.info("ReferentialCache [{}] rechargé", key);
			} catch (Exception ex) {
				LOGGER.error("Impossible de recharger ReferentialCache [{}] : {}", key, ex.getMessage());
			}
		}
	}


	public int getTotalBeneficiairesProgress() {
		return totalBeneficiairesProgress;
	}

	public void setTotalBeneficiairesProgress(int totalBeneficiairesProgress) {
		this.totalBeneficiairesProgress = totalBeneficiairesProgress;
	}

	public int getProcessedBeneficiaires() {
		return processedBeneficiaires;
	}

	public void setProcessedBeneficiaires(int processedBeneficiaires) {
		this.processedBeneficiaires = processedBeneficiaires;
	}

	public int getProgressPercentage() {
		return progressPercentage;
	}

	public void setProgressPercentage(int progressPercentage) {
		this.progressPercentage = progressPercentage;
	}

	public String getCurrentStatus() {
		return currentStatus;
	}

	public void setCurrentStatus(String currentStatus) {
		this.currentStatus = currentStatus;
	}

	public boolean isProcessing() {
		return isProcessing;
	}

	public void setProcessing(boolean isProcessing) {
		this.isProcessing = isProcessing;
	}

	
	
	
}
