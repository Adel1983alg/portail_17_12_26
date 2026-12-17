package dz.ba.portail.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UpdateValidationResult {

	
	private final Map<BeneficiaireMatchResult, BeneficiaryValidationResult> resultsByBenef = new HashMap<>();

    public BeneficiaryValidationResult getOrCreate(BeneficiaireMatchResult match) {
        return resultsByBenef.computeIfAbsent(match, k -> new BeneficiaryValidationResult());
    }

    public Map<BeneficiaireMatchResult, BeneficiaryValidationResult> getResultsByBenef() {
        return resultsByBenef;
    }
    
    
	
	/*
	 * private final List<String> violationMessages = new ArrayList<>(); private
	 * final Map<String, Boolean> fieldsRequiringDocs = new HashMap<>(); private
	 * boolean blockUpdate;
	 * 
	 * public List<String> getViolationMessages() { return violationMessages; }
	 * public boolean isBlockUpdate() { return blockUpdate; } public Map<String,
	 * Boolean> getFieldsRequiringDocs() { return fieldsRequiringDocs; }
	 * 
	 * public void addViolation(String message, boolean block, String field, boolean
	 * requireDoc) { violationMessages.add(message); if (block) this.blockUpdate =
	 * true; if (requireDoc) fieldsRequiringDocs.put(field, true); }
	 */
}
