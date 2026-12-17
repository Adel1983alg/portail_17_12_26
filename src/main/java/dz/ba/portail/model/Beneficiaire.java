package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
//import javax.persistence.OneToOne;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import dz.ba.portail.util.DateNaissanceAdapter;

@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class Beneficiaire implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = -2700576748356269458L;

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "beneficiaire_seq")
    @GenericGenerator(
        name = "beneficiaire_seq",
        strategy = "native",
        parameters = {
            @Parameter(name = "sequence_name", value = "BENEFICIAIRE_SEQ")
        }
    )
    private Long idBenef;
    
    @XmlAttribute(name = "NINBeneficiaire")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String ninBeneficiaire;

    @ManyToOne
    private Agence agence;    

    @XmlElement(name = "DateOctroiChange")
   // @XmlJavaTypeAdapter(TrimAdapter.class)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateOctroiChange;

    @XmlElement(name = "NomBeneficiaire")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String nomBeneficiaire;

    @XmlElement(name = "PrenomBeneficiaire")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String prenomBeneficiaire;

    @XmlElement(name = "NumeroPassport")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String numeroPassport;

    @XmlElement(name = "DateNaissanceBeneficiaire")
    //@XmlJavaTypeAdapter(TrimAdapter.class)
    @XmlJavaTypeAdapter(DateNaissanceAdapter.class)
    private LocalDate dateNaissanceBeneficiaire;

   
    @XmlElement(name = "CodePostFrontalier")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codePostFrontalier;
    @Transient
    private String origin_codePostFrontalier;
    
    @XmlElement(name = "DesignationPosteFrontalier")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String DesignationPosteFrontalier;
    
    
    @XmlElement(name = "CodeMoyenTransport")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeMoyenTransport;
    @Transient
    private String origin_codeMoyenTransport;
    
    @XmlElement(name = "MoyenTransport")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String moyenTransport;

    @XmlElement(name = "DateAllez")
    //@XmlJavaTypeAdapter(TrimAdapter.class)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateAllez;

    @XmlElement(name = "DateRetour")
    //@XmlJavaTypeAdapter(TrimAdapter.class)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateRetour;

    @XmlElement(name = "CodePaysVisiter")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codePaysVisiter;
    @Transient
    private String origin_codePaysVisiter;

    @XmlElement(name = "PaysVisiter")//    "DesignationPays")  
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String designationPays;

    @XmlElement(name = "Monnaie")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String monnaie;

    @XmlElement(name = "Montant")
    @XmlJavaTypeAdapter(AlcBigDecimalAdapter.class)
    //@XmlJavaTypeAdapter(TrimAdapter.class)
    private BigDecimal montant;

    @XmlElement(name = "ContreValeur")
    @XmlJavaTypeAdapter(AlcBigDecimalAdapter.class)
    private BigDecimal contreValeur;

    @XmlElement(name = "Cours")
    @XmlJavaTypeAdapter(AlcBigDecimalAdapter.class)
    private BigDecimal cours;

    //@OneToOne(cascade = CascadeType.ALL)
    @XmlElement(name = "Tuteur")
    //@ManyToOne(cascade = CascadeType.PERSIST)
    @ManyToOne(cascade = CascadeType.MERGE)
    private Tuteur tuteur;
    
    private String statusBenef;
    private String statusBenefDesc;
    private String colorBenef;
    
    private String StatusUniqueness;
    private String DescriptionUniqueness;
    private String code_org_declaration;
    private String code_org_real;
    private Long num_upload;
    private String code_agence_use;
    
 // Téléphones
    @XmlElement(name = "TelephoneBeneficiaire")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String telephoneBeneficiaire;

    @XmlElement(name = "TelephoneBeneficiaire2")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String telephoneBeneficiaire2; // optionnel

    // Email
    @XmlElement(name = "EmailBeneficiaire")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String emailBeneficiaire;

    // Passeport - dates supplémentaires
    @XmlElement(name = "DateDelivrancePassport")
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateDelivrancePassport;

    @XmlElement(name = "DateExpirationPassport")
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateExpirationPassport;

    // Activité - relation avec table référentiel
    //@ManyToOne
    @Transient
    @XmlElement(name = "ActiviteBeneficiaire")
    private ActiviteBeneficiaire activite;
    
    @Transient
    private String origin_codeActivite;
    
   // @ManyToOne(cascade = CascadeType.MERGE)
    @Transient
    @XmlElement(name = "CompteALC")
    private CompteALC compteALC;
    
 // Indique si le bénéficiaire est le titulaire du compte
    private Boolean titulaireDuCompte;
    
    @Column(name = "ANNEE_ALLOCATION")
    private String anneeAllocation;

    // + getter / setter

	/*
	 * @Transient // JPA: do not persist
	 * 
	 * @XmlAttribute(name = "rembourser") // JAXB: read from XML attribute private
	 * String benefRembourssement;
	 */
    
   
    
    //private String description;

    @Transient
    private Map<String, String> fieldColors = new HashMap<>();

    public void setFieldColor(String field, String color) {
        if (field != null && color != null) {
            fieldColors.put(field, color);
        }
    }

    public String getFieldColor(String field) {
        return fieldColors.getOrDefault(field, "green");
    }
    
    public String resolveFieldLevelColorOverride() {
        if (fieldColors == null || fieldColors.isEmpty()) return null;

        boolean hasRed = false;
        boolean hasOrange = false;

        for (String color : fieldColors.values()) {
            if ("red".equalsIgnoreCase(color)) {
                hasRed = true;
                break;
            }
            if ("orange".equalsIgnoreCase(color)) {
                hasOrange = true;
            }
        }

        if (hasRed) return "red";
        if (hasOrange) return "orange";

        return null; // all fields are green
    }


	

	public String getNinBeneficiaire() {
		return ninBeneficiaire;
	}

	public void setNinBeneficiaire(String ninBeneficiaire) {
		this.ninBeneficiaire = ninBeneficiaire;
	}

	public Agence getAgence() {
		return agence;
	}

	public void setAgence(Agence agence) {
		this.agence = agence;
	}

	

	public String getNomBeneficiaire() {
		return nomBeneficiaire;
	}

	public void setNomBeneficiaire(String nomBeneficiaire) {
		this.nomBeneficiaire = nomBeneficiaire;
	}

	public String getPrenomBeneficiaire() {
		return prenomBeneficiaire;
	}

	public void setPrenomBeneficiaire(String prenomBeneficiaire) {
		this.prenomBeneficiaire = prenomBeneficiaire;
	}

	public String getNumeroPassport() {
		return numeroPassport;
	}

	public void setNumeroPassport(String numeroPassport) {
		this.numeroPassport = numeroPassport;
	}

	public LocalDate getDateNaissanceBeneficiaire() {
		return dateNaissanceBeneficiaire;
	}

	public void setDateNaissanceBeneficiaire(LocalDate dateNaissanceBeneficiaire) {
		this.dateNaissanceBeneficiaire = dateNaissanceBeneficiaire;
	}

	
	public String getMoyenTransport() {
		return moyenTransport;
	}

	public void setMoyenTransport(String moyenTransport) {
		this.moyenTransport = moyenTransport;
	}		

	public String getDesignationPays() {
		return designationPays;
	}

	public void setDesignationPays(String designationPays) {
		this.designationPays = designationPays;
	}

	public String getMonnaie() {
		return monnaie;
	}

	public void setMonnaie(String monnaie) {
		this.monnaie = monnaie;
	}	

	public Tuteur getTuteur() {
		return tuteur;
	}

	public void setTuteur(Tuteur tuteur) {
		this.tuteur = tuteur;
	}

	public Long getIdBenef() {
		return idBenef;
	}

	public void setIdBenef(Long idBenef) {
		this.idBenef = idBenef;
	}

	public String getCodePostFrontalier() {
		return codePostFrontalier;
	}

	public void setCodePostFrontalier(String codePostFrontalier) {
		this.codePostFrontalier = codePostFrontalier;
	}

	public String getDesignationPosteFrontalier() {
		return DesignationPosteFrontalier;
	}

	public void setDesignationPosteFrontalier(String designationPosteFrontalier) {
		DesignationPosteFrontalier = designationPosteFrontalier;
	}

	public String getCodeMoyenTransport() {
		return codeMoyenTransport;
	}

	public void setCodeMoyenTransport(String codeMoyenTransport) {
		this.codeMoyenTransport = codeMoyenTransport;
	}

	public String getCodePaysVisiter() {
		return codePaysVisiter;
	}

	public void setCodePaysVisiter(String codePaysVisiter) {
		this.codePaysVisiter = codePaysVisiter;
	}

	public BigDecimal getCours() {
		return cours;
	}

	public void setCours(BigDecimal cours) {
		this.cours = cours;
	}

	public BigDecimal getMontant() {
		return montant;
	}

	public void setMontant(BigDecimal montant) {
		this.montant = montant;
	}

	public BigDecimal getContreValeur() {
		return contreValeur;
	}

	public void setContreValeur(BigDecimal contreValeur) {
		this.contreValeur = contreValeur;
	}

	public String getStatusBenef() {
		return statusBenef;
	}

	public void setStatusBenef(String statusBenef) {
		this.statusBenef = statusBenef;
	}

	public String getStatusBenefDesc() {
		return statusBenefDesc;
	}

	public void setStatusBenefDesc(String statusBenefDesc) {
		this.statusBenefDesc = statusBenefDesc;
	}

	public String getColorBenef() {
		return colorBenef;
	}

	public void setColorBenef(String colorBenef) {
		this.colorBenef = colorBenef;
	}

	public LocalDate getDateOctroiChange() {
		return dateOctroiChange;
	}

	public void setDateOctroiChange(LocalDate dateOctroiChange) {
		this.dateOctroiChange = dateOctroiChange;
	}

	public LocalDate getDateAllez() {
		return dateAllez;
	}

	public void setDateAllez(LocalDate dateAllez) {
		this.dateAllez = dateAllez;
	}

	public LocalDate getDateRetour() {
		return dateRetour;
	}

	public void setDateRetour(LocalDate dateRetour) {
		this.dateRetour = dateRetour;
	}

	public String getStatusUniqueness() {
		return StatusUniqueness;
	}

	public void setStatusUniqueness(String statusUniqueness) {
		StatusUniqueness = statusUniqueness;
	}

	public String getDescriptionUniqueness() {
		return DescriptionUniqueness;
	}

	public void setDescriptionUniqueness(String descriptionUniqueness) {
		DescriptionUniqueness = descriptionUniqueness;
	}

	public String getCode_org_declaration() {
		return code_org_declaration;
	}

	public void setCode_org_declaration(String code_org_declaration) {
		this.code_org_declaration = code_org_declaration;
	}

	public String getCode_org_real() {
		return code_org_real;
	}

	public void setCode_org_real(String code_org_real) {
		this.code_org_real = code_org_real;
	}

	public Long getNum_upload() {
		return num_upload;
	}

	public void setNum_upload(Long num_upload) {
		this.num_upload = num_upload;
	}

	public String getCode_agence_use() {
		return code_agence_use;
	}

	public void setCode_agence_use(String code_agence_use) {
		this.code_agence_use = code_agence_use;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idBenef);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Beneficiaire other = (Beneficiaire) obj;
		return Objects.equals(idBenef, other.idBenef);
	}

	@Override
	public String toString() {
		return "Beneficiaire [idBenef=" + idBenef + ", ninBeneficiaire=" + ninBeneficiaire + ", agence=" + agence
				+ ", dateOctroiChange=" + dateOctroiChange + ", nomBeneficiaire=" + nomBeneficiaire
				+ ", prenomBeneficiaire=" + prenomBeneficiaire + ", numeroPassport=" + numeroPassport
				+ ", dateNaissanceBeneficiaire=" + dateNaissanceBeneficiaire + ", codePostFrontalier="
				+ codePostFrontalier + ", DesignationPosteFrontalier=" + DesignationPosteFrontalier
				+ ", codeMoyenTransport=" + codeMoyenTransport + ", moyenTransport=" + moyenTransport + ", dateAllez="
				+ dateAllez + ", dateRetour=" + dateRetour + ", codePaysVisiter=" + codePaysVisiter
				+ ", designationPays=" + designationPays + ", monnaie=" + monnaie + ", montant=" + montant
				+ ", contreValeur=" + contreValeur + ", cours=" + cours + ", tuteurNin=" + (tuteur != null ? tuteur.getNinTuteur() : null) + ", statusBenef="
				+ statusBenef + ", statusBenefDesc=" + statusBenefDesc + ", colorBenef=" + colorBenef
				+ ", StatusUniqueness=" + StatusUniqueness + ", DescriptionUniqueness=" + DescriptionUniqueness
				+ ", code_org_declaration=" + code_org_declaration + ", code_org_real=" + code_org_real
				+ ", num_upload=" + num_upload + ", code_agence_use=" + code_agence_use + "]";
	}

	public String getOrigin_codePostFrontalier() {
		return origin_codePostFrontalier;
	}

	public void setOrigin_codePostFrontalier(String origin_codePostFrontalier) {
		this.origin_codePostFrontalier = origin_codePostFrontalier;
	}

	public String getOrigin_codeMoyenTransport() {
		return origin_codeMoyenTransport;
	}

	public void setOrigin_codeMoyenTransport(String origin_codeMoyenTransport) {
		this.origin_codeMoyenTransport = origin_codeMoyenTransport;
	}

	public String getOrigin_codePaysVisiter() {
		return origin_codePaysVisiter;
	}

	public void setOrigin_codePaysVisiter(String origin_codePaysVisiter) {
		this.origin_codePaysVisiter = origin_codePaysVisiter;
	}

	public String getTelephoneBeneficiaire() {
		return telephoneBeneficiaire;
	}

	public void setTelephoneBeneficiaire(String telephoneBeneficiaire) {
		this.telephoneBeneficiaire = telephoneBeneficiaire;
	}

	public String getTelephoneBeneficiaire2() {
		return telephoneBeneficiaire2;
	}

	public void setTelephoneBeneficiaire2(String telephoneBeneficiaire2) {
		this.telephoneBeneficiaire2 = telephoneBeneficiaire2;
	}

	public String getEmailBeneficiaire() {
		return emailBeneficiaire;
	}

	public void setEmailBeneficiaire(String emailBeneficiaire) {
		this.emailBeneficiaire = emailBeneficiaire;
	}

	public LocalDate getDateDelivrancePassport() {
		return dateDelivrancePassport;
	}

	public void setDateDelivrancePassport(LocalDate dateDelivrancePassport) {
		this.dateDelivrancePassport = dateDelivrancePassport;
	}

	public LocalDate getDateExpirationPassport() {
		return dateExpirationPassport;
	}

	public void setDateExpirationPassport(LocalDate dateExpirationPassport) {
		this.dateExpirationPassport = dateExpirationPassport;
	}

	public ActiviteBeneficiaire getActivite() {
		return activite;
	}

	public void setActivite(ActiviteBeneficiaire activite) {
		this.activite = activite;
	}

	public String getOrigin_codeActivite() {
		return origin_codeActivite;
	}

	public void setOrigin_codeActivite(String origin_codeActivite) {
		this.origin_codeActivite = origin_codeActivite;
	}

	public CompteALC getCompteALC() {
		return compteALC;
	}

	public void setCompteALC(CompteALC compteALC) {
		this.compteALC = compteALC;
	}

	public Boolean getTitulaireDuCompte() {
		return titulaireDuCompte;
	}

	public void setTitulaireDuCompte(Boolean titulaireDuCompte) {
		this.titulaireDuCompte = titulaireDuCompte;
	}

	public String getAnneeAllocation() {
		return anneeAllocation;
	}

	public void setAnneeAllocation(String anneeAllocation) {
		this.anneeAllocation = anneeAllocation;
	}

	

	

	
	
	

	

    
}
