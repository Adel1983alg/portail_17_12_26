package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class BeneficiaireUpdateStatus implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -231462084538030665L;

	@Id
	private Long id;
	
	private String benefStatus;
	
	private LocalDateTime dateSynchro;
	
	private LocalDateTime dateOctroi;
	
	private LocalDateTime dateRemboursement;
	
	private String description;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getBenefStatus() {
		return benefStatus;
	}

	public void setBenefStatus(String benefStatus) {
		this.benefStatus = benefStatus;
	}



	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDateTime getDateSynchro() {
		return dateSynchro;
	}

	public void setDateSynchro(LocalDateTime dateSynchro) {
		this.dateSynchro = dateSynchro;
	}

	public LocalDateTime getDateOctroi() {
		return dateOctroi;
	}

	public void setDateOctroi(LocalDateTime dateOctroi) {
		this.dateOctroi = dateOctroi;
	}

	public LocalDateTime getDateRemboursement() {
		return dateRemboursement;
	}

	public void setDateRemboursement(LocalDateTime dateRemboursement) {
		this.dateRemboursement = dateRemboursement;
	}
	
	
}
