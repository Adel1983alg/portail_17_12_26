package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AgendaShowObject implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7996631990337723304L;
	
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
	
	private String image;
	private String color;
	private String etatUpload;
	
	private Long idTableUp;
	
	private String newFileName;
	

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

	public LocalDate getDateValeur() {
		return dateValeur;
	}

	public void setDateValeur(LocalDate dateValeur) {
		this.dateValeur = dateValeur;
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

	public String getIdOrganisme() {
		return idOrganisme;
	}

	public void setIdOrganisme(String idOrganisme) {
		this.idOrganisme = idOrganisme;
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

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public AgendaShowObject() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getEtatUpload() {
		return etatUpload;
	}

	public void setEtatUpload(String etatUpload) {
		this.etatUpload = etatUpload;
	}

	public AgendaShowObject(int nbrBordereaus, int nbrFormules, String ordonnateur, String destinataire,
			LocalDate dateValeur, LocalDateTime dateTimeReception, LocalDate dateReception, String idOrganisme,
			String typedeclaration, int sensflux, String monnaie, BigDecimal montantglobal, BigDecimal cours,
			BigDecimal contrevaleur, String image, String color, String etatUpload) {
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
		this.image = image;
		this.color = color;
		this.etatUpload = etatUpload;
	}

	public Long getIdTableUp() {
		return idTableUp;
	}

	public void setIdTableUp(Long idTableUp) {
		this.idTableUp = idTableUp;
	}

	public AgendaShowObject(int nbrBordereaus, int nbrFormules, String ordonnateur, String destinataire,
			LocalDate dateValeur, LocalDateTime dateTimeReception, LocalDate dateReception, String idOrganisme,
			String typedeclaration, int sensflux, String monnaie, BigDecimal montantglobal, BigDecimal cours,
			BigDecimal contrevaleur, String image, String color, String etatUpload, Long idTableUp) {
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
		this.image = image;
		this.color = color;
		this.etatUpload = etatUpload;
		this.idTableUp = idTableUp;
	}

	public String getNewFileName() {
		return newFileName;
	}

	public void setNewFileName(String newFileName) {
		this.newFileName = newFileName;
	}


}
