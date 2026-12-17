package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class BordereauError implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -4799633637568967215L;
	
	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 */
	private Long bordereauIdError;
	
	private String fileName;
	
	private int BordereauUploadedOrder;
	
	private LocalDate dateSys;
	
	private LocalDateTime dateSysTime;
	
	
	
	//@OneToMany(mappedBy = "bordereauError",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	private List<ErrorList> errorList;
	
	private String directionORD;
	private String directionDEST;
	
	//@OneToMany(mappedBy = "bordereauError",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    private List<FormuleError> formuleError;
	
	private int errorListCount;
	
	
	@Column(name = "typedeclaration")
	//@XmlElement(name = "TYPE_DECLARATION", required = true)
	private String typedeclaration;
    
	@Column(name = "sensflux")
	//@XmlElement(name = "SENS_FLUX")
	private int sensflux;
    
	@Column(name = "banque")
	//@XmlElement(name = "BANQUE")
	private String banque;
	
	@Column(name = "monnaie")
	//@XmlElement(name = "MONNAIE", required = true)
	private String monnaie;
	
	@Column(name = "montantglobal")
	//@XmlElement(name = "MONTANT_GLOBAL")
	private BigDecimal montantglobal;
	
	@Column(name = "nbrenregistrement")
	//@XmlElement(name = "NBR_ENREGISTREMENT") 
	private int nbrenregistrement;
	
	@Column(name = "datevaleur")
	//@XmlElement(name = "DATE_VALEUR", required = true)
	private String datevaleur;
	
	@Column(name = "cours")
	//@XmlElement(name = "COURS")
	private BigDecimal cours;
	
	@Column(name = "contrevaleur")
	//@XmlElement(name = "CONTRE_VALEUR")
	private BigDecimal contrevaleur;

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public int getBordereauUploadedOrder() {
		return BordereauUploadedOrder;
	}

	public void setBordereauUploadedOrder(int bordereauUploadedOrder) {
		BordereauUploadedOrder = bordereauUploadedOrder;
	}

	public LocalDate getDateSys() {
		return dateSys;
	}

	public void setDateSys(LocalDate dateSys) {
		this.dateSys = dateSys;
	}

	public LocalDateTime getDateSysTime() {
		return dateSysTime;
	}

	public void setDateSysTime(LocalDateTime dateSysTime) {
		this.dateSysTime = dateSysTime;
	}

	
	@OneToMany(mappedBy = "bordereauError",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	public List<ErrorList> getErrorList() {
		return errorList;
	}

	public void setErrorList(List<ErrorList> errorList) {
		this.errorList = errorList;
	}

	public String getDirectionORD() {
		return directionORD;
	}

	public void setDirectionORD(String directionORD) {
		this.directionORD = directionORD;
	}

	public String getDirectionDEST() {
		return directionDEST;
	}

	public void setDirectionDEST(String directionDEST) {
		this.directionDEST = directionDEST;
	}

	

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

	public String getBanque() {
		return banque;
	}

	public void setBanque(String banque) {
		this.banque = banque;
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

	public String getDatevaleur() {
		return datevaleur;
	}

	public void setDatevaleur(String datevaleur) {
		this.datevaleur = datevaleur;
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

	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	public Long getBordereauIdError() {
		return bordereauIdError;
	}

	public void setBordereauIdError(Long bordereauIdError) {
		this.bordereauIdError = bordereauIdError;
	}

	public BordereauError() {
		super();
		// TODO Auto-generated constructor stub
	}

	@OneToMany(mappedBy = "bordereauError",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	public List<FormuleError> getFormuleError() {
		return formuleError;
	}

	public void setFormuleError(List<FormuleError> formuleError) {
		this.formuleError = formuleError;
	}

	public BordereauError(String fileName, int bordereauUploadedOrder, LocalDate dateSys, LocalDateTime dateSysTime,
			List<ErrorList> errorList, String directionORD, String directionDEST, List<FormuleError> formuleError,
			String typedeclaration, int sensflux, String banque, String monnaie, BigDecimal montantglobal,
			int nbrenregistrement, String datevaleur, BigDecimal cours, BigDecimal contrevaleur) {
		super();
		this.fileName = fileName;
		BordereauUploadedOrder = bordereauUploadedOrder;
		this.dateSys = dateSys;
		this.dateSysTime = dateSysTime;
		this.errorList = errorList;
		this.directionORD = directionORD;
		this.directionDEST = directionDEST;
		this.formuleError = formuleError;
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

	public int getErrorListCount() {
		return errorListCount;
	}

	public void setErrorListCount(int errorListCount) {
		this.errorListCount = errorListCount;
	}
	

}
