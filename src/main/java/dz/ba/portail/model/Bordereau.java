package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.LazyCollection;
import org.hibernate.annotations.LazyCollectionOption;


/*@Entity
@Table(name="bordereau")*/
@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @XmlType(name = "", propOrder = { "typedeclaration", "sensflux", "banque",
 * "monnaie", "montantglobal", "nbrenregistrement", "datevaleur", "cours",
 * "contrevaleur" })
 */
@Entity
@Table(name="bordereau")

public class Bordereau implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -3987413989106749184L;

	
	  
	  
	  @Column(name="bordereauId")
	  private Long bordereauId;
	 
	//private BordereauComplement bc;
	
	private Collection<Formules> formules;
	
	
	private TableUpload tableUpload;
	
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

	

	public Bordereau() {
		super();
		// TODO Auto-generated constructor stub
	}

	
	@Id
	  
	  @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	  
	  @GenericGenerator(name = "native", strategy = "native")
	public Long getBordereauId() {
		return bordereauId;
	}

	public void setBordereauId(Long bordereauId) {
		this.bordereauId = bordereauId;
	}

	//@OneToMany(mappedBy = "bordereau",cascade = CascadeType.ALL,orphanRemoval =true,fetch = FetchType.EAGER)
	@OneToMany(mappedBy = "bordereau",cascade = CascadeType.ALL,orphanRemoval =true)  // removed 9/8/22 ,fetch = FetchType.EAGER)
	@LazyCollection(LazyCollectionOption.TRUE)
	public Collection<Formules> getFormules() {
		return formules;
	}

	public void setFormules(Collection<Formules> formules) {
		this.formules = formules;
	}

	@ManyToOne
	@JoinColumn(name="numUpload")
	public TableUpload getTableUpload() {
		return tableUpload;
	}

	public void setTableUpload(TableUpload tableUpload) {
		this.tableUpload = tableUpload;
	}

	public Bordereau(List<Formules> formules, TableUpload tableUpload, String typedeclaration, int sensflux, String banque,
			String monnaie, BigDecimal montantglobal, int nbrenregistrement, LocalDate datevaleur, BigDecimal cours,
			BigDecimal contrevaleur) {
		super();
		this.formules = formules;
		this.tableUpload = tableUpload;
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

	public Bordereau(List<Formules> formules, String typedeclaration, int sensflux, String banque, String monnaie,
			BigDecimal montantglobal, int nbrenregistrement, LocalDate datevaleur, BigDecimal cours,
			BigDecimal contrevaleur) {
		super();
		this.formules = formules;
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

	@Override
	public int hashCode() {
		return Objects.hash(banque, contrevaleur, cours, datevaleur, formules, monnaie, montantglobal,
				nbrenregistrement, sensflux, typedeclaration);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Bordereau other = (Bordereau) obj;
		return Objects.equals(banque, other.banque) && Objects.equals(contrevaleur, other.contrevaleur)
				&& Objects.equals(cours, other.cours) && Objects.equals(datevaleur, other.datevaleur)
				&& Objects.equals(formules, other.formules) && Objects.equals(monnaie, other.monnaie)
				&& Objects.equals(montantglobal, other.montantglobal) && nbrenregistrement == other.nbrenregistrement
				&& sensflux == other.sensflux && Objects.equals(typedeclaration, other.typedeclaration);
	}

	
	
	

	/*
	 * @OneToOne(mappedBy = "b",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	 * public BordereauComplement getBc() { return bc; }
	 * 
	 * public void setBc(BordereauComplement bc) { this.bc = bc; }
	 */

	
	
	
}
