package dz.ba.portail.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "ValidationRules")
public class ValidationRuleEntity {
	@Id
	private String idrule;
	
	@Column(name = "field_name")
    private String fieldName;

    @Column(name = "validation_level")
    private String validationLevel;  // 'H' or 'L'

    @Column(name = "validation_rule")
    private String validationRule; // JSON String
    
    @Column(name = "status")
    private String status; // "activer" or "desactiver"

    // Getters & Setters
    public String getFieldName() { return fieldName; }
    public void setFieldName(String fieldName) { this.fieldName = fieldName; }

    public String getValidationLevel() { return validationLevel; }
    public void setValidationLevel(String validationLevel) { this.validationLevel = validationLevel; }

    public String getValidationRule() { return validationRule; }
    public void setValidationRule(String validationRule) { this.validationRule = validationRule; }
	public String getIdrule() {
		return idrule;
	}
	public void setIdrule(String idrule) {
		this.idrule = idrule;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
}