package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class BordereauInfo implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 866630266302022841L;

	
	private Long bordereauInforId;
	
	private int nbrBordereaus;
	
	private int nbrFormules;
	
	private String ordonnateur;
	
	private String destinataire;
	
	private LocalDate dateValeur;
	
	private LocalDateTime dateTimeReception;
	
	private LocalDate dateReception;
	
	private String idOrganisme;
	
	private String typedeclaration;
    	
	private int sensflux;
    	
	private String monnaie;
		
	private BigDecimal montantglobal;
		
	private BigDecimal cours;
	
	private BigDecimal contrevaleur;
	
	private TableUpload tableUpload;
	
	@Id
	  
	  @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	  
	  @GenericGenerator(name = "native", strategy = "native")
	public Long getBordereauInforId() {
		return bordereauInforId;
	}

	public void setBordereauInforId(Long bordereauInforId) {
		this.bordereauInforId = bordereauInforId;
	}

	
	@ManyToOne(fetch = FetchType.LAZY)    // 9/8/22
	@JoinColumn(name="numUpload")
	public TableUpload getTableUpload() {
		return tableUpload;
	}

	public void setTableUpload(TableUpload tableUpload) {
		this.tableUpload = tableUpload;
	}

	
	public int getNbrBordereaus() {
		return nbrBordereaus;
	}

	public void setNbrBordereaus(int nbrBordereaus) {
		this.nbrBordereaus = nbrBordereaus;
	}

	public int getNbrFormules() {
		return nbrFormules;
	}

	public void setNbrFormules(int nbrFormules) {
		this.nbrFormules = nbrFormules;
	}

	public String getOrdonnateur() {
		return ordonnateur;
	}

	public void setOrdonnateur(String ordonnateur) {
		this.ordonnateur = ordonnateur;
	}

	public String getDestinataire() {
		return destinataire;
	}

	public void setDestinataire(String destinataire) {
		this.destinataire = destinataire;
	}

	public LocalDateTime getDateTimeReception() {
		return dateTimeReception;
	}

	public void setDateTimeReception(LocalDateTime dateTimeReception) {
		this.dateTimeReception = dateTimeReception;
	}

	public LocalDate getDateReception() {
		return dateReception;
	}

	public void setDateReception(LocalDate dateReception) {
		this.dateReception = dateReception;
	}

	

	public LocalDate getDateValeur() {
		return dateValeur;
	}

	public void setDateValeur(LocalDate dateValeur) {
		this.dateValeur = dateValeur;
	}

	public BordereauInfo(int nbrBordereaus, int nbrFormules, String ordonnateur, String destinataire,
			LocalDate dateValeur, LocalDateTime dateTimeReception, LocalDate dateReception) {
		super();
		this.nbrBordereaus = nbrBordereaus;
		this.nbrFormules = nbrFormules;
		this.ordonnateur = ordonnateur;
		this.destinataire = destinataire;
		this.dateValeur = dateValeur;
		this.dateTimeReception = dateTimeReception;
		this.dateReception = dateReception;
		
	}

	public String getIdOrganisme() {
		return idOrganisme;
	}

	public void setIdOrganisme(String idOrganisme) {
		this.idOrganisme = idOrganisme;
	}

	public BordereauInfo(int nbrBordereaus, int nbrFormules, String ordonnateur, String destinataire,
			LocalDate dateValeur, LocalDateTime dateTimeReception, LocalDate dateReception, String idOrganisme) {
		super();
		this.nbrBordereaus = nbrBordereaus;
		this.nbrFormules = nbrFormules;
		this.ordonnateur = ordonnateur;
		this.destinataire = destinataire;
		this.dateValeur = dateValeur;
		this.dateTimeReception = dateTimeReception;
		this.dateReception = dateReception;
		this.idOrganisme = idOrganisme;
	}

	public BordereauInfo() {
		super();
		// TODO Auto-generated constructor stub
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

	public BordereauInfo(int nbrBordereaus, int nbrFormules, String ordonnateur, String destinataire,
			LocalDate dateValeur, LocalDateTime dateTimeReception, LocalDate dateReception, String idOrganisme,
			String typedeclaration, int sensflux, String monnaie, BigDecimal montantglobal, BigDecimal cours,
			BigDecimal contrevaleur) {
		super();
		this.nbrBordereaus = nbrBordereaus;
		this.nbrFormules = nbrFormules;
		this.ordonnateur = ordonnateur;
		this.destinataire = destinataire;
		this.dateValeur = dateValeur;
		this.dateTimeReception = dateTimeReception;
		this.dateReception = dateReception;
		this.idOrganisme = idOrganisme;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
	}

	public BordereauInfo(int nbrBordereaus, int nbrFormules, String ordonnateur, String destinataire,
			LocalDate dateValeur, LocalDateTime dateTimeReception, LocalDate dateReception, String idOrganisme,
			String typedeclaration, int sensflux, String monnaie, BigDecimal montantglobal, BigDecimal cours,
			BigDecimal contrevaleur, TableUpload tableUpload) {
		super();
		this.nbrBordereaus = nbrBordereaus;
		this.nbrFormules = nbrFormules;
		this.ordonnateur = ordonnateur;
		this.destinataire = destinataire;
		this.dateValeur = dateValeur;
		this.dateTimeReception = dateTimeReception;
		this.dateReception = dateReception;
		this.idOrganisme = idOrganisme;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
		this.tableUpload = tableUpload;
	}

	public BordereauInfo(LocalDate dateReception, String idOrganisme, String typedeclaration,
			int sensflux, String monnaie, BigDecimal montantglobal, BigDecimal cours, BigDecimal contrevaleur,
			TableUpload tableUpload) {
		super();
		
		this.dateReception = dateReception;
		this.idOrganisme = idOrganisme;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.cours = cours;
		this.contrevaleur = contrevaleur;
		this.tableUpload = tableUpload;
	}

	public BordereauInfo(LocalDate dateReception, TableUpload tableUpload) {
		super();
		this.dateReception = dateReception;
		this.tableUpload = tableUpload;
	}

	
}
