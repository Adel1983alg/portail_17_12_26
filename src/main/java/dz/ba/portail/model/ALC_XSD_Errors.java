package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;


@Entity
public class ALC_XSD_Errors implements Serializable {

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "alc_errors_xsd_seq")
    @GenericGenerator(
        name = "alc_errors_xsd_seq",
        strategy = "native",
        parameters = {
            @Parameter(name = "sequence_name", value = "ALC_XSD_ERRORS_SEQ")
        }
    )
	private Long id;
	private Long numUpload;
	private Long idDeclaration;
	private String bank;
	private String username;
	private LocalDateTime timeUpload;
    
    private String filename;
	private String newFilename;
	private int envoi;
	private String description;
	
	@ElementCollection
    @CollectionTable(name = "alc_error_details", joinColumns = @JoinColumn(name = "alc_errors_id"))
    @Column(name = "error_message")
    private List<String> errors;
	
	private int NbrBeneficiaire; 

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getNumUpload() {
		return numUpload;
	}

	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}

	public Long getIdDeclaration() {
		return idDeclaration;
	}

	public void setIdDeclaration(Long idDeclaration) {
		this.idDeclaration = idDeclaration;
	}

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public LocalDateTime getTimeUpload() {
		return timeUpload;
	}

	public void setTimeUpload(LocalDateTime timeUpload) {
		this.timeUpload = timeUpload;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getNewFilename() {
		return newFilename;
	}

	public void setNewFilename(String newFilename) {
		this.newFilename = newFilename;
	}

	public int getEnvoi() {
		return envoi;
	}

	public void setEnvoi(int envoi) {
		this.envoi = envoi;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<String> getErrors() {
		return errors;
	}

	public void setErrors(List<String> errors) {
		this.errors = errors;
	}

	public int getNbrBeneficiaire() {
		return NbrBeneficiaire;
	}

	public void setNbrBeneficiaire(int nbrBeneficiaire) {
		NbrBeneficiaire = nbrBeneficiaire;
	}
	
	
}
