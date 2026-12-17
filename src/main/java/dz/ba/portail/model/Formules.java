package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.hibernate.annotations.GenericGenerator;


/*@Entity
@Table(name="formules")*/

@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @XmlType(name = "", propOrder = { "operateur", "codepays", "rubrique",
 * "designationpays", "tarifdouanier", "designationoperation",
 * "numdomiciliation", "designationoperateur", "codeoperateur",
 * "designationdob", "referencebanque", "montant", "coursf", "contrevaleurf",
 * "formule" })
 */
@Entity
@Table(name="formules")
public class Formules implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 9059492723940760029L;
	
	  
	  
	  @Column(name="formulesId")
	 
	private Long formulesId;
	  
	 // private FormulesComplement fc;
	
	
	private Bordereau bordereau;
	
	@Column(name = "operateur", nullable = false )
	//@XmlElement(name = "OPERATEUR")
    protected int operateur;

    @Column(name = "codepays", nullable = false )
    //@XmlElement(name = "CODE_PAYS")
    protected int codepays;
    
    @Column(name = "rubrique", nullable = false )
    //@XmlElement(name = "RUBRIQUE")
    protected String rubrique;

    @Column(name = "designationpays", nullable = false )
    //@XmlElement(name = "DESIGNATION_PAYS", required = true)
    protected String designationpays;
    
    
    @Column(name = "tarifdouanier", nullable = false )
    //@XmlElement(name = "TARIF_DOUANIER")
    protected String tarifdouanier;

    @Column(name = "designationoperation", nullable = false )
    //@XmlElement(name = "DESIGNATION_OPERATION", required = true)
    protected String designationoperation;

    @Column(name = "numdomiciliation", nullable = false )
    //@XmlElement(name = "NUM_DOMICILIATION", required = true)
    protected String numdomiciliation;

    @Column(name = "designationoperateur", nullable = false )
    //@XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
    protected String designationoperateur;

    @Column(name = "codeoperateur", nullable = false )
    //@XmlElement(name = "CODE_OPERATEUR")
    protected String codeoperateur;

    @Column(name = "designationdob", nullable = false )
    //@XmlElement(name = "DESIGNATION_DOB", required = true)
    protected String designationdob;

    @Column(name = "referencebanque", nullable = false )
    //@XmlElement(name = "REFERENCE_BANQUE")
    protected String referencebanque;

    @Column(name = "montant", nullable = false )
    //@XmlElement(name = "MONTANT")
    protected BigDecimal montant;

    @Column(name = "coursf", nullable = false )
    //@XmlElement(name = "COURS_F")
    protected BigDecimal coursf;

    @Column(name = "contrevaleurf", nullable = false )
    //@XmlElement(name = "CONTRE_VALEUR_F")
    protected BigDecimal contrevaleurf;

    @Column(name = "formule", nullable = false )
    //@XmlElement(name = "FORMULE")
    protected int formule;
    
    @Column(name = "MODE_DE_REGLEMENT")
    protected String modeReglement;

	public int getOperateur() {
		return operateur;
	}

	public void setOperateur(int operateur) {
		this.operateur = operateur;
	}

	public int getCodepays() {
		return codepays;
	}

	public void setCodepays(int codepays) {
		this.codepays = codepays;
	}

	public String getRubrique() {
		return rubrique;
	}

	public void setRubrique(String rubrique) {
		this.rubrique = rubrique;
	}

	public String getDesignationpays() {
		return designationpays;
	}

	public void setDesignationpays(String designationpays) {
		this.designationpays = designationpays;
	}

	

	public String getDesignationoperation() {
		return designationoperation;
	}

	public void setDesignationoperation(String designationoperation) {
		this.designationoperation = designationoperation;
	}

	public String getNumdomiciliation() {
		return numdomiciliation;
	}

	public void setNumdomiciliation(String numdomiciliation) {
		this.numdomiciliation = numdomiciliation;
	}

	public String getDesignationoperateur() {
		return designationoperateur;
	}

	public void setDesignationoperateur(String designationoperateur) {
		this.designationoperateur = designationoperateur;
	}

	

	public String getDesignationdob() {
		return designationdob;
	}

	public void setDesignationdob(String designationdob) {
		this.designationdob = designationdob;
	}

	public String getReferencebanque() {
		return referencebanque;
	}

	public void setReferencebanque(String referencebanque) {
		this.referencebanque = referencebanque;
	}

	public BigDecimal getMontant() {
		return montant;
	}

	public void setMontant(BigDecimal montant) {
		this.montant = montant;
	}

	public BigDecimal getCoursf() {
		return coursf;
	}

	public void setCoursf(BigDecimal coursf) {
		this.coursf = coursf;
	}

	public BigDecimal getContrevaleurf() {
		return contrevaleurf;
	}

	public void setContrevaleurf(BigDecimal contrevaleurf) {
		this.contrevaleurf = contrevaleurf;
	}

	public int getFormule() {
		return formule;
	}

	public void setFormule(int formule) {
		this.formule = formule;
	}

	
	public Formules() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	public Long getFormulesId() {
		return formulesId;
	}

	public void setFormulesId(Long formulesId) {
		this.formulesId = formulesId;
	}

	//@ManyToOne//(optional = false)
	@ManyToOne(fetch = FetchType.LAZY)//    9/8/22  (optional = false)
	@JoinColumn(name = "bordereauId")
	public Bordereau getBordereau() {
		return bordereau;
	}

	public void setBordereau(Bordereau bordereau) {
		this.bordereau = bordereau;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Formules [formulesId=");
		builder.append(formulesId);
		builder.append(", bordereau=");
		builder.append(bordereau);
		builder.append(", operateur=");
		builder.append(operateur);
		builder.append(", codepays=");
		builder.append(codepays);
		builder.append(", rubrique=");
		builder.append(rubrique);
		builder.append(", designationpays=");
		builder.append(designationpays);
		builder.append(", tarifdouanier=");
		builder.append(tarifdouanier);
		builder.append(", designationoperation=");
		builder.append(designationoperation);
		builder.append(", numdomiciliation=");
		builder.append(numdomiciliation);
		builder.append(", designationoperateur=");
		builder.append(designationoperateur);
		builder.append(", codeoperateur=");
		builder.append(codeoperateur);
		builder.append(", designationdob=");
		builder.append(designationdob);
		builder.append(", referencebanque=");
		builder.append(referencebanque);
		builder.append(", montant=");
		builder.append(montant);
		builder.append(", coursf=");
		builder.append(coursf);
		builder.append(", contrevaleurf=");
		builder.append(contrevaleurf);
		builder.append(", formule=");
		builder.append(formule);
		builder.append("]");
		return builder.toString();
	}

	public Formules(Bordereau bordereau, int operateur, int codepays, String rubrique, String designationpays,
			String tarifdouanier, String designationoperation, String numdomiciliation, String designationoperateur,
			String codeoperateur, String designationdob, String referencebanque, BigDecimal montant, BigDecimal coursf,
			BigDecimal contrevaleurf, int formule) {
		super();
		this.bordereau = bordereau;
		this.operateur = operateur;
		this.codepays = codepays;
		this.rubrique = rubrique;
		this.designationpays = designationpays;
		this.tarifdouanier = tarifdouanier;
		this.designationoperation = designationoperation;
		this.numdomiciliation = numdomiciliation;
		this.designationoperateur = designationoperateur;
		this.codeoperateur = codeoperateur;
		this.designationdob = designationdob;
		this.referencebanque = referencebanque;
		this.montant = montant;
		this.coursf = coursf;
		this.contrevaleurf = contrevaleurf;
		this.formule = formule;
	}

	public Formules(int operateur, int codepays, String rubrique, String designationpays, String tarifdouanier,
			String designationoperation, String numdomiciliation, String designationoperateur, String codeoperateur,
			String designationdob, String referencebanque, BigDecimal montant, BigDecimal coursf, BigDecimal contrevaleurf,
			int formule) {
		super();
		this.operateur = operateur;
		this.codepays = codepays;
		this.rubrique = rubrique;
		this.designationpays = designationpays;
		this.tarifdouanier = tarifdouanier;
		this.designationoperation = designationoperation;
		this.numdomiciliation = numdomiciliation;
		this.designationoperateur = designationoperateur;
		this.codeoperateur = codeoperateur;
		this.designationdob = designationdob;
		this.referencebanque = referencebanque;
		this.montant = montant;
		this.coursf = coursf;
		this.contrevaleurf = contrevaleurf;
		this.formule = formule;
	}

	public void setTarifdouanier(String tarifdouanier) {
		this.tarifdouanier = tarifdouanier;
	}

	public void setCodeoperateur(String codeoperateur) {
		this.codeoperateur = codeoperateur;
	}

	public String getTarifdouanier() {
		return tarifdouanier;
	}

	public String getCodeoperateur() {
		return codeoperateur;
	}

	public String getModeReglement() {
		return modeReglement;
	}

	public void setModeReglement(String modeReglement) {
		this.modeReglement = modeReglement;
	}

	public Formules(Bordereau bordereau, int operateur, int codepays, String rubrique,
			String designationpays, String tarifdouanier, String designationoperation, String numdomiciliation,
			String designationoperateur, String codeoperateur, String designationdob, String referencebanque,
			BigDecimal montant, BigDecimal coursf, int formule, String modeReglement) {
		super();
		
		this.bordereau = bordereau;
		this.operateur = operateur;
		this.codepays = codepays;
		this.rubrique = rubrique;
		this.designationpays = designationpays;
		this.tarifdouanier = tarifdouanier;
		this.designationoperation = designationoperation;
		this.numdomiciliation = numdomiciliation;
		this.designationoperateur = designationoperateur;
		this.codeoperateur = codeoperateur;
		this.designationdob = designationdob;
		this.referencebanque = referencebanque;
		this.montant = montant;
		this.coursf = coursf;
		
		this.formule = formule;
		this.modeReglement = modeReglement;
	}

	/*
	 * @OneToOne(mappedBy = "f",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	 * public FormulesComplement getFc() { return fc; }
	 * 
	 * public void setFc(FormulesComplement fc) { this.fc = fc; }
	 */

	
	
    
    

}
