package dz.ba.portail.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

//import javax.annotation.PostConstruct;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.ValidationRuleEntity;
import dz.ba.portail.repo.ValidationRuleRepository;

@Service
// removed 26/03/26 @Transactional
// removed 29/03/26 @Transactional(readOnly = true) // added 26/03/26
public class ValidationRuleService {

    
    private ValidationRuleRepository validationRuleRepository;
    
    

    public ValidationRuleService(ValidationRuleRepository validationRuleRepository) {
		super();
		this.validationRuleRepository = validationRuleRepository;
	}

	private Map<String, String> validationRulesJson = new HashMap<>();
    private Map<String, String> validationLevels = new HashMap<>();
   // removed 29/03/26  private Map<String, List<ValidationRuleEntity>> validationRulesCache = new HashMap<>();
    
    private final Map<String, List<ValidationRuleEntity>> validationRulesCache = new ConcurrentHashMap<>();
    private volatile String lastChecksum = "";
    
    List<ValidationRuleEntity> updateRules = new ArrayList<ValidationRuleEntity>();

    @PostConstruct
  //  @Transactional(readOnly = true)
    public void  loadValidationRules() {
      //System.err.println("loadValidationRules");
    	forceReload();  // added 29/03/26
    	
    	// List<ValidationRuleEntity> rules = validationRuleRepository.findAll();
    
    	
    // removed 29/03/26     validationRulesCache.clear();
    	// removed 29/03/26     List<ValidationRuleEntity> activeRules = validationRuleRepository.findByStatus("ACTIVER");

		/*
		 * for (ValidationRuleEntity rule : rules) {
		 * validationRulesJson.put(rule.getFieldName(), rule.getValidationRule());
		 * validationLevels.put(rule.getFieldName(), rule.getValidationLevel()); //
		 * Store H/L level }
		 */
        
    	// removed 29/03/26      for (ValidationRuleEntity rule : activeRules) {
    	// removed 29/03/26       validationRulesCache.computeIfAbsent(rule.getFieldName(), k -> new ArrayList<>()).add(rule);
    	// removed 29/03/26    }
    	
    	
        //System.out.println("Validation rules loaded in memory: " + validationRulesCache.size());
        //System.out.println("Validation rules loaded for DateOctroiChange: " + validationRulesCache.get("DateOctroiChange"));

       // return validationRulesCache;

       // System.out.println("Validation rules loaded: " + validationRulesJson);
    }
    
    public synchronized void forceReload() {
    	//System.err.println("FORCE loadValidationRules");
    	List<ValidationRuleEntity> rules = validationRuleRepository.findByStatus("ACTIVER");

        validationRulesCache.clear();
        validationRulesCache.putAll(
            rules.stream().collect(Collectors.groupingBy(ValidationRuleEntity::getFieldName))
        );

        lastChecksum = computeChecksum(rules);
    }
    public synchronized void reloadIfChanged() {
    	//System.err.println("RELOAD IF CHANGES ValidationRules");
    	List<ValidationRuleEntity> rules = validationRuleRepository.findByStatus("ACTIVER");

        String newChecksum = computeChecksum(rules);

        if (!newChecksum.equals(lastChecksum)) {
            Map<String, List<ValidationRuleEntity>> newCache =
                rules.stream().collect(Collectors.groupingBy(ValidationRuleEntity::getFieldName));

            validationRulesCache.clear();
            validationRulesCache.putAll(newCache);

            lastChecksum = newChecksum;

            //System.out.println("Validation rules cache reloaded");
        }
    }

    private String computeChecksum(List<ValidationRuleEntity> rules) {
        return rules.stream()
            .sorted(Comparator.comparing(ValidationRuleEntity::getIdrule))
            .map(r -> r.getIdrule() + "|" + r.getValidationRule() + "|" + r.getStatus())
            .collect(Collectors.joining("#"))
            .hashCode() + "";
    }
    
    public List<ValidationRuleEntity> getRulesForField(String fieldName) {
        return validationRulesCache.getOrDefault(fieldName, Collections.emptyList());
    }

    public String getValidationRuleJson(String fieldName) {
        return validationRulesJson.get(fieldName);
    }

    public String getValidationLevel(String fieldName) {
        return validationLevels.getOrDefault(fieldName, "H"); // Default to High validation
    }

	public Map<String, List<ValidationRuleEntity>> getValidationRulesCache() {
		return validationRulesCache;
	}

	/*
	 * public void setValidationRulesCache(Map<String, List<ValidationRuleEntity>>
	 * validationRulesCache) { this.validationRulesCache = validationRulesCache; }
	 */
	@Transactional(readOnly = true)
	public List<ValidationRuleEntity> getUpdateValidationRules(){
		updateRules=validationRuleRepository.findByStatus("UPDATE");
		System.err.println("validation service update rules size: "+updateRules.size());
		return updateRules;
	}
	
}

