package dz.ba.portail.model;

import java.time.LocalDateTime;
import java.util.Map;

public class BeneficiaireDiffPayload {
    private Long idBeneficiaire;
    private String ninBeneficiaire;
    private String numeroPassport;
    private String nom;
    private String prenom;
    private String agenceCode;
    private Map<String, Object> changes; // fieldName -> newValue
    //private String changes;
    private LocalDateTime updateTime;
	public Long getIdBeneficiaire() {
		return idBeneficiaire;
	}
	public void setIdBeneficiaire(Long idBeneficiaire) {
		this.idBeneficiaire = idBeneficiaire;
	}
	public String getNinBeneficiaire() {
		return ninBeneficiaire;
	}
	public void setNinBeneficiaire(String ninBeneficiaire) {
		this.ninBeneficiaire = ninBeneficiaire;
	}
	public String getNumeroPassport() {
		return numeroPassport;
	}
	public void setNumeroPassport(String numeroPassport) {
		this.numeroPassport = numeroPassport;
	}
	public String getNom() {
		return nom;
	}
	public void setNom(String nom) {
		this.nom = nom;
	}
	public String getPrenom() {
		return prenom;
	}
	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}
	public String getAgenceCode() {
		return agenceCode;
	}
	public void setAgenceCode(String agenceCode) {
		this.agenceCode = agenceCode;
	}

	public LocalDateTime getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(LocalDateTime updateTime) {
		this.updateTime = updateTime;
	}
	public Map<String, Object> getChanges() {
		return changes;
	}
	public void setChanges(Map<String, Object> changes) {
		this.changes = changes;
	}
	

    // getters + setters
}

