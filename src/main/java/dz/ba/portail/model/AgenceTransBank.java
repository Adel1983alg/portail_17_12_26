package dz.ba.portail.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*@Entity
@Table(name = "AGENCE_TRANS_BANK", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"code_organisme", "code_agence"})
})*/
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
@Entity
@Table(name = "agence_trans_bank")
public class AgenceTransBank {
   // @Id
   // @GeneratedValue(strategy = GenerationType.IDENTITY)
    //@Column(name = "id")
    //private Long id;
	@Id
	@Column(name = "code_agence", nullable = false)//, length = 10)
    private String codeAgence;
	
    @Column(name = "code_organisme", nullable = false)//, length = 20)
    private String codeOrganisme; // From session
    
    
    
    @Column(name = "nom_agence", nullable = false)//, length = 100)
    private String nomAgence;
    
    @Column(name = "adresse")//, length = 500)
    private String adresse;
    
    @Column(name = "ville")//, length = 100)
    private String ville;
    
    @Column(name = "wilaya")//, length = 100)
    private String wilaya;
    
    @Column(name = "telephone")//, length = 20)
    private String telephone;
    
    @Column(name = "email")//, length = 100)
    private String email;
    
    @Column(name = "actif")
    private Boolean actif = true;

	public String getCodeAgence() {
		return codeAgence;
	}

	public void setCodeAgence(String codeAgence) {
		this.codeAgence = codeAgence;
	}

	public String getCodeOrganisme() {
		return codeOrganisme;
	}

	public void setCodeOrganisme(String codeOrganisme) {
		this.codeOrganisme = codeOrganisme;
	}

	public String getNomAgence() {
		return nomAgence;
	}

	public void setNomAgence(String nomAgence) {
		this.nomAgence = nomAgence;
	}

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getVille() {
		return ville;
	}

	public void setVille(String ville) {
		this.ville = ville;
	}

	public String getWilaya() {
		return wilaya;
	}

	public void setWilaya(String wilaya) {
		this.wilaya = wilaya;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Boolean getActif() {
		return actif;
	}

	public void setActif(Boolean actif) {
		this.actif = actif;
	}
    
    //@Temporal(TemporalType.TIMESTAMP)
    //@Column(name = "date_creation")
   // private Date dateCreation;

}
