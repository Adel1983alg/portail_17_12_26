package dz.ba.portail.service;

import java.io.InputStream;
import java.math.BigDecimal;
//import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
//import javax.validation.ValidationException;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;

import org.hibernate.TransientPropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import dz.ba.portail.model.AgenceBanque;
import dz.ba.portail.model.AgenceTransaction;
import dz.ba.portail.model.BeneficiaireTransaction;
import dz.ba.portail.model.EmetteurTransaction;
import dz.ba.portail.model.Monnaie;
import dz.ba.portail.model.Pay;
import dz.ba.portail.model.TransactionDeclaration;
import dz.ba.portail.model.TransactionInfo;
import dz.ba.portail.repo.CanalRepository;
import dz.ba.portail.repo.CategorieClientRepo;
import dz.ba.portail.repo.IEntiteTransaction;
import dz.ba.portail.repo.ModePaiementRepository;
import dz.ba.portail.repo.NatureOperationRepo;
import dz.ba.portail.repo.StatutTransactionRepo;
import dz.ba.portail.repo.TypeTransactionBankRepo;

// removed 22/02/26  because not used @Service
@Service
@Transactional(readOnly = true)  // added 24/02/26
public class TransactionXmlService {
	private static final Logger LOGGER = LoggerFactory.getLogger(TransactionXmlService.class);
	private PayService payService;
	private MonService monService;
	private AgenceBanqueService agenceBanqueService;
	private JdbcTemplate jdbcTemplate;
	//private LoadRef loadRef;
	private CanalRepository canalRepository;
	private TypeTransactionBankRepo typeTransactionBankRepo;
	private ModePaiementRepository modePaiementRepository;
	private StatutTransactionRepo statusTransactionRepo;
	private NatureOperationRepo natureOperationRepo;
	private CategorieClientRepo categorieClientRepo;

	private ObjectMapper objectMapper = new ObjectMapper();
	
	
	public TransactionXmlService(PayService payService, MonService monService, AgenceBanqueService agenceBanqueService, JdbcTemplate jdbcTemplate,// LoadRef loadRef,
			CanalRepository canalRepository, TypeTransactionBankRepo typeTransactionBankRepo, ModePaiementRepository modePaiementRepository, StatutTransactionRepo statusTransactionRepo,
			NatureOperationRepo natureOperationRepo, CategorieClientRepo categorieClientRepo) {
		super();
		this.payService = payService;
		this.monService = monService;
		this.agenceBanqueService = agenceBanqueService;
		this.jdbcTemplate = jdbcTemplate;
		//this.loadRef=loadRef;
		this.canalRepository=canalRepository; this.typeTransactionBankRepo=typeTransactionBankRepo; this.modePaiementRepository=modePaiementRepository; this.statusTransactionRepo= statusTransactionRepo;
		this.natureOperationRepo=natureOperationRepo; this.categorieClientRepo=categorieClientRepo;
	}

	public <T> T loadRef(String code, JpaRepository<T, String> repo, String refName, String referenceTransaction,List<String> errors) {
	    
		if (code == null || code.trim().isEmpty()) {
	        errors.add("Transaction " + referenceTransaction+" | " +refName + " code is missing");
	        return null;
	    }
		return repo.findById(code.trim()).orElseGet(() ->  //orElseThrow(() -> 
	        // this will trhow the first error occured new RuntimeException("Unknown " + refName + " code: " + code)
		{
            errors.add("Transaction " + referenceTransaction+" -> Unknown " + refName + " code: " + code);
            return null;
        });
	}


	public TransactionDeclaration parseAndValidateXMLTransaction(InputStream xmlStream,List<String> businessErrors, String codeOrg,List<String> lowErrors,String id_organisme,String fileHash,String userName, String org_abreviation,
			String fileName) throws Exception {
       try {
    	   MDC.put("BankName", org_abreviation);  // added 10/6/25
   		   MDC.put("UserName", userName);
   		   System.err.println("parse and");
   		// Load XSD schema
           //SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
           //Schema schema = sf.newSchema(new File("transaction-schema.xsd"));       
           
           // Set schema for validation during unmarshalling
           //unmarshaller.setSchema(schema);
           
           // Unmarshal and validate
           
        // 1. Unmarshal XML to entity
   		   System.err.println("in parse And Validate XML");
           JAXBContext context = JAXBContext.newInstance(TransactionDeclaration.class);
           Unmarshaller unmarshaller = context.createUnmarshaller();
           TransactionDeclaration declaration = (TransactionDeclaration) unmarshaller.unmarshal(xmlStream);
           
           // 2. Set metadata from session
           declaration.setCodeBank(codeOrg);
           //declaration.setNomFichier(fileName);
           //declaration.setNewFilename(codeFile);
           declaration.setStatutImport("EN_COURS");
           declaration.setDateDeclaration(LocalDate.now());
           declaration.setDateTimeUpDeclaration(LocalDateTime.now());
           //declaration.setEnvoi(1);
           declaration.setUsername(userName);
           declaration.setVersion(1);
           
           //declaration.setCodeDeclaration(declaration.getCodeDeclaration());
           //declaration.set
           
        // 4. Process each AgenceTransaction wrapper and flatten to transactions
           List<TransactionInfo> allTransactions = new ArrayList<>();
           int totalTransactions = 0;
           BigDecimal totalMontant = BigDecimal.ZERO;
           Set<String> currencies = new HashSet<>();
           List<Pay>liPays = payService.getAllPays();
       	LOGGER.info("Fetched {} Pays entries", liPays.size());
       	Map<String, String> mapPays = new HashMap<String, String>();
       	mapPays = liPays.stream().collect(Collectors.toMap(Pay::getIso_numerique, Pay::getPays));
       	//mapPays = liPays.stream().collect(Collectors.toMap( Pay::getIso_numerique, Pay::getPays,    (existing, replacement) -> existing )); // Keep the first one found
       	mapPays.putIfAbsent("012", "Algérie");
       	LOGGER.info("Fetched and mapped {} Pays entries", mapPays.size());
       	List<Monnaie>liMonn = monService.getAllMonnaie();
   		List<String>liCodeMon = liMonn.stream().map(Monnaie::getCode).collect(Collectors.toList());
   		LOGGER.info("Fetched and mapped {} Monnaie entries", liCodeMon.size());
   	// Ensure "DZD" (Dinar Algérien) exists
   		String defaultCurrency = "DZD";
   		if (!liCodeMon.contains(defaultCurrency)) {
   		    //LOGGER.warn("Currency code '{}' not found in database — adding it temporarily", defaultCurrency);

   		    // Add to the list (for immediate in-memory use)
   		    liCodeMon.add(defaultCurrency);
   		 LOGGER.info("Added missing currency '{}' to the database", defaultCurrency);
   		}
   		Map<String, BigDecimal> montantByMonnaie = new HashMap<>();
    	Map<String, Integer> transactionsByAgence = new HashMap<>(); 
    	int totalTrAgence = 0; // Accumulator for total beneficiaires
           for (AgenceTransaction wrapper : declaration.getAgences()) {
               String codeAgence = wrapper.getCodeAgence();
               String nomAgence = wrapper.getNomAgence();
               System.err.println("code agence XML: "+codeAgence);
               // Get or create AgenceTransBank (reusable master data)
              // AgenceTransaction agenceTransBank = getOrCreateAgenceTransBank(codeAgence, nomAgence);
               AgenceBanque agenceBank = getOrCreateAgenceTransBank(codeAgence, nomAgence,org_abreviation);
               System.err.println("agence banque : "+agenceBank);
               int nbTR = wrapper.getTransactions().size();
               LOGGER.info("Agence Processing {} Transactions", nbTR);
               if (codeAgence != null) {
                   transactionsByAgence.put(
                       codeAgence,
                       transactionsByAgence.getOrDefault(codeAgence, 0) + nbTR
                   );
               }
               // Process each transaction in this agency
               for (TransactionInfo tx : wrapper.getTransactions()) {
                   System.err.println("in tx: "+tx.getMonnaie());
                   System.err.println("in tx heure: "+tx.getHeureTransaction());
                   
                   //LocalTime t = tx.getHeureTransaction();
                  // if (t != null) {
                       //tx.setHeureTransaction( Timestamp.valueOf(LocalDate.of(1970,1,1).atTime(t)) );
                       //tx.setHeureTransactionTime(t.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
                   //}
            //	   int nbTR = wrapper.getTransactions().size();
            	   totalTrAgence += nbTR; // Accumulate                            
                 
                  
                   
                // Update the count of Transactions for this CodeAgence
                   
				/*
				 * if (codeAgence != null) {
				 * System.err.println("in tx code agence not null:"+codeAgence);
				 * transactionsByAgence.put(codeAgence,transactionsByAgence.getOrDefault(
				 * codeAgence, 0) + nbTR); }
				 */
                   if (tx.getMonnaie() != null && tx.getMontant() != null) {
       	            montantByMonnaie.put(tx.getMonnaie(), montantByMonnaie.getOrDefault(tx.getMonnaie(), BigDecimal.ZERO).add(tx.getMontant()));
       	           }
            	   // Link to declaration
                   tx.setDeclaration(declaration);
                   
                   // Link to AgenceTransBank (FK reference)
                   tx.setAgenceBanque(agenceBank);
                   
                   // Link emetteur and beneficiaire bidirectionally
                   if (tx.getEmetteur() != null) {
                       tx.getEmetteur().setTransaction(tx);
                   }
                   if (tx.getBeneficiaire() != null) {
                       tx.getBeneficiaire().setTransaction(tx);
                   }
                   
                   allTransactions.add(tx);
                   totalTransactions++;
                   if (tx.getMonnaie() != null) {
                	    currencies.add(tx.getMonnaie());
                	}
                   totalMontant = totalMontant.add(tx.getMontant());
                   
                   tx.setCodeBank(codeOrg);
                   //tx.setNumUpload(numUpload);
                   String refTx = tx.getReferenceTransaction();
                   
                   tx.setCanal(loadRef(tx.getCodeCanal(), canalRepository, "Canal", refTx,businessErrors));

                   tx.setTypeTransaction(
                       loadRef(tx.getCodeTypeTransaction(), typeTransactionBankRepo, "TypeTransaction", refTx,businessErrors)
                   );

                   tx.setModePaiement(
                       loadRef(tx.getCodeModePaiement(), modePaiementRepository, "ModePaiement", refTx,businessErrors)
                   );

                   tx.setStatut(
                       loadRef(tx.getCodeStatut(), statusTransactionRepo, "Statut", refTx,businessErrors)
                   );

                   tx.setNatureOperation(
                       loadRef(tx.getCodeNatureOperation(), natureOperationRepo, "NatureOperation", refTx,businessErrors)
                   );

                   tx.setCategorieClient(
                       loadRef(tx.getCodeCategorieClient(), categorieClientRepo, "CategorieClient", refTx,businessErrors)
                   );

                   
               }
           }
           
           // 5. Set flattened transactions list
           declaration.setTransactions(allTransactions);
           
           // 6. Validate referential codes (pays, devise, etc.)
           validateReferentialCodes(declaration,liCodeMon,mapPays,businessErrors);
           
           // 7. Calculate and set summary
           declaration.setNbrTransaction(totalTransactions);
           if (currencies.size() == 1) {
        	    declaration.setTotalValeur(totalMontant);
        	} else {
        	    declaration.setTotalValeur(BigDecimal.ZERO);
        	    LOGGER.info("Déclaration multidevise : " + currencies+ ". Le montant total ne peut pas être calculé.");
        	    //businessErrors.add("Déclaration multidevise : " + currencies+ ". Le montant total ne peut pas être calculé." );
        	}
           //declaration.setTotalValeur(totalMontant);
           declaration.setStatutImport("VALIDE");
           
           LOGGER.info("Successfully imported {} transactions from {} agencies for organisme: {}", totalTransactions, declaration.getAgences().size(), codeOrg);
           
           String montantByMonnaieJson = "{}"; // Default empty JSON
       	   String transactionsByAgenceJson = "{}";
       	try {
       	    montantByMonnaieJson = objectMapper.writeValueAsString(montantByMonnaie);
       	    transactionsByAgenceJson = objectMapper.writeValueAsString(transactionsByAgence);
       	} catch (Exception e) {
       	    LOGGER.info("Error converting montantByMonnaie to JSON", e);
       	}
       	declaration.setMontantByMonnaie(montantByMonnaieJson);
       	int maxLength = 3500;
    	// Store truncated version in VARCHAR2(2500)
    	if (transactionsByAgenceJson.length() > maxLength) {
    	    declaration.setTransactionByAgence(transactionsByAgenceJson.substring(0, maxLength));
    	} else {
    	    declaration.setTransactionByAgence(transactionsByAgenceJson);
    	}
    	
   // 	if (!businessErrors.isEmpty()) {
   // 		LOGGER.info("Business validation errors: {}", businessErrors);
    		//throw new ValidationException("Validation errors: " + String.join(", ", businessErrors));
    //    }
           
           return declaration;// (TransactionDeclaration) unmarshaller.unmarshal(xmlStream); 
       
	} catch (JAXBException e) {
        LOGGER.error("XML parsing error for file: {}", fileName, e);
        throw new RuntimeException("Failed to parse XML: " + e.getMessage(), e);
        /* }catch (Exception e) {
        LOGGER.error("Error importing XML file: {}", fileName, e);
        throw new RuntimeException("Failed to import: " + e.getMessage(), e);
    }*/
		
    }catch (TransientPropertyValueException e) {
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
	        throw new Exception("Failed to parse and save XML constraint violation", e);
	
	 } catch (Exception  e) {
	        // Log the exception
	           LOGGER.info("Transaction SERVICE EXCEPTION while parsing and saving XML: " + e);
	           //LOGGER.error("Error importing XML file: {}", fileName, e);
	        e.printStackTrace();

	        // Rethrow the exception to propagate it
	        throw new Exception("Transaction  SERVICE Failed to parse and save XML", e);
	    }

	
	}
	
	/**
     * Get existing AgenceTransBank or create new one
     * KEY METHOD: Reuses agencies across days!
     * 
     * Day 1: CodeAgence="00108" → Creates AgenceTransBank with id="00108"
     * Day 2: CodeAgence="00108" → Reuses existing AgenceTransBank id="00108"
     */
    private AgenceBanque getOrCreateAgenceTransBank(String codeAgence, String nomAgence, String org_abreviation) {
    	Optional<AgenceBanque> existingOpt = agenceBanqueService.findAgenceBankByCodeAgence(codeAgence); //findAgenceBankByCode(codeAgence);
    	if (existingOpt.isPresent()) {
           System.err.println("agence banque exit ");
    		// Agency already exists — just return it (no need to update, codeAgence is stable)
           AgenceBanque existing = existingOpt.get();
           LOGGER.info("Agence already exists: {} - {}", codeAgence, existing.getAgence());
            return existing;
        } else {
            // Create new
        	System.err.println("agence banque not exit ");
            AgenceBanque newAgence = new AgenceBanque();
            newAgence.setCodeAgence(codeAgence);
            newAgence.setAgence(nomAgence);
            newAgence.setSigle(org_abreviation);   // optional if applicable
            newAgence.setWilaya(null);
            AgenceBanque saved = agenceBanqueService.saveAgenceBanque(newAgence);
            LOGGER.info("Created new AgenceBanque: {} - {}", codeAgence, nomAgence);
            return saved;
        }
    }
    
    /**
     * Validate that all referential codes exist in database
     */
    
    private void validateReferentialCodes(      TransactionDeclaration declaration,     List<String> liCodeMonnaie,      Map<String, String> mapPays, List<String> businessErrors) {
        //List<String> errors = new ArrayList<>();

        for (TransactionInfo tx : declaration.getTransactions()) {
        	String refTransaction = tx.getReferenceTransaction();
            // ============================================================
            // 1. VALIDATION DES RÉFÉRENTIELS : PAYS + MONNAIE
            // ============================================================
            if (isNotEmpty(tx.getCodePaysOrigine()) &&
                !mapPays.containsKey(tx.getCodePaysOrigine())) {
                businessErrors.add("Transaction " + refTransaction +" -> Code pays origine invalide: " + tx.getCodePaysOrigine());
            }

            if (isNotEmpty(tx.getCodePaysDestination()) &&
                !mapPays.containsKey(tx.getCodePaysDestination())) {
                businessErrors.add("Transaction " + refTransaction +" -> Code pays destination invalide: " + tx.getCodePaysDestination());
            }

            if (isNotEmpty(tx.getMonnaie()) &&
                !liCodeMonnaie.contains(tx.getMonnaie())) {
                businessErrors.add("Transaction " + refTransaction +" -> Code monnaie invalide: " + tx.getMonnaie());
            }


            // ============================================================
            // 2. VALIDATION ÉMETTEUR
            // ============================================================
            if (tx.getEmetteur() != null) {
                EmetteurTransaction e = tx.getEmetteur();

                // Nationalité & pays résidence
                if (isNotEmpty(e.getCodeNationalite()) &&
                    !mapPays.containsKey(e.getCodeNationalite())) {
                    businessErrors.add("Transaction " + refTransaction + " -> Invalid emetteur nationalite: " + e.getCodeNationalite());
                }

                if (isNotEmpty(e.getCodePaysResidence()) &&
                    !mapPays.containsKey(e.getCodePaysResidence())) {
                	businessErrors.add("Transaction " + refTransaction +" -> Invalid emetteur pays residence: " + e.getCodePaysResidence());
                }

                validateEntite("Emetteur", e, businessErrors,refTransaction);
            }


            // ============================================================
            // 3. VALIDATION BÉNÉFICIAIRE
            // ============================================================
            if (tx.getBeneficiaire() != null) {
                BeneficiaireTransaction b = tx.getBeneficiaire();

                // Nationalité & pays résidence
                if (isNotEmpty(b.getCodeNationalite()) &&
                    !mapPays.containsKey(b.getCodeNationalite())) {
                	businessErrors.add("Transaction " + refTransaction +" -> Invalid beneficiaire nationalite: " + b.getCodeNationalite());
                }

                if (isNotEmpty(b.getCodePaysResidence()) &&
                    !mapPays.containsKey(b.getCodePaysResidence())) {
                	businessErrors.add("Transaction " + refTransaction +" -> Invalid beneficiaire pays residence: " + b.getCodePaysResidence());
                }

                validateEntite("Beneficiaire", b, businessErrors,refTransaction);
            }
        }

		/*
		 * if (!businessErrors.isEmpty()) { throw new
		 * ValidationException("Validation errors: " + String.join(", ",
		 * businessErrors)); }
		 */
    }

    private void validateEntite(String label, IEntiteTransaction entite, List<String> errors,String refTransaction) {

        Integer type = entite.getTypeEntite();  // 1 = Personne, 0 = Entreprise
        String nin = trim(entite.getNin());
        String nif = trim(entite.getNif());

        // ============================
        // PERSONNE (TypeEntite = 1)
        // ============================
        if (type != null && type == 1) {

            if (isEmpty(entite.getNom()) || isEmpty(entite.getPrenom())) {
                errors.add("Transaction " + refTransaction + " -> "+label + " : Nom et Prenom obligatoires pour une personne");
            }

            if (isEmpty(nin)) {
                errors.add("Transaction " + refTransaction +" -> "+label + " : Pour une personne, le NIN est obligatoire.");
            } else if (nin.length() != 14) {
                errors.add("Transaction " + refTransaction +" -> "+label + " : Le NIN doit contenir exactement 14 chiffres.");
            }

            return;
        }


        // ============================
        // ENTREPRISE (TypeEntite = 0)
        // ============================
        if (type != null && type == 0) {  // ENTREPRISE

            // Raison sociale obligatoire
            if (isEmpty(entite.getRaisonSociale())) {
                errors.add("Transaction " + refTransaction +" -> "+label + " : Raison sociale obligatoire pour une entreprise.");
            }

            boolean nifOk = false;
            boolean ninOk = false;

            // ---- Vérification NIF ----
            if (isNotEmpty(nif)) {
                if (nif.length() == 15) {
                    nifOk = true; // NIF valide → OK
                } else {
                    // NIF existe mais invalide → on vérifie ensuite NIN
                    errors.add("Transaction " + refTransaction +" -> "+label + " : NIF doit contenir 15 chiffres.");
                }
            }

            // ---- Vérification NIN (si besoin) ----
            if (!nifOk) { // On ne vérifie NIN QUE si NIF NON valide
                if (isNotEmpty(nin)) {
                    if (nin.length() == 14) {
                        ninOk = true;
                    } else {
                        errors.add("Transaction " + refTransaction +" -> "+label + " : Le NIN fourni doit contenir exactement 14 chiffres.");
                    }
                }
            }

            // ---- Aucune identification valide ----
            if (!nifOk && !ninOk) {
                errors.add("Transaction " + refTransaction +" -> "+label + " : Vous devez fournir soit un NIF (15 chiffres), soit un NIN (14 chiffres).");
            }

            return;
        }


        // Type invalide
        errors.add("Transaction " + refTransaction +" -> "+label + " : TypeEntite invalide : " + type);
    }


    // ====================================================================
    // MÉTHODE FACTORISÉE POUR VALIDATION PERSONNE / ENTREPRISE
    // ====================================================================
    private void validateEntite1(String label, BeneficiaireTransaction entite, List<String> errors) {

        Integer type = entite.getTypeEntite();  // 1 = Personne, 0 = Entreprise
        String nin = trim(entite.getNin());
        String nif = trim(entite.getNif());

        // ============================
        // PERSONNE (TypeEntite = 1)
        // ============================
        if (type != null && type == 1) {

            if (isEmpty(entite.getNom()) || isEmpty(entite.getPrenom())) {
                errors.add(label + " : Nom et Prenom obligatoires pour une personne");
            }

            if (isEmpty(nin)) {
                errors.add(label + " : Pour une personne, le NIN est obligatoire.");
            } else if (nin.length() != 14) {
                errors.add(label + " : Le NIN doit contenir exactement 14 chiffres.");
            }

            return;
        }


        // ============================
        // ENTREPRISE (TypeEntite = 0)
        // ============================
        if (type != null && type == 0) {

            if (isEmpty(entite.getRaisonSociale())) {
                errors.add(label + " : Raison sociale obligatoire pour une entreprise");
            }

            // CAS 1 : NIF présent
            if (isNotEmpty(nif)) {
                if (nif.length() != 15) {
                    errors.add(label + " : Pour une entreprise, le NIF doit contenir exactement 15 chiffres.");
                }
                return; // OK
            }

            // CAS 2 : Pas de NIF → vérifier NIN
            if (isNotEmpty(nin)) {
                if (nin.length() != 14) {
                    errors.add(label + " : Le NIN fourni doit contenir exactement 14 chiffres.");
                }
                return;
            }

            // CAS 3 : Ni NIF ni NIN → ERREUR
            errors.add(label + " : Vous devez fournir soit un NIF (15 chiffres), soit un NIN (14 chiffres).");

            return;
        }

        // Type invalide
        errors.add(label + " : TypeEntite invalide : " + type);
    }


    // ====================================================================
    // HELPERS
    // ====================================================================
    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private boolean isNotEmpty(String s) {
        return !isEmpty(s);
    }

    private String trim(String s) {
        return (s == null ? null : s.trim());
    }

    
    /*
    private void validateReferentialCodes(TransactionDeclaration declaration, List<String> liCodeMonnaie, Map<String,String> mapPays) {
        List<String> errors = new ArrayList<>();
        
        for (TransactionInfo tx : declaration.getTransactions()) {
            // Validate country codes (ISO_NUMERIQUE)
            if (tx.getCodePaysOrigine() != null && !tx.getCodePaysOrigine().isEmpty() &&
                !mapPays.containsKey(tx.getCodePaysOrigine())) {
                errors.add("Invalid country code origine: " + tx.getCodePaysOrigine());
            }
            
            if (tx.getCodePaysDestination() != null && !tx.getCodePaysDestination().isEmpty() &&
                !mapPays.containsKey(tx.getCodePaysDestination())) {
                errors.add("Invalid country code destination: " + tx.getCodePaysDestination());
            }
            
            // Validate currency code
            if (tx.getMonnaie() != null && !liCodeMonnaie.contains(tx.getMonnaie())) {
                errors.add("Invalid currency code: " + tx.getMonnaie());
            }
            
            // Validate emetteur nationalite and pays residence
            if (tx.getEmetteur() != null) {
                if (tx.getEmetteur().getCodeNationalite() != null && 
                    !tx.getEmetteur().getCodeNationalite().isEmpty() &&
                    !mapPays.containsKey(tx.getEmetteur().getCodeNationalite())) {
                    errors.add("Invalid emetteur nationalite: " + tx.getEmetteur().getCodeNationalite());
                }
                
                if (tx.getEmetteur().getCodePaysResidence() != null && 
                    !mapPays.containsKey(tx.getEmetteur().getCodePaysResidence())) {
                    errors.add("Invalid emetteur pays residence: " + tx.getEmetteur().getCodePaysResidence());
                }
                if (tx.getEmetteur().getTypeEntite() == 1) {  // Personne
                    if (tx.getEmetteur().getNom() == null || tx.getEmetteur().getPrenom() == null) {
                        errors.add("Nom et Prenom obligatoires pour une personne");
                    }
                    if (tx.getEmetteur().getNin() == null || tx.getEmetteur().getNin().isEmpty()) {
                    	errors.add("Pour une personne, le NIN est obligatoire.");
                    } else if (tx.getEmetteur().getNin().length() != 14) {
                        errors.add("Pour une personne, le NIN doit contenir exactement 14 chiffres.");
                    }                  
                   
                        
                   

                
                }

                if (tx.getEmetteur().getTypeEntite() == 0) {  // Entreprise
                    if (tx.getEmetteur().getRaisonSociale() == null) {
                        errors.add("Raison sociale obligatoire pour une entreprise");
                    }
                 // CAS 1 : L’entreprise fournit un NIF
                    if (tx.getEmetteur().getNif() != null && !tx.getEmetteur().getNif().isEmpty()) {
                        if (tx.getEmetteur().getNif().length() != 15) {
                            errors.add("Pour une entreprise, le NIF doit contenir exactement 15 chiffres.");
                        }
                       
                    }else {
                    	 // CAS 2 : Pas de NIF → on vérifie si NIN utilisable
                        if (tx.getEmetteur().getNin() != null && !tx.getEmetteur().getNin().isEmpty()) {
                            if (tx.getEmetteur().getNin().length() != 14) {
                                errors.add("Le NIN fourni doit contenir exactement 14 chiffres.");
                            }
                            
                        }
                    }

                   

                    // CAS 3 : Ni NIF ni NIN fourni
                    errors.add("Pour une entreprise, vous devez fournir soit un NIF (15 chiffres), soit un NIN (14 chiffres).");
                }

            }
            
            // Validate beneficiaire nationalite and pays residence
            if (tx.getBeneficiaire() != null) {
                if (tx.getBeneficiaire().getCodeNationalite() != null && 
                    !tx.getBeneficiaire().getCodeNationalite().isEmpty() &&
                    !mapPays.containsKey(tx.getBeneficiaire().getCodeNationalite())) {
                    errors.add("Invalid beneficiaire nationalite: " + tx.getBeneficiaire().getCodeNationalite());
                }
                
                if (tx.getBeneficiaire().getCodePaysResidence() != null && 
                    !mapPays.containsKey(tx.getBeneficiaire().getCodePaysResidence())) {
                    errors.add("Invalid beneficiaire pays residence: " + tx.getBeneficiaire().getCodePaysResidence());
                }
                
                if (tx.getBeneficiaire().getTypeEntite() == 1) {  // Personne
                    if (tx.getBeneficiaire().getNom() == null || tx.getBeneficiaire().getPrenom() == null) {
                        errors.add("Nom et Prenom obligatoires pour une personne");
                    }
                    
                    if (tx.getEmetteur().getNin() == null || tx.getEmetteur().getNin().isEmpty()) {
                    	errors.add("Pour une personne, le NIN est obligatoire.");
                    } else if (tx.getEmetteur().getNin().length() != 14) {
                        errors.add("Pour une personne, le NIN doit contenir exactement 14 chiffres.");
                    }    
                }

                if (tx.getBeneficiaire().getTypeEntite() == 0) {  // Entreprise
                    if (tx.getBeneficiaire().getRaisonSociale() == null) {
                        errors.add("Raison sociale obligatoire pour une entreprise");
                    }
                }

            }
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException("Validation errors: " + String.join(", ", errors));
        }
    }
    */
    public AgenceBanque findAgenceBankByID(String codeAgence) {

		return agenceBanqueService.findAgenceBankByCode(codeAgence);
	}

}
