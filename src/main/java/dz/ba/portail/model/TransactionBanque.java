package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Future;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class TransactionBanque implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1115051274472494231L;
	
	@Id
	  
	  @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	  
	  @GenericGenerator(name = "native", strategy = "native")
	private Long idTransactionBanque;
	
	
	@ManyToOne
	@JoinColumn(name = "idorganisme", referencedColumnName = "code_Num")
	private Organisme organisme;
	
	@ManyToOne
	@JoinColumn(name = "idorganisme_source", referencedColumnName = "code_Num")
	private Organisme organismeSource;
	
	
	@ManyToOne
	@JoinColumn(name = "code", referencedColumnName = "code")
	private Monnaie monnaie;
	
	
	@Enumerated(EnumType.STRING)
	private TypeTransaction typeTransaction;
	
	//@Future
	private LocalDate dateValeur;
	
	private LocalDate dateSys;
	
	private LocalDateTime dateSysTime;
	
	private String createdBy;
	
	
	@Enumerated(EnumType.STRING)
	private Status status;

	
	private BigDecimal montant;
	
	public Long getIdTransactionBanque() {
		return idTransactionBanque;
	}

	public void setIdTransactionBanque(Long idTransactionBanque) {
		this.idTransactionBanque = idTransactionBanque;
	}

	public Organisme getOrganisme() {
		return organisme;
	}

	public void setOrganisme(Organisme organisme) {
		this.organisme = organisme;
	}

	public Monnaie getMonnaie() {
		return monnaie;
	}

	public void setMonnaie(Monnaie monnaie) {
		this.monnaie = monnaie;
	}

	
	public TypeTransaction getTypeTransaction() {
		return typeTransaction;
	}

	public void setTypeTransaction(TypeTransaction typeTransaction) {
		this.typeTransaction = typeTransaction;
	}

	public LocalDate getDateValeur() {
		return dateValeur;
	}

	public void setDateValeur(LocalDate dateValeur) {
		this.dateValeur = dateValeur;
	}

	

	public TransactionBanque() {
		super();
		// TODO Auto-generated constructor stub
	}




	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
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

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public TransactionBanque(Organisme organisme, Monnaie monnaie, TypeTransaction typeTransaction,
			LocalDate dateValeur, LocalDate dateSys, LocalDateTime dateSysTime, String createdBy, Status status) {
		super();
		this.organisme = organisme;
		this.monnaie = monnaie;
		this.typeTransaction = typeTransaction;
		this.dateValeur = dateValeur;
		this.dateSys = dateSys;
		this.dateSysTime = dateSysTime;
		this.createdBy = createdBy;
		this.status = status;
	}

	@Override
	public String toString() {
		return "TransactionBanque [idTransactionBanque=" + idTransactionBanque + ", organisme=" + organisme
				+ ", monnaie=" + monnaie + ", typeTransaction=" + typeTransaction + ", dateValeur=" + dateValeur
				+ ", dateSys=" + dateSys + ", dateSysTime=" + dateSysTime + ", createdBy=" + createdBy + ", status="
				+ status + "]";
	}

	public Organisme getOrganismeSource() {
		return organismeSource;
	}

	public void setOrganismeSource(Organisme organismeSource) {
		this.organismeSource = organismeSource;
	}

	
	

	public BigDecimal getMontant() {
		return montant;
	}

	public void setMontant(BigDecimal montant) {
		this.montant = montant;
	}

	@Override
	public int hashCode() {
		return Objects.hash(createdBy, dateSys, dateValeur, monnaie, montant, organisme, organismeSource, status,
				typeTransaction);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TransactionBanque other = (TransactionBanque) obj;
		return Objects.equals(createdBy, other.createdBy) && Objects.equals(dateSys, other.dateSys)
				&& Objects.equals(dateValeur, other.dateValeur) && Objects.equals(monnaie, other.monnaie)
				&& Objects.equals(montant, other.montant) && Objects.equals(organisme, other.organisme)
				&& Objects.equals(organismeSource, other.organismeSource) && status == other.status
				&& typeTransaction == other.typeTransaction;
	}

	public TransactionBanque(Organisme organisme, Organisme organismeSource, Monnaie monnaie,
			TypeTransaction typeTransaction, @Future LocalDate dateValeur, LocalDate dateSys, LocalDateTime dateSysTime,
			String createdBy, Status status, BigDecimal montant) {
		super();
		this.organisme = organisme;
		this.organismeSource = organismeSource;
		this.monnaie = monnaie;
		this.typeTransaction = typeTransaction;
		this.dateValeur = dateValeur;
		this.dateSys = dateSys;
		this.dateSysTime = dateSysTime;
		this.createdBy = createdBy;
		this.status = status;
		this.montant = montant;
	}

	public TransactionBanque(Organisme organisme, Organisme organismeSource, Monnaie monnaie,
			TypeTransaction typeTransaction, @Future LocalDate dateValeur, LocalDate dateSys, String createdBy,
			Status status, BigDecimal montant) {
		super();
		this.organisme = organisme;
		this.organismeSource = organismeSource;
		this.monnaie = monnaie;
		this.typeTransaction = typeTransaction;
		this.dateValeur = dateValeur;
		this.dateSys = dateSys;
		this.createdBy = createdBy;
		this.status = status;
		this.montant = montant;
	}

	
	

}
