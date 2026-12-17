package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

//@Entity
public class FormulesComplement_string implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2443602939964539013L;

	  @Column(name="formulesId")
		 
		private Long formulesId;
		
		
		private Bordereau bordereau;
		
		@Column(name = "operateur", nullable = false )
		//@XmlElement(name = "OPERATEUR")
	    protected int operateur;
		
		@Column(name = "operateurc", nullable = true )
		//@XmlElement(name = "OPERATEUR")
	    protected String operateurC;

	    @Column(name = "codepays", nullable = false )
	    //@XmlElement(name = "CODE_PAYS")
	    protected int codepays;
	    @Column(name = "codepaysc", nullable = true )
	    //@XmlElement(name = "CODE_PAYS")
	    protected String codepaysC;
	    
	    @Column(name = "rubrique", nullable = false )
	    //@XmlElement(name = "RUBRIQUE")
	    protected String rubrique;
	    @Column(name = "rubriquec", nullable = true )
	    //@XmlElement(name = "RUBRIQUE")
	    protected String rubriqueC;

	    @Column(name = "designationpays", nullable = false )
	    //@XmlElement(name = "DESIGNATION_PAYS", required = true)
	    protected String designationpays;
	    @Column(name = "designationpaysc", nullable = true )
	    //@XmlElement(name = "DESIGNATION_PAYS", required = true)
	    protected String designationpaysC;
	    
	    
	    @Column(name = "tarifdouanier", nullable = false )
	    //@XmlElement(name = "TARIF_DOUANIER")
	    protected int tarifdouanier;
	    @Column(name = "tarifdouanierc", nullable = true )
	    //@XmlElement(name = "TARIF_DOUANIER")
	    protected String tarifdouanierC;

	    @Column(name = "designationoperation", nullable = false )
	    //@XmlElement(name = "DESIGNATION_OPERATION", required = true)
	    protected String designationoperation;
	    @Column(name = "designationoperationc", nullable = true )
	    //@XmlElement(name = "DESIGNATION_OPERATION", required = true)
	    protected String designationoperationC;

	    @Column(name = "numdomiciliation", nullable = false )
	    //@XmlElement(name = "NUM_DOMICILIATION", required = true)
	    protected String numdomiciliation;
	    @Column(name = "numdomiciliationc", nullable = true )
	    //@XmlElement(name = "NUM_DOMICILIATION", required = true)
	    protected String numdomiciliationC;

	    @Column(name = "designationoperateur", nullable = false )
	    //@XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
	    protected String designationoperateur;
	    @Column(name = "designationoperateurc", nullable = true )
	    //@XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
	    protected String designationoperateurC;

	    @Column(name = "codeoperateur", nullable = false )
	    //@XmlElement(name = "CODE_OPERATEUR")
	    protected Long codeoperateur;
	    @Column(name = "codeoperateurc", nullable = true )
	    //@XmlElement(name = "CODE_OPERATEUR")
	    protected String codeoperateurC;

	    @Column(name = "designationdob", nullable = false )
	    //@XmlElement(name = "DESIGNATION_DOB", required = true)
	    protected String designationdob;
	    @Column(name = "designationdobc", nullable = true )
	    //@XmlElement(name = "DESIGNATION_DOB", required = true)
	    protected String designationdobC;

	    @Column(name = "referencebanque", nullable = false )
	    //@XmlElement(name = "REFERENCE_BANQUE")
	    protected int referencebanque;
	    @Column(name = "referencebanquec", nullable = true )
	    //@XmlElement(name = "REFERENCE_BANQUE")
	    protected String referencebanqueC;

	    @Column(name = "montant", nullable = false )
	    //@XmlElement(name = "MONTANT")
	    protected BigDecimal montant;
	    @Column(name = "montantc", nullable = true )
	    //@XmlElement(name = "MONTANT")
	    protected String montantC;

	    @Column(name = "coursf", nullable = false )
	    //@XmlElement(name = "COURS_F")
	    protected BigDecimal coursf;
	    @Column(name = "coursfc", nullable = true )
	    //@XmlElement(name = "COURS_F")
	    protected String coursfC;

	    @Column(name = "contrevaleurf", nullable = false )
	    //@XmlElement(name = "CONTRE_VALEUR_F")
	    protected BigDecimal contrevaleurf;
	    @Column(name = "contrevaleurfc", nullable = true )
	    //@XmlElement(name = "CONTRE_VALEUR_F")
	    protected String contrevaleurfC;

	    @Column(name = "formule", nullable = false )
	    //@XmlElement(name = "FORMULE")
	    protected int formule;
	    @Column(name = "formulec", nullable = true )
	    //@XmlElement(name = "FORMULE")
	    protected String formuleC;
	    
	    private String color;	    
	    private String image;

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

		public int getTarifdouanier() {
			return tarifdouanier;
		}

		public void setTarifdouanier(int tarifdouanier) {
			this.tarifdouanier = tarifdouanier;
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

		public Long getCodeoperateur() {
			return codeoperateur;
		}

		public void setCodeoperateur(Long codeoperateur) {
			this.codeoperateur = codeoperateur;
		}

		public String getDesignationdob() {
			return designationdob;
		}

		public void setDesignationdob(String designationdob) {
			this.designationdob = designationdob;
		}

		public int getReferencebanque() {
			return referencebanque;
		}

		public void setReferencebanque(int referencebanque) {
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

		
	

		/*
		 * @Id
		 * 
		 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
		 * 
		 * @GenericGenerator(name = "native", strategy = "native")
		 */
		@Id
		public Long getFormulesId() {
			return formulesId;
		}

		public void setFormulesId(Long formulesId) {
			this.formulesId = formulesId;
		}

		@ManyToOne(optional = false)
		@JoinColumn(name = "bordereauId")
		public Bordereau getBordereau() {
			return bordereau;
		}

		public void setBordereau(Bordereau bordereau) {
			this.bordereau = bordereau;
		}

		public String getOperateurC() {
			return operateurC;
		}

		public void setOperateurC(String operateurC) {
			this.operateurC = operateurC;
		}

		public String getCodepaysC() {
			return codepaysC;
		}

		public void setCodepaysC(String codepaysC) {
			this.codepaysC = codepaysC;
		}

		public String getRubriqueC() {
			return rubriqueC;
		}

		public void setRubriqueC(String rubriqueC) {
			this.rubriqueC = rubriqueC;
		}

		public String getDesignationpaysC() {
			return designationpaysC;
		}

		public void setDesignationpaysC(String designationpaysC) {
			this.designationpaysC = designationpaysC;
		}

		public String getTarifdouanierC() {
			return tarifdouanierC;
		}

		public void setTarifdouanierC(String tarifdouanierC) {
			this.tarifdouanierC = tarifdouanierC;
		}

		public String getDesignationoperationC() {
			return designationoperationC;
		}

		public void setDesignationoperationC(String designationoperationC) {
			this.designationoperationC = designationoperationC;
		}

		public String getNumdomiciliationC() {
			return numdomiciliationC;
		}

		public void setNumdomiciliationC(String numdomiciliationC) {
			this.numdomiciliationC = numdomiciliationC;
		}

		public String getDesignationoperateurC() {
			return designationoperateurC;
		}

		public void setDesignationoperateurC(String designationoperateurC) {
			this.designationoperateurC = designationoperateurC;
		}

		public String getCodeoperateurC() {
			return codeoperateurC;
		}

		public void setCodeoperateurC(String codeoperateurC) {
			this.codeoperateurC = codeoperateurC;
		}

		public String getDesignationdobC() {
			return designationdobC;
		}

		public void setDesignationdobC(String designationdobC) {
			this.designationdobC = designationdobC;
		}

		public String getReferencebanqueC() {
			return referencebanqueC;
		}

		public void setReferencebanqueC(String referencebanqueC) {
			this.referencebanqueC = referencebanqueC;
		}

		public String getMontantC() {
			return montantC;
		}

		public void setMontantC(String montantC) {
			this.montantC = montantC;
		}

		public String getCoursfC() {
			return coursfC;
		}

		public void setCoursfC(String coursfC) {
			this.coursfC = coursfC;
		}

		

		public String getContrevaleurfC() {
			return contrevaleurfC;
		}

		public void setContrevaleurfC(String contrevaleurfC) {
			this.contrevaleurfC = contrevaleurfC;
		}

		public String getFormuleC() {
			return formuleC;
		}

		public void setFormuleC(String formuleC) {
			this.formuleC = formuleC;
		}

		public FormulesComplement_string(int operateur, String operateurC, int codepays, String codepaysC, String rubrique,
				String rubriqueC, String designationpays, String designationpaysC, int tarifdouanier,
				String tarifdouanierC, String designationoperation, String designationoperationC,
				String numdomiciliation, String numdomiciliationC, String designationoperateur,
				String designationoperateurC, Long codeoperateur, String codeoperateurC, String designationdob,
				String designationdobC, int referencebanque, String referencebanqueC, BigDecimal montant,
				String montantC, BigDecimal coursf, String coursfC, BigDecimal contrevaleurf, String contrevaleurfC,
				int formule, String formuleC) {
			super();
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.tarifdouanier = tarifdouanier;
			this.tarifdouanierC = tarifdouanierC;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.numdomiciliation = numdomiciliation;
			this.numdomiciliationC = numdomiciliationC;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.codeoperateur = codeoperateur;
			this.codeoperateurC = codeoperateurC;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.referencebanque = referencebanque;
			this.referencebanqueC = referencebanqueC;
			this.montant = montant;
			this.montantC = montantC;
			this.coursf = coursf;
			this.coursfC = coursfC;
			this.contrevaleurf = contrevaleurf;
			this.contrevaleurfC = contrevaleurfC;
			this.formule = formule;
			this.formuleC = formuleC;
		}

		public FormulesComplement_string(Bordereau bordereau, int operateur, String operateurC, int codepays, String codepaysC,
				String rubrique, String rubriqueC, String designationpays, String designationpaysC, int tarifdouanier,
				String tarifdouanierC, String designationoperation, String designationoperationC,
				String numdomiciliation, String numdomiciliationC, String designationoperateur,
				String designationoperateurC, Long codeoperateur, String codeoperateurC, String designationdob,
				String designationdobC, int referencebanque, String referencebanqueC, BigDecimal montant,
				String montantC, BigDecimal coursf, String coursfC, BigDecimal contrevaleurf, String contrevaleurfC,
				int formule, String formuleC) {
			super();
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.tarifdouanier = tarifdouanier;
			this.tarifdouanierC = tarifdouanierC;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.numdomiciliation = numdomiciliation;
			this.numdomiciliationC = numdomiciliationC;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.codeoperateur = codeoperateur;
			this.codeoperateurC = codeoperateurC;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.referencebanque = referencebanque;
			this.referencebanqueC = referencebanqueC;
			this.montant = montant;
			this.montantC = montantC;
			this.coursf = coursf;
			this.coursfC = coursfC;
			this.contrevaleurf = contrevaleurf;
			this.contrevaleurfC = contrevaleurfC;
			this.formule = formule;
			this.formuleC = formuleC;
		}

		public FormulesComplement_string(Long formulesId, Bordereau bordereau, int operateur, String operateurC, int codepays,
				String codepaysC, String rubrique, String rubriqueC, String designationpays, String designationpaysC,
				int tarifdouanier, String tarifdouanierC, String designationoperation, String designationoperationC,
				String numdomiciliation, String numdomiciliationC, String designationoperateur,
				String designationoperateurC, Long codeoperateur, String codeoperateurC, String designationdob,
				String designationdobC, int referencebanque, String referencebanqueC, BigDecimal montant,
				String montantC, BigDecimal coursf, String coursfC, BigDecimal contrevaleurf, String contrevaleurfC,
				int formule, String formuleC) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.tarifdouanier = tarifdouanier;
			this.tarifdouanierC = tarifdouanierC;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.numdomiciliation = numdomiciliation;
			this.numdomiciliationC = numdomiciliationC;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.codeoperateur = codeoperateur;
			this.codeoperateurC = codeoperateurC;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.referencebanque = referencebanque;
			this.referencebanqueC = referencebanqueC;
			this.montant = montant;
			this.montantC = montantC;
			this.coursf = coursf;
			this.coursfC = coursfC;
			this.contrevaleurf = contrevaleurf;
			this.contrevaleurfC = contrevaleurfC;
			this.formule = formule;
			this.formuleC = formuleC;
		}

		public FormulesComplement_string() {
			super();
			// TODO Auto-generated constructor stub
		}

		public String getColor() {
			return color;
		}

		public void setColor(String color) {
			this.color = color;
		}

		public String getImage() {
			return image;
		}

		public void setImage(String image) {
			this.image = image;
		}

		public FormulesComplement_string(Long formulesId, Bordereau bordereau, int operateur, String operateurC, int codepays,
				String codepaysC, String rubrique, String rubriqueC, String designationpays, String designationpaysC,
				int tarifdouanier, String tarifdouanierC, String designationoperation, String designationoperationC,
				String numdomiciliation, String numdomiciliationC, String designationoperateur,
				String designationoperateurC, Long codeoperateur, String codeoperateurC, String designationdob,
				String designationdobC, int referencebanque, String referencebanqueC, BigDecimal montant,
				String montantC, BigDecimal coursf, String coursfC, BigDecimal contrevaleurf, String contrevaleurfC,
				int formule, String formuleC, String color, String image) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.tarifdouanier = tarifdouanier;
			this.tarifdouanierC = tarifdouanierC;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.numdomiciliation = numdomiciliation;
			this.numdomiciliationC = numdomiciliationC;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.codeoperateur = codeoperateur;
			this.codeoperateurC = codeoperateurC;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.referencebanque = referencebanque;
			this.referencebanqueC = referencebanqueC;
			this.montant = montant;
			this.montantC = montantC;
			this.coursf = coursf;
			this.coursfC = coursfC;
			this.contrevaleurf = contrevaleurf;
			this.contrevaleurfC = contrevaleurfC;
			this.formule = formule;
			this.formuleC = formuleC;
			this.color = color;
			this.image = image;
		}

		public FormulesComplement_string(Bordereau bordereau, int operateur, String operateurC, int codepays, String codepaysC,
				String rubrique, String rubriqueC, String designationpays, String designationpaysC, int tarifdouanier,
				String tarifdouanierC, String designationoperation, String designationoperationC,
				String numdomiciliation, String numdomiciliationC, String designationoperateur,
				String designationoperateurC, Long codeoperateur, String codeoperateurC, String designationdob,
				String designationdobC, int referencebanque, String referencebanqueC, BigDecimal montant,
				String montantC, BigDecimal coursf, String coursfC, BigDecimal contrevaleurf, String contrevaleurfC,
				int formule, String formuleC, String color, String image) {
			super();
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.tarifdouanier = tarifdouanier;
			this.tarifdouanierC = tarifdouanierC;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.numdomiciliation = numdomiciliation;
			this.numdomiciliationC = numdomiciliationC;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.codeoperateur = codeoperateur;
			this.codeoperateurC = codeoperateurC;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.referencebanque = referencebanque;
			this.referencebanqueC = referencebanqueC;
			this.montant = montant;
			this.montantC = montantC;
			this.coursf = coursf;
			this.coursfC = coursfC;
			this.contrevaleurf = contrevaleurf;
			this.contrevaleurfC = contrevaleurfC;
			this.formule = formule;
			this.formuleC = formuleC;
			this.color = color;
			this.image = image;
		}

}
