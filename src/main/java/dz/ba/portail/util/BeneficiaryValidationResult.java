package dz.ba.portail.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BeneficiaryValidationResult {

	private List<String> violationMessages = new ArrayList<>();
    private Map<String, Boolean> fieldsRequiringDocs = new HashMap<>();
    private boolean blockUpdate;
    
    private  Set<String> forbiddenFields = new HashSet<>();
    

    public void addViolation(String message, boolean block, String field, boolean requireDoc) {
        violationMessages.add(message);
        if (block) blockUpdate = true;
        if (requireDoc) fieldsRequiringDocs.put(field, true);
    }
    
 // Ajout d’un champ interdit
    public void addForbiddenField(String field) {
        if (field != null) {
            forbiddenFields.add(field.toLowerCase());
        }
    }

	public List<String> getViolationMessages() {
		return violationMessages;
	}

	public Map<String, Boolean> getFieldsRequiringDocs() {
		return fieldsRequiringDocs;
	}

	public boolean isBlockUpdate() {
		return blockUpdate;
	}

	public Set<String> getForbiddenFields() {
		return forbiddenFields;
	}

	public void setForbiddenFields(Set<String> forbiddenFields) {
		this.forbiddenFields = forbiddenFields;
	}
}
