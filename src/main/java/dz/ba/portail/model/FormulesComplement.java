package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.MapsId;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class FormulesComplement implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2443602939964539013L;

	  @Column(name="formulesId")
		 
		private Long formulesId;
	  
	 // private Formules f;
		
		
		private BordereauComplement bordereau;
		
		@Column(name = "operateur", nullable = false )
		//@XmlElement(name = "OPERATEUR")
	    protected int operateur;
		@Column(name = "operateur_c" ) //@XmlElement(name = "OPERATEUR") 
		protected boolean operateurC;
		@Column(name = "operateur_Color", nullable = true ) //@XmlElement(name = "OPERATEUR")
		protected String operateurColor;
		 

	    @Column(name = "codepays", nullable = false )
	    //@XmlElement(name = "CODE_PAYS")
	    protected int codepays;
	    @Column(name = "codepays_c" )
	    //@XmlElement(name = "CODE_PAYS")
	    protected boolean codepaysC;
	    @Column(name = "codepays_color", nullable = true )
	    //@XmlElement(name = "CODE_PAYS")
	    protected String codepaysColor;
	    
	    
	    @Column(name = "rubrique", nullable = false )
	    //@XmlElement(name = "RUBRIQUE")
	    protected String rubrique;
		
		  @Column(name = "rubrique_c" ) //@XmlElement(name = "RUBRIQUE") protected
		  boolean rubriqueC;
		  
		  @Column(name = "rubrique_color", nullable = true ) //@XmlElement(name =  "RUBRIQUE") 
		  protected String rubriqColor;
		 

	    @Column(name = "designationpays", nullable = false )
	    //@XmlElement(name = "DESIGNATION_PAYS", required = true)
	    protected String designationpays;
	    @Column(name = "designationpays_c" )
	    //@XmlElement(name = "DESIGNATION_PAYS", required = true)
	    protected boolean designationpaysC;
	    @Column(name = "designationpays_color", nullable = true )
	    //@XmlElement(name = "DESIGNATION_PAYS", required = true)
	    protected String designationpaysColor;
	    
	    
	    @Column(name = "tarifdouanier", nullable = false )
	    //@XmlElement(name = "TARIF_DOUANIER")
	    protected String tarifdouanier;
		/*
		 * @Column(name = "tarifdouanierc" ) //@XmlElement(name = "TARIF_DOUANIER")
		 * protected boolean tarifdouanierC;
		 * 
		 * @Column(name = "tarifdouaniercolor", nullable = true ) //@XmlElement(name =
		 * "TARIF_DOUANIER") protected String tarifdouanierColor;
		 */

	    @Column(name = "designationoperation", nullable = false )
	    //@XmlElement(name = "DESIGNATION_OPERATION", required = true)
	    protected String designationoperation;
	    @Column(name = "designationoperation_c" )
	    //@XmlElement(name = "DESIGNATION_OPERATION", required = true)
	    protected boolean designationoperationC;
	    @Column(name = "designationoperation_color", nullable = true )
	    //@XmlElement(name = "DESIGNATION_OPERATION", required = true)
	    protected String designationoperationColor;

	    @Column(name = "numdomiciliation", nullable = false )
	    //@XmlElement(name = "NUM_DOMICILIATION", required = true)
	    protected String numdomiciliation;
		/*
		 * @Column(name = "numdomiciliationc" ) //@XmlElement(name =
		 * "NUM_DOMICILIATION", required = true) protected boolean numdomiciliationC;
		 * 
		 * @Column(name = "numdomiciliationcolor", nullable = true ) //@XmlElement(name
		 * = "NUM_DOMICILIATION", required = true) protected String
		 * numdomiciliationColor;
		 */

	    @Column(name = "designationoperateur", nullable = false )
	    //@XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
	    protected String designationoperateur;
	    @Column(name = "designationoperateur_c")
	    //@XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
	    protected boolean designationoperateurC;
	    @Column(name = "designationoperateur_color", nullable = true )
	    //@XmlElement(name = "DESIGNATION_OPERATEUR", required = true)
	    protected String designationoperateurColor;

	    @Column(name = "codeoperateur", nullable = false )
	    //@XmlElement(name = "CODE_OPERATEUR")
	    protected String codeoperateur;
		
		  @Column(name = "codeoperateur_c" ) //@XmlElement(name = "CODE_OPERATEUR")
		  protected boolean codeoperateurC;
		  
		  @Column(name = "codeoperateur_color", nullable = true ) //@XmlElement(name = "CODE_OPERATEUR") 
          protected String codeoperateurColor;
		 

	    @Column(name = "designationdob", nullable = false )
	    //@XmlElement(name = "DESIGNATION_DOB", required = true)
	    protected String designationdob;
	    @Column(name = "designationdob_c")
	    //@XmlElement(name = "DESIGNATION_DOB", required = true)
	    protected boolean designationdobC;
	    @Column(name = "designationdob_color", nullable = true )
	    //@XmlElement(name = "DESIGNATION_DOB", required = true)
	    protected String designationdobColor;
	    

	    
	    @Column(name = "referencebanque", nullable = false )
	    //@XmlElement(name = "REFERENCE_BANQUE")
	    protected String referencebanque;
		/*
		 * @Column(name = "referencebanquec" ) //@XmlElement(name = "REFERENCE_BANQUE")
		 * protected boolean referencebanqueC;
		 * 
		 * @Column(name = "referencebanquecolor", nullable = true ) //@XmlElement(name =
		 * "REFERENCE_BANQUE") protected String referencebanqueColor;
		 */

	    @Column(name = "montant", nullable = false )
	    //@XmlElement(name = "MONTANT")
	    protected BigDecimal montant;
		/*
		 * @Column(name = "montantc" ) //@XmlElement(name = "MONTANT") protected boolean
		 * montantC;
		 * 
		 * @Column(name = "montantcolor", nullable = true ) //@XmlElement(name =
		 * "MONTANT") protected String montantColor;
		 */

	    @Column(name = "coursf", nullable = false )
	    //@XmlElement(name = "COURS_F")
	    protected BigDecimal coursf;
		/*
		 * @Column(name = "coursfc" ) //@XmlElement(name = "COURS_F") protected boolean
		 * coursfC;
		 * 
		 * @Column(name = "coursfcolor", nullable = true ) //@XmlElement(name =
		 * "COURS_F") protected String coursfColor;
		 */

	    @Column(name = "contrevaleurf", nullable = false )
	    //@XmlElement(name = "CONTRE_VALEUR_F")
	    protected BigDecimal contrevaleurf;
		/*
		 * @Column(name = "contrevaleurfc") //@XmlElement(name = "CONTRE_VALEUR_F")
		 * protected boolean contrevaleurfC;
		 * 
		 * @Column(name = "contrevaleurfcolor", nullable = true ) //@XmlElement(name =
		 * "CONTRE_VALEUR_F") protected String contrevaleurfColor;
		 */
	    @Column(name = "formule", nullable = false )
	    //@XmlElement(name = "FORMULE")
	    protected int formule;
		/*
		 * @Column(name = "formulec" ) //@XmlElement(name = "FORMULE") protected boolean
		 * formuleC;
		 * 
		 * @Column(name = "formulecolor", nullable = true ) //@XmlElement(name =
		 * "FORMULE") protected String formuleColor;
		 */
	    
	    private String color;	    
	    private String image;
	    
	    private Set<User> editedBy=new HashSet<User>();
	    
	    @Column(name = "designationOperateur_BP", nullable = true )
	    private String designationOperateurBP;
	    @Column(name = "designationOperateur_BPC", nullable = true )
	    private boolean designationOperateurBPC;
	    @Column(name = "designationOperateur_BPColor", nullable = true )
	    private String designationOperateurBPColor;
	    
	    @Column(name = "designationPay_BP", nullable = false )
	    private String designationPayBP;
	    @Column(name = "designationPay_BPC", nullable = false )
	    private boolean designationPayBPC;
	    @Column(name = "designationPay_BPColor", nullable = false )
	    private String designationPayBPColor;
	    
	    private String modeReglement;
	    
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

		@ManyToOne   //(optional = false)
		@JoinColumn(name = "bordereauId")
		public BordereauComplement getBordereau() {
			return bordereau;
		}

		public void setBordereau(BordereauComplement bordereau) {
			this.bordereau = bordereau;
		}

		



	

		public boolean isDesignationpaysC() {
			return designationpaysC;
		}

		public void setDesignationpaysC(boolean designationpaysC) {
			this.designationpaysC = designationpaysC;
		}

		

		
		

		public boolean isDesignationoperateurC() {
			return designationoperateurC;
		}

		public void setDesignationoperateurC(boolean designationoperateurC) {
			this.designationoperateurC = designationoperateurC;
		}

		
		public FormulesComplement() {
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

		

	

	

		public String getDesignationpaysColor() {
			return designationpaysColor;
		}

		public void setDesignationpaysColor(String designationpaysColor) {
			this.designationpaysColor = designationpaysColor;
		}

		

		public String getDesignationoperateurColor() {
			return designationoperateurColor;
		}

		public void setDesignationoperateurColor(String designationoperateurColor) {
			this.designationoperateurColor = designationoperateurColor;
		}

	

		

		public FormulesComplement(Long formulesId, BordereauComplement bordereau, int operateur,  int codepays, String rubrique,
				 String designationpays, boolean designationpaysC,
				String designationpaysColor, String tarifdouanier, 
				String designationoperation, boolean designationoperationC, String designationoperationColor,
				String numdomiciliation, 
				String designationoperateur, boolean designationoperateurC, String designationoperateurColor,
				String codeoperateur, String designationdob,
				boolean designationdobC, String designationdobColor, String referencebanque,  BigDecimal montant,
				BigDecimal coursf,  BigDecimal contrevaleurf,
				int formule, 
				String color, String image) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			
			this.codepays = codepays;
			
			this.rubrique = rubrique;
			
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
			
			this.designationoperation = designationoperation;
			
			this.numdomiciliation = numdomiciliation;
			
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			
			this.designationdob = designationdob;
		
			this.referencebanque = referencebanque;
			
			this.montant = montant;
			
			this.coursf = coursf;
			
			this.contrevaleurf = contrevaleurf;
			
			this.formule = formule;
			
			this.color = color;
			this.image = image;
		}

		public FormulesComplement(BordereauComplement bordereau, int operateur, 
				int codepays, String rubrique,  String designationpays, boolean designationpaysC, String designationpaysColor,
				String tarifdouanier,  String designationoperation,
				boolean designationoperationC, String designationoperationColor, String numdomiciliation,
				 String designationoperateur,
				boolean designationoperateurC, String designationoperateurColor, String codeoperateur,
				 String designationdob, boolean designationdobC,
				String designationdobColor, String referencebanque, 
				BigDecimal montant,  BigDecimal coursf,  BigDecimal contrevaleurf, 
				int formule,  String color, String image) {
			super();
			this.bordereau = bordereau;
			this.operateur = operateur;
			
			this.codepays = codepays;
			
			this.rubrique = rubrique;
			
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
			
			this.designationoperation = designationoperation;
			
			this.numdomiciliation = numdomiciliation;
			
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			
			this.designationdob = designationdob;
			
			this.referencebanque = referencebanque;
			
			this.montant = montant;
			
			this.coursf = coursf;
			
			this.contrevaleurf = contrevaleurf;
			
			this.formule = formule;
			
			this.color = color;
			this.image = image;
		}

		@Override
		public String toString() {
			StringBuilder builder = new StringBuilder();
			builder.append("FormulesComplement [formulesId=");
			builder.append(formulesId);
			builder.append(", operateur=");
			builder.append(operateur);
			
			builder.append(", codepays=");
			builder.append(codepays);
			
			
			builder.append(", rubrique=");
			builder.append(rubrique);
			
			builder.append(", designationpays=");
			builder.append(designationpays);
			builder.append(", designationpaysC=");
			builder.append(designationpaysC);
			builder.append(", designationpaysColor=");
			builder.append(designationpaysColor);
			builder.append(", tarifdouanier=");
			builder.append(tarifdouanier);
			
			builder.append(", designationoperation=");
			builder.append(designationoperation);
			
			
			builder.append(", numdomiciliation=");
			builder.append(numdomiciliation);
			
			builder.append(", designationoperateur=");
			builder.append(designationoperateur);
			builder.append(", designationoperateurC=");
			builder.append(designationoperateurC);
			builder.append(", designationoperateurColor=");
			builder.append(designationoperateurColor);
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
			
			builder.append(", color=");
			builder.append(color);
			builder.append(", image=");
			builder.append(image);
			builder.append("]");
			return builder.toString();
		}

		public String getTarifdouanier() {
			return tarifdouanier;
		}

		public void setTarifdouanier(String tarifdouanier) {
			this.tarifdouanier = tarifdouanier;
		}

		public String getCodeoperateur() {
			return codeoperateur;
		}

		public void setCodeoperateur(String codeoperateur) {
			this.codeoperateur = codeoperateur;
		}

		@ManyToMany(cascade = {
		        CascadeType.PERSIST,
		        CascadeType.MERGE
		    })
		@JoinTable(name = "user_formulesComplement",joinColumns = @JoinColumn(name="formulesId")
		,inverseJoinColumns = @JoinColumn(name="userId"))
		public Set<User> getEditedBy() {
			return editedBy;
		}

		public void setEditedBy(Set<User> editedBy) {
			this.editedBy = editedBy;
		}

		public FormulesComplement(Long formulesId, BordereauComplement bordereau, int operateur, 
				int codepays, String rubrique,
				String designationpays, boolean designationpaysC,
				String designationpaysColor, String tarifdouanier, 
				String designationoperation, boolean designationoperationC, String designationoperationColor,
				String numdomiciliation, 
				String designationoperateur, boolean designationoperateurC, String designationoperateurColor,
				String codeoperateur, String designationdob,
				boolean designationdobC, String designationdobColor, String referencebanque,  BigDecimal montant, 
				BigDecimal coursf,  BigDecimal contrevaleurf,
				 int formule, 
				String color, String image, Set<User> editedBy) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			
			this.codepays = codepays;
			
			this.rubrique = rubrique;
			
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
		
			this.designationoperation = designationoperation;
		
			this.numdomiciliation = numdomiciliation;
			
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			
			this.designationdob = designationdob;
			
			this.referencebanque = referencebanque;
			
			this.montant = montant;
			
			this.coursf = coursf;
			
			this.contrevaleurf = contrevaleurf;
			
			this.formule = formule;
			
			this.color = color;
			this.image = image;
			this.editedBy = editedBy;
		}

		public String getDesignationOperateurBP() {
			return designationOperateurBP;
		}

		public void setDesignationOperateurBP(String designationOperateurBP) {
			this.designationOperateurBP = designationOperateurBP;
		}

		public String getDesignationOperateurBPColor() {
			return designationOperateurBPColor;
		}

		public void setDesignationOperateurBPColor(String designationOperateurBPColor) {
			this.designationOperateurBPColor = designationOperateurBPColor;
		}

		public String getDesignationPayBP() {
			return designationPayBP;
		}

		public void setDesignationPayBP(String designationPayBP) {
			this.designationPayBP = designationPayBP;
		}

		public String getDesignationPayBPColor() {
			return designationPayBPColor;
		}

		public void setDesignationPayBPColor(String designationPayBPColor) {
			this.designationPayBPColor = designationPayBPColor;
		}

		public boolean isDesignationOperateurBPC() {
			return designationOperateurBPC;
		}

		public void setDesignationOperateurBPC(boolean designationOperateurBPC) {
			this.designationOperateurBPC = designationOperateurBPC;
		}

		public boolean isDesignationPayBPC() {
			return designationPayBPC;
		}

		public void setDesignationPayBPC(boolean designationPayBPC) {
			this.designationPayBPC = designationPayBPC;
		}

		public FormulesComplement(Long formulesId, BordereauComplement bordereau, int operateur, int codepays,
				String rubrique, String designationpays,
				boolean designationpaysC, String designationpaysColor, String tarifdouanier,
				String designationoperation, boolean designationoperationC, String designationoperationColor,
				String numdomiciliation, String designationoperateur, boolean designationoperateurC,
				String designationoperateurColor, String codeoperateur, String designationdob, boolean designationdobC,
				String designationdobColor, String referencebanque, BigDecimal montant, BigDecimal coursf,
				BigDecimal contrevaleurf, int formule, String color, String image, Set<User> editedBy,
				String designationOperateurBP, boolean designationOperateurBPC, String designationOperateurBPColor,
				String designationPayBP, boolean designationPayBPC, String designationPayBPColor) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.codepays = codepays;
			
			this.rubrique = rubrique;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
			this.designationoperation = designationoperation;
			
			this.numdomiciliation = numdomiciliation;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			this.designationdob = designationdob;
			
			this.referencebanque = referencebanque;
			this.montant = montant;
			this.coursf = coursf;
			this.contrevaleurf = contrevaleurf;
			this.formule = formule;
			this.color = color;
			this.image = image;
			this.editedBy = editedBy;
			this.designationOperateurBP = designationOperateurBP;
			this.designationOperateurBPC = designationOperateurBPC;
			this.designationOperateurBPColor = designationOperateurBPColor;
			this.designationPayBP = designationPayBP;
			this.designationPayBPC = designationPayBPC;
			this.designationPayBPColor = designationPayBPColor;
		}

		public String getModeReglement() {
			return modeReglement;
		}

		public void setModeReglement(String modeReglement) {
			this.modeReglement = modeReglement;
		}

		public FormulesComplement(Long formulesId, BordereauComplement bordereau, int operateur, int codepays,
				 String rubrique, String designationpays,
				boolean designationpaysC, String designationpaysColor, String tarifdouanier,
				String designationoperation,
				String numdomiciliation, String designationoperateur, boolean designationoperateurC,
				String designationoperateurColor, String codeoperateur, String designationdob,String referencebanque, BigDecimal montant, BigDecimal coursf,
				BigDecimal contrevaleurf, int formule, String color, String image, Set<User> editedBy,
				String designationOperateurBP, boolean designationOperateurBPC, String designationOperateurBPColor,
				String designationPayBP, boolean designationPayBPC, String designationPayBPColor,
				String modeReglement) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.codepays = codepays;
			
			this.rubrique = rubrique;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
			this.designationoperation = designationoperation;
			
			this.numdomiciliation = numdomiciliation;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			this.designationdob = designationdob;
			
			this.referencebanque = referencebanque;
			this.montant = montant;
			this.coursf = coursf;
			this.contrevaleurf = contrevaleurf;
			this.formule = formule;
			this.color = color;
			this.image = image;
			this.editedBy = editedBy;
			this.designationOperateurBP = designationOperateurBP;
			this.designationOperateurBPC = designationOperateurBPC;
			this.designationOperateurBPColor = designationOperateurBPColor;
			this.designationPayBP = designationPayBP;
			this.designationPayBPC = designationPayBPC;
			this.designationPayBPColor = designationPayBPColor;
			this.modeReglement = modeReglement;
		}

		public boolean isOperateurC() {
			return operateurC;
		}

		public void setOperateurC(boolean operateurC) {
			this.operateurC = operateurC;
		}

		public String getOperateurColor() {
			return operateurColor;
		}

		public void setOperateurColor(String operateurColor) {
			this.operateurColor = operateurColor;
		}

		public boolean isCodepaysC() {
			return codepaysC;
		}

		public void setCodepaysC(boolean codepaysC) {
			this.codepaysC = codepaysC;
		}

		public String getCodepaysColor() {
			return codepaysColor;
		}

		public void setCodepaysColor(String codepaysColor) {
			this.codepaysColor = codepaysColor;
		}

		public boolean isRubriqueC() {
			return rubriqueC;
		}

		public void setRubriqueC(boolean rubriqueC) {
			this.rubriqueC = rubriqueC;
		}

		public String getRubriqColor() {
			return rubriqColor;
		}

		public void setRubriqColor(String rubriqColor) {
			this.rubriqColor = rubriqColor;
		}

		public boolean isDesignationoperationC() {
			return designationoperationC;
		}

		public void setDesignationoperationC(boolean designationoperationC) {
			this.designationoperationC = designationoperationC;
		}

		public String getDesignationoperationColor() {
			return designationoperationColor;
		}

		public void setDesignationoperationColor(String designationoperationColor) {
			this.designationoperationColor = designationoperationColor;
		}

		public boolean isDesignationdobC() {
			return designationdobC;
		}

		public void setDesignationdobC(boolean designationdobC) {
			this.designationdobC = designationdobC;
		}

		public String getDesignationdobColor() {
			return designationdobColor;
		}

		public void setDesignationdobColor(String designationdobColor) {
			this.designationdobColor = designationdobColor;
		}

		public FormulesComplement(Long formulesId, BordereauComplement bordereau, int operateur, boolean operateurC,
				String operateurColor, int codepays, boolean codepaysC, String codepaysColor, String rubrique,
				boolean rubriqueC, String rubriqColor, String designationpays, boolean designationpaysC,
				String designationpaysColor, String tarifdouanier, String designationoperation,
				boolean designationoperationC, String designationoperationColor, String numdomiciliation,
				String designationoperateur, boolean designationoperateurC, String designationoperateurColor,
				String codeoperateur, String designationdob, boolean designationdobC, String designationdobColor,
				String referencebanque, BigDecimal montant, BigDecimal coursf, BigDecimal contrevaleurf, int formule,
				String color, String image, Set<User> editedBy, String designationOperateurBP,
				boolean designationOperateurBPC, String designationOperateurBPColor, String designationPayBP,
				boolean designationPayBPC, String designationPayBPColor, String modeReglement) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.operateurColor = operateurColor;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.codepaysColor = codepaysColor;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.rubriqColor = rubriqColor;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.designationoperationColor = designationoperationColor;
			this.numdomiciliation = numdomiciliation;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.designationdobColor = designationdobColor;
			this.referencebanque = referencebanque;
			this.montant = montant;
			this.coursf = coursf;
			this.contrevaleurf = contrevaleurf;
			this.formule = formule;
			this.color = color;
			this.image = image;
			this.editedBy = editedBy;
			this.designationOperateurBP = designationOperateurBP;
			this.designationOperateurBPC = designationOperateurBPC;
			this.designationOperateurBPColor = designationOperateurBPColor;
			this.designationPayBP = designationPayBP;
			this.designationPayBPC = designationPayBPC;
			this.designationPayBPColor = designationPayBPColor;
			this.modeReglement = modeReglement;
		}

		public FormulesComplement(Long formulesId, BordereauComplement bordereau, int operateur, boolean operateurC,
				String operateurColor, int codepays, boolean codepaysC, String codepaysColor, String rubrique,
				boolean rubriqueC, String rubriqColor, String designationpays, boolean designationpaysC,
				String designationpaysColor, String tarifdouanier, String designationoperation,
				boolean designationoperationC, String designationoperationColor, String numdomiciliation,
				String designationoperateur, boolean designationoperateurC, String designationoperateurColor,
				String codeoperateur, boolean codeoperateurC, String codeoperateurColor, String designationdob,
				boolean designationdobC, String designationdobColor, String referencebanque, BigDecimal montant,
				BigDecimal coursf, BigDecimal contrevaleurf, int formule, String color, String image,
				Set<User> editedBy, String designationOperateurBP, boolean designationOperateurBPC,
				String designationOperateurBPColor, String designationPayBP, boolean designationPayBPC,
				String designationPayBPColor, String modeReglement) {
			super();
			this.formulesId = formulesId;
			this.bordereau = bordereau;
			this.operateur = operateur;
			this.operateurC = operateurC;
			this.operateurColor = operateurColor;
			this.codepays = codepays;
			this.codepaysC = codepaysC;
			this.codepaysColor = codepaysColor;
			this.rubrique = rubrique;
			this.rubriqueC = rubriqueC;
			this.rubriqColor = rubriqColor;
			this.designationpays = designationpays;
			this.designationpaysC = designationpaysC;
			this.designationpaysColor = designationpaysColor;
			this.tarifdouanier = tarifdouanier;
			this.designationoperation = designationoperation;
			this.designationoperationC = designationoperationC;
			this.designationoperationColor = designationoperationColor;
			this.numdomiciliation = numdomiciliation;
			this.designationoperateur = designationoperateur;
			this.designationoperateurC = designationoperateurC;
			this.designationoperateurColor = designationoperateurColor;
			this.codeoperateur = codeoperateur;
			this.codeoperateurC = codeoperateurC;
			this.codeoperateurColor = codeoperateurColor;
			this.designationdob = designationdob;
			this.designationdobC = designationdobC;
			this.designationdobColor = designationdobColor;
			this.referencebanque = referencebanque;
			this.montant = montant;
			this.coursf = coursf;
			this.contrevaleurf = contrevaleurf;
			this.formule = formule;
			this.color = color;
			this.image = image;
			this.editedBy = editedBy;
			this.designationOperateurBP = designationOperateurBP;
			this.designationOperateurBPC = designationOperateurBPC;
			this.designationOperateurBPColor = designationOperateurBPColor;
			this.designationPayBP = designationPayBP;
			this.designationPayBPC = designationPayBPC;
			this.designationPayBPColor = designationPayBPColor;
			this.modeReglement = modeReglement;
		}

		public boolean isCodeoperateurC() {
			return codeoperateurC;
		}

		public void setCodeoperateurC(boolean codeoperateurC) {
			this.codeoperateurC = codeoperateurC;
		}

		public String getCodeoperateurColor() {
			return codeoperateurColor;
		}

		public void setCodeoperateurColor(String codeoperateurColor) {
			this.codeoperateurColor = codeoperateurColor;
		}

		

		

		

		

		/*
		 * @OneToOne(fetch =FetchType.EAGER,cascade = CascadeType.ALL)
		 * 
		 * @MapsId public Formules getF() { return f; }
		 * 
		 * public void setF(Formules f) { this.f = f; }
		 */

	
		

}
