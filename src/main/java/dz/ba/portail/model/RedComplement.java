package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;


@Entity
public class RedComplement implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 4829392879363246892L;

	@Id
	private String idred;
    private String typedeclaration;
    
	//@XmlElement(name = "SENS_FLUX")
	private int sensflux;
    	
	//@XmlElement(name = "BANQUE")
	private String banque;
		
	//@XmlElement(name = "MONNAIE", required = true)
	private String monnaie;
		
	//@XmlElement(name = "MONTANT_GLOBAL")
	private BigDecimal montantglobal;
		
	//@XmlElement(name = "DATE_VALEUR", required = true)
	private LocalDate datevaleur;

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

	public LocalDate getDatevaleur() {
		return datevaleur;
	}

	public void setDatevaleur(LocalDate datevaleur) {
		this.datevaleur = datevaleur;
	}

	public RedComplement() {
		super();
		// TODO Auto-generated constructor stub
	}

	public RedComplement(String typedeclaration, int sensflux, String banque, String monnaie, BigDecimal montantglobal,
			LocalDate datevaleur) {
		super();
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.banque = banque;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.datevaleur = datevaleur;
	}

	public String getIdred() {
		return idred;
	}

	public void setIdred(String idred) {
		this.idred = idred;
	}

	public RedComplement(String idred, String typedeclaration, int sensflux, String banque, String monnaie,
			BigDecimal montantglobal, LocalDate datevaleur) {
		super();
		this.idred = idred;
		this.typedeclaration = typedeclaration;
		this.sensflux = sensflux;
		this.banque = banque;
		this.monnaie = monnaie;
		this.montantglobal = montantglobal;
		this.datevaleur = datevaleur;
	}

	
}
