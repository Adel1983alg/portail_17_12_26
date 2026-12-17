package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "STATUT_TRANSACTION")
/*
 * @Data
 * 
 * @NoArgsConstructor
 * 
 * @AllArgsConstructor
 */
public class StatutTransaction implements Serializable{
    
    /**
	 * 
	 */
	private static final long serialVersionUID = -6422744376632297025L;

	@Id
    @Column(name = "code", length = 2)
    private String code;
    
    @Column(name = "libelle", nullable = false, length = 50)
    private String libelle;
    
    @Column(name = "description", length = 255)
    private String description;
    
    @Column(name = "actif")
    private Boolean actif = true;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getLibelle() {
		return libelle;
	}

	public void setLibelle(String libelle) {
		this.libelle = libelle;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getActif() {
		return actif;
	}

	public void setActif(Boolean actif) {
		this.actif = actif;
	}
}
