package dz.ba.portail.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.ALC_XSD_Errors;
import dz.ba.portail.repo.ALCXSDRepo;

@Service
@Transactional
public class ALCXsdErrorService {  // added 26/03/26

	private static final Logger LOGGER = LoggerFactory.getLogger(ALCXsdErrorService.class);
    private ALCXSDRepo alcXsdRepo;
    
    @Autowired private JdbcTemplate jdbcTemplate;

    @Value("${app.db.schema:}")
    private String dbSchema;

    // ─── Tracking statut sauvegarde async ────────────────────────────────────
    private final ConcurrentHashMap<Long, String> dbErrorStatus = new ConcurrentHashMap<>();

    public String getDbErrorStatus(Long idDeclaration) {
        return dbErrorStatus.getOrDefault(idDeclaration, "NONE");
    }
    public void clearDbErrorStatus(Long idDeclaration) {
        dbErrorStatus.remove(idDeclaration);
    }

    public ALCXsdErrorService(ALCXSDRepo alcXsdRepo) {
		//super();
		this.alcXsdRepo = alcXsdRepo;
	}

	public ALC_XSD_Errors saveError(ALC_XSD_Errors error) {
        // ici tu peux ajouter logique métier plus tard
        return alcXsdRepo.save(error);
        
      
    }
	
	@Transactional(readOnly = true)
	public ALC_XSD_Errors findById(Long id) {
        return alcXsdRepo.findById(id).orElse(null);
    }
	
	// Remplacer findById par une méthode qui charge les erreurs
	@Transactional(readOnly = true)
	public Optional<ALC_XSD_Errors> findByIdWithErrors(Long id) {
	    //ALC_XSD_Errors err = alcXsdRepo.findByIdWithErrors(id);
	    
	    return alcXsdRepo.findByIdWithErrors(id);
	    
		/*
		 * Optional<ALC_XSD_Errors> opt = alcXsdRepo.findById(id); opt.ifPresent(e -> {
		 * if (e.getErrors() != null) e.getErrors().size(); }); return opt;
		 */
	}
	
	@Transactional(readOnly = true)
	public ALC_XSD_Errors findByIdOrThrow(Long id) {
	    return alcXsdRepo.findById(id)
	        .orElseThrow(() -> new RuntimeException("ALC_XSD_Errors introuvable avec id=" + id));
	}
	
	@Transactional
	public List<ALC_XSD_Errors> saveAllXsdErrors(List<ALC_XSD_Errors> errors) {
	    return alcXsdRepo.saveAll(errors);
	    // saveAll() fait un batch INSERT si spring.jpa.properties.hibernate.jdbc.batch_size est configuré
	}
	
	/**
     * Sauvegarde synchrone — UNIQUEMENT le parent ALC_XSD_Errors (sans la liste errors).
     * Retourne l'entité avec l'ID généré.
     */
	
	// Dans ALCXsdErrorService — ajouter cette méthode de coordination synchrone
	@Transactional  // ← parent + batch dans la même transaction
	public ALC_XSD_Errors saveErrorSync(ALC_XSD_Errors errors) {
	    // 1. Sauver le parent sans la liste
	    ALC_XSD_Errors saved = saveErrorParentOnly(errors);
	    if (saved == null || saved.getId() == null) {
	        // removed 30/04/26 throw new IllegalStateException("saveErrorSync: parent retourné null");
	    	LOGGER.error("saveErrorSync: saveErrorParentOnly retourné null");
	        return null;  // ← le catch dans le controller gère l'absence d'ID
	        
	    }
	    // 2. Batch insert des details
	    batchInsertErrorDetails(saved.getId(), errors.getErrors());
	    return saved;
	}
	
    @Transactional
    public ALC_XSD_Errors saveErrorParentOnly(ALC_XSD_Errors errors) {
        // Vider la liste avant le save pour que Hibernate ne touche pas alc_error_details
        List<String> errorsList = errors.getErrors();
        errors.setErrors(Collections.emptyList());
        ALC_XSD_Errors saved = alcXsdRepo.saveAndFlush(errors);   // removed because jdbctemplate pour batchInsertErrorDetails ne vas trouver le idError,car jdbctemplate est auto commit direct save(errors);
		/*  expilcation
		 * Hibernate enregistre le parent en mémoire dans son contexte de persistance
		 * mais ne l'écrit pas encore en base. Quand batchInsertErrorDetails utilise
		 * JdbcTemplate (connexion séparée du pool HikariCP), Oracle ne voit pas encore
		 * le parent → ORA-02291.
		 */        errors.setErrors(errorsList); // Remettre pour l'appelant
        return saved;
    }
    
    /**
     * Insert batch de alc_error_details via JdbcTemplate — contourne @ElementCollection.
     * Appelable en @Async ou en sync selon le contexte.
     */
    public void batchInsertErrorDetails(Long alcErrorsId, List<String> errors) {
        if (alcErrorsId == null || errors == null || errors.isEmpty()) return;

        String prefix = (dbSchema != null && !dbSchema.trim().isEmpty()) ? dbSchema.trim() + "." : "";
        String sql = "INSERT INTO " + prefix + "ALC_ERROR_DETAILS "   + "(ALC_ERRORS_ID, ERROR_MESSAGE) VALUES (?, ?)";

        // Préparer les batches de 50
        List<Object[]> batch = new ArrayList<>(errors.size());
        for (String msg : errors) {
            batch.add(new Object[]{alcErrorsId, msg});
        }

        int batchSize = 50;
        int total = batch.size();
        Instant start = Instant.now();

        for (int i = 0; i < total; i += batchSize) {
            int end = Math.min(i + batchSize, total);
            jdbcTemplate.batchUpdate(sql, batch.subList(i, end));
        }

        long ms = Duration.between(start, Instant.now()).toMillis();
        LOGGER.info("batchInsertErrorDetails: {} lignes en {} ms pour alcErrorsId={}", total, ms, alcErrorsId); 
            
    }
    
    
    /**
     * Sauvegarde complète en @Async avec tracking.
     * 1. Save parent (sync dans la transaction)
     * 2. Batch insert des details via JdbcTemplate
     */
    
    @Transactional
    public ALC_XSD_Errors saveErrorParentOnlyAsync(ALC_XSD_Errors errors) {
        // Vider la liste avant le save pour que Hibernate ne touche pas alc_error_details
        List<String> errorsList = errors.getErrors();
        errors.setErrors(Collections.emptyList());
       // ALC_XSD_Errors saved = alcXsdRepo.saveAndFlush(errors);   // removed because jdbctemplate pour batchInsertErrorDetails ne vas trouver le idError,car jdbctemplate est auto commit direct save(errors);
        ALC_XSD_Errors saved = alcXsdRepo.save(errors); //  en async revoir si il faut utiliser save ou save and flush
        /*  expilcation
		 * Hibernate enregistre le parent en mémoire dans son contexte de persistance
		 * mais ne l'écrit pas encore en base. Quand batchInsertErrorDetails utilise
		 * JdbcTemplate (connexion séparée du pool HikariCP), Oracle ne voit pas encore
		 * le parent → ORA-02291.
		 */        errors.setErrors(errorsList); // Remettre pour l'appelant
        return saved;
    }
    @Async("uploadExecutor")
    public void saveErrorAsync(ALC_XSD_Errors errors, Long idDeclaration, java.util.function.Consumer<Long> onSavedCallback) {
        if (idDeclaration == null) {
            LOGGER.warn("saveErrorAsync: idDeclaration null, abandon");
            return;
        }
        dbErrorStatus.put(idDeclaration, "PENDING");
        try {
            // 1. Sauver le parent sans la liste (évite le @ElementCollection Hibernate)
            ALC_XSD_Errors saved = saveErrorParentOnly(errors);
            if (saved == null || saved.getId() == null) {
                dbErrorStatus.put(idDeclaration, "ERROR");
                LOGGER.error("saveErrorAsync: save parent retourné null pour decId={}", idDeclaration);
                return;
            }

            // 2. Batch insert des details
            batchInsertErrorDetails(saved.getId(), errors.getErrors());

            dbErrorStatus.put(idDeclaration, "DONE");
            LOGGER.info("saveErrorAsync DONE: alcErrorId={} decId={}", saved.getId(), idDeclaration);

            if (onSavedCallback != null) {
                onSavedCallback.accept(saved.getId());
            }

        } catch (Exception e) {
            dbErrorStatus.put(idDeclaration, "ERROR");
            LOGGER.error("saveErrorAsync FAILED pour decId={}: {}", idDeclaration, e.getMessage(), e);
        }
    }
}
