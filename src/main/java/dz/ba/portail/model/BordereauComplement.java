package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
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
import javax.persistence.ManyToOne;
import javax.persistence.MapsId;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.hibernate.annotations.GenericGenerator;


/*@Entity
@Table(name="bordereau")*/
@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @XmlType(name = "", propOrder = { "typedeclaration", "sensflux", "banque",
 * "monnaie", "montantglobal", "nbrenregistrement", "datevaleur", "cours",
 * "contrevaleur" })
 */

@Entity
public class BordereauComplement implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -3987413989106749184L;

	
	  
	  
	  @Column(name="bordereauId")
	  private Long bordereauId;
	 
	//private Bordereau b;
	
	//private List<FormulesComplement> formulesc=new ArrayList<>();
	  private Set<FormulesComplement> formulesc=new HashSet<>();
	
	
	private TableUploadComplement tableUploadC;
	
	@Column(name = "typedeclaration", nullable = false )
	//@XmlElement(name = "TYPE_DECLARATION", required = true)
    protected String typedeclaration;
    
	@Column(name = "sensflux", nullable = false )
	//@XmlElement(name = "SENS_FLUX")
    protected int sensflux;
    
	@Column(name = "banque", nullable = false )
	//@XmlElement(name = "BANQUE")
    protected String banque;
	
	@Column(name = "monnaie", nullable = false )
	//@XmlElement(name = "MONNAIE", required = true)
    protected String monnaie;
	
	@Column(name = "montantglobal", nullable = false )
	//@XmlElement(name = "MONTANT_GLOBAL")
    protected BigDecimal montantglobal;
	
	@Column(name = "nbrenregistrement", nullable = false )
	//@XmlElement(name = "NBR_ENREGISTREMENT") 
    protected int nbrenregistrement;
	
	@Column(name = "datevaleur", nullable = false )
	//@XmlElement(name = "DATE_VALEUR", required = true)
    protected LocalDate datevaleur;
	
	@Column(name = "cours", nullable = false )
	//@XmlElement(name = "COURS")
    protected BigDecimal cours;
	
	@Column(name = "contrevaleur", nullable = false )
	//@XmlElement(name = "CONTRE_VALEUR")
    protected BigDecimal contrevaleur;
	
	private String color;	    
    private String image;
    
    private LocalDate dateBP;
    private LocalDate dateBank;

	

	public String getTypedeclaration() {
		return typedeclaration;
	}

	public void setTypedeclaration(String typedeclaration) {
		this.typedeclaration = typedeclaration;
	}

	public int getSensflux() {
		return sensflux;
	}

	public void setSensflux(int sensflux) {
		this.sensflux = sensflux;
	}

	
	public String getMonnaie() {
		return monnaie;
	}

	public void setMonnaie(String monnaie) {
		this.monnaie = monnaie;
	}

	public BigDecimal getMontantglobal() {
		return montantglobal;
	}

	public void setMontantglobal(BigDecimal montantglobal) {
		this.montantglobal = montantglobal;
	}

	public int getNbrenregistrement() {
		return nbrenregistrement;
	}

	public void setNbrenregistrement(int nbrenregistrement) {
		this.nbrenregistrement = nbrenregistrement;
	}

	

	public BigDecimal getCours() {
		return cours;
	}

	public void setCours(BigDecimal cours) {
		this.cours = cours;
	}

	public BigDecimal getContrevaleur() {
		return contrevaleur;
	}

	public void setContrevaleur(BigDecimal contrevaleur) {
		this.contrevaleur = contrevaleur;
	}

	

	public BordereauComplement() {
		super();
		// TODO Auto-generated constructor stub
	}

	
	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 */
	@Id
	public Long getBordereauId() {
		return bordereauId;
	}

	public void setBordereauId(Long bordereauId) {
		this.bordereauId = bordereauId;
	}

	@OneToMany(mappedBy = "bordereau",cascade = CascadeType.ALL,fetch = FetchType.EAGER)
	public Set<FormulesComplement> getFormulesc() {
		return formulesc;
	}

	
	
	public void setFormulesc(Set<FormulesComplement> formulesc) {
		this.formulesc = formulesc;
	}

	@ManyToOne
	@JoinColumn(name="numUpload")
	public TableUploadComplement getTableUploadC() {
		return tableUploadC;
	}

	public void setTableUploadC(TableUploadComplement tableUploadC) {
		this.tableUploadC = tableUploadC;
	}

	public BordereauComplement(Set<FormulesComplement> formulesc, TableUploadComplement tableUploadC,
			String typedeclaration, int sensflux, String banque, String monnaie, BigDecimal montantglobal,
			int nbrenregistrement, LocalDate datevaleur, BigDecimal cours, BigDecimal contrevaleur) {
		super();
		this.formulesc = formulesc;
		this.tableUploadC = tableUploadC;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.banque = banque;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.nbrenregistrement = nbrenregistrement;
		this.datevaleur = datevaleur;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
	}

	public BordereauComplement(Set<FormulesComplement> formulesc, String typedeclaration, int sensflux, String banque,
			String monnaie, BigDecimal montantglobal, int nbrenregistrement, LocalDate datevaleur, BigDecimal cours,
			BigDecimal contrevaleur) {
		super();
		this.formulesc = formulesc;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.banque = banque;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.nbrenregistrement = nbrenregistrement;
		this.datevaleur = datevaleur;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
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

	public BordereauComplement(Set<FormulesComplement> formulesc, TableUploadComplement tableUploadC,
			String typedeclaration, int sensflux, String banque, String monnaie, BigDecimal montantglobal,
			int nbrenregistrement, LocalDate datevaleur, BigDecimal cours, BigDecimal contrevaleur, String color,
			String image) {
		super();
		this.formulesc = formulesc;
		this.tableUploadC = tableUploadC;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.banque = banque;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.nbrenregistrement = nbrenregistrement;
		this.datevaleur = datevaleur;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
		this.color = color;
		this.image = image;
	}

	public String getBanque() {
		return banque;
	}

	public void setBanque(String banque) {
		this.banque = banque;
	}

	public LocalDate getDatevaleur() {
		return datevaleur;
	}

	public void setDatevaleur(LocalDate datevaleur) {
		this.datevaleur = datevaleur;
	}

	public LocalDate getDateBP() {
		return dateBP;
	}

	public void setDateBP(LocalDate dateBP) {
		this.dateBP = dateBP;
	}

	public LocalDate getDateBank() {
		return dateBank;
	}

	public void setDateBank(LocalDate dateBank) {
		this.dateBank = dateBank;
	}

	public BordereauComplement(Long bordereauId, Set<FormulesComplement> formulesc, TableUploadComplement tableUploadC,
			String typedeclaration, int sensflux, String banque, String monnaie, BigDecimal montantglobal,
			int nbrenregistrement, LocalDate datevaleur, BigDecimal cours, BigDecimal contrevaleur, String color,
			String image, LocalDate dateBP, LocalDate dateBank) {
		super();
		this.bordereauId = bordereauId;
		this.formulesc = formulesc;
		this.tableUploadC = tableUploadC;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.banque = banque;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.nbrenregistrement = nbrenregistrement;
		this.datevaleur = datevaleur;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
		this.color = color;
		this.image = image;
		this.dateBP = dateBP;
		this.dateBank = dateBank;
	}

	
	/*
	 * @OneToOne(fetch = FetchType.EAGER,cascade = CascadeType.ALL)
	 * 
	 * @MapsId public Bordereau getB() { return b; }
	 * 
	 * public void setB(Bordereau b) { this.b = b; }
	 */

	
	
	
	

	
	
	
}
