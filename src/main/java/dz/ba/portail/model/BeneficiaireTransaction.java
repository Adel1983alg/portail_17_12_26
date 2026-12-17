package dz.ba.portail.model;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import dz.ba.portail.repo.IEntiteTransaction;

@Entity
@Table(name = "beneficiaire_transaction")
@XmlAccessorType(XmlAccessType.FIELD)
public class BeneficiaireTransaction implements IEntiteTransaction{

	@Id	
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "beneftransaction_seq")
	@GenericGenerator( name = "beneftransaction_seq", strategy = "native", parameters = {
	@Parameter(name = "sequence_name", value = "BeneficiaireTransaction_SEQ") } )
    private Long id;
    
    @OneToOne//(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    @XmlTransient
    
    private TransactionInfo transaction;
    
    @Column(name = "type_entite", nullable = false)
    @XmlAttribute(name = "TypeEntite")
    //@XmlJavaTypeAdapter(TrimAdapter.class)
    private Integer typeEntite;

    @XmlElement(name = "Type")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String type;

    @XmlElement(name = "NIN")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String nin;

    @XmlElement(name = "NIF")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String nif;

    @XmlElement(name = "Nom")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String nom;

    @XmlElement(name = "Prenom")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String prenom;

    @XmlElement(name = "RaisonSociale")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String raisonSociale;

    @XmlElement(name = "Compte")
    //private String compte;
    @Embedded    
    private CompteInfo compte;

    @XmlElement(name = "Adresse")
    private String adresse;

    @XmlElement(name = "PaysResidence")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codePaysResidence;
    
    //@Column(name = "code_nationalite", length = 3)
    @XmlElement(name = "CodeNationalite")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeNationalite;

    @XmlElement(name = "Telephone")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String telephone;

    @XmlElement(name = "Email")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String email;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getNin() {
		return nin;
	}

	public void setNin(String nin) {
		this.nin = nin;
	}

	public String getNif() {
		return nif;
	}

	public void setNif(String nif) {
		this.nif = nif;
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

	public String getRaisonSociale() {
		return raisonSociale;
	}

	public void setRaisonSociale(String raisonSociale) {
		this.raisonSociale = raisonSociale;
	}

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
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

	public void setCompte(CompteInfo compte) {
		this.compte = compte;
	}

	public TransactionInfo getTransaction() {
		return transaction;
	}

	public void setTransaction(TransactionInfo transaction) {
		this.transaction = transaction;
	}

	public Integer getTypeEntite() {
		return typeEntite;
	}

	public void setTypeEntite(Integer typeEntite) {
		this.typeEntite = typeEntite;
	}

	public CompteInfo getCompte() {
		return compte;
	}

	public String getCodeNationalite() {
		return codeNationalite;
	}

	public void setCodeNationalite(String codeNationalite) {
		this.codeNationalite = codeNationalite;
	}

	public String getCodePaysResidence() {
		return codePaysResidence;
	}

	public void setCodePaysResidence(String codePaysResidence) {
		this.codePaysResidence = codePaysResidence;
	}

}
