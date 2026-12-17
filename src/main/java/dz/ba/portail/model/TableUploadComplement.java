package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.MapsId;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class TableUploadComplement implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7472213880546924904L;

	@Column(name="NUM_UPLOAD")
private Long numUpload;
	
	
	//private TableUpload tableUp;

	
	
//private List<BordereauComplement> bordereau=new ArrayList<>();
	private Set<BordereauComplement> bordereau=new HashSet<>();
	private String filename;
	
	private String description;
	private String filetype;
	
	@Column(name="DATE_UPLOAD")
	private LocalDate dateUpload;
	
	//@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "Time_Upload")
	private LocalDateTime timeUpload;
	private String username;
	
	private String newFilename;
	private String etatUpload;
	private String color;
    private String orgOrdonnateur;
    private String orgDestinataire;
    private LocalDateTime beginAt;
    private LocalDateTime endsAt;
    private String image;
    private String validatedBy;
    
    private String editedBy;
    
	
    private int envoi;
	

    @Id
	public Long getNumUpload() {
		return numUpload;
	}


	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}


	


	public String getFilename() {
		return filename;
	}


	public void setFilename(String filename) {
		this.filename = filename;
	}


	public String getDescription() {
		return description;
	}


	public void setDescription(String description) {
		this.description = description;
	}


	public String getFiletype() {
		return filetype;
	}


	public void setFiletype(String filetype) {
		this.filetype = filetype;
	}


	
	


	public String getUsername() {
		return username;
	}


	public void setUsername(String username) {
		this.username = username;
	}


	


	


	


	


	public TableUploadComplement() {
		super();
		// TODO Auto-generated constructor stub
	}


	public TableUploadComplement(Long numUpload, String filename, String description, String filetype, String username) {
		super();
		this.numUpload = numUpload;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.username = username;
	}


	public TableUploadComplement(String filename, String description, String filetype, String username) {
		super();
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.username = username;
	}


	

	public TableUploadComplement(Set<BordereauComplement> bordereau, String filename, String description,
			String filetype, LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename,
			String etatUpload, String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt,
			LocalDateTime endsAt) {
		super();
		this.bordereau = bordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
		this.newFilename = newFilename;
		this.etatUpload = etatUpload;
		this.color = color;
		this.orgOrdonnateur = orgOrdonnateur;
		this.orgDestinataire = orgDestinataire;
		this.beginAt = beginAt;
		this.endsAt = endsAt;
	}


	public TableUploadComplement(String filename, String description, String filetype, LocalDate dateUpload,
			LocalDateTime timeUpload, String username, String newFilename, String etatUpload, String color,
			String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt) {
		super();
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
		this.newFilename = newFilename;
		this.etatUpload = etatUpload;
		this.color = color;
		this.orgOrdonnateur = orgOrdonnateur;
		this.orgDestinataire = orgDestinataire;
		this.beginAt = beginAt;
		this.endsAt = endsAt;
	}


	
	public TableUploadComplement(Set<BordereauComplement> bordereau, String filename, String description,
			String filetype, LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename,
			String etatUpload, String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt,
			LocalDateTime endsAt, String image) {
		super();
		this.bordereau = bordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
		this.newFilename = newFilename;
		this.etatUpload = etatUpload;
		this.color = color;
		this.orgOrdonnateur = orgOrdonnateur;
		this.orgDestinataire = orgDestinataire;
		this.beginAt = beginAt;
		this.endsAt = endsAt;
		this.image = image;
	}


	public LocalDate getDateUpload() {
		return dateUpload;
	}


	public void setDateUpload(LocalDate dateUpload) {
		this.dateUpload = dateUpload;
	}


	

	@OneToMany(mappedBy = "tableUploadC",orphanRemoval = true,fetch = FetchType.EAGER,cascade = CascadeType.ALL)
	public Set<BordereauComplement> getBordereau() {
		return bordereau;
	}


	public void setBordereau(Set<BordereauComplement> bordereau) {
		this.bordereau = bordereau;
	}


	public TableUploadComplement(Long numUpload, Set<BordereauComplement> bordereau, String filename,
			String description, String filetype, LocalDate dateUpload, LocalDateTime timeUpload, String username) {
		super();
		this.numUpload = numUpload;
		this.bordereau = bordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
	}


	public TableUploadComplement(Set<BordereauComplement> bordereau, String filename, String description,
			String filetype, LocalDate dateUpload, LocalDateTime timeUpload, String username) {
		super();
		this.bordereau = bordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
	}


	public String getNewFilename() {
		return newFilename;
	}


	public void setNewFilename(String newFilename) {
		this.newFilename = newFilename;
	}


	public String getEtatUpload() {
		return etatUpload;
	}


	public void setEtatUpload(String etatUpload) {
		this.etatUpload = etatUpload;
	}


	public String getColor() {
		return color;
	}


	public void setColor(String color) {
		this.color = color;
	}


	public String getOrgOrdonnateur() {
		return orgOrdonnateur;
	}


	public void setOrgOrdonnateur(String orgOrdonnateur) {
		this.orgOrdonnateur = orgOrdonnateur;
	}


	public String getOrgDestinataire() {
		return orgDestinataire;
	}


	public void setOrgDestinataire(String orgDestinataire) {
		this.orgDestinataire = orgDestinataire;
	}


	public LocalDateTime getBeginAt() {
		return beginAt;
	}


	public void setBeginAt(LocalDateTime beginAt) {
		this.beginAt = beginAt;
	}


	public LocalDateTime getEndsAt() {
		return endsAt;
	}


	public void setEndsAt(LocalDateTime endsAt) {
		this.endsAt = endsAt;
	}


	public String getImage() {
		return image;
	}


	public void setImage(String image) {
		this.image = image;
	}


	public String getValidatedBy() {
		return validatedBy;
	}


	public void setValidatedBy(String validatedBy) {
		this.validatedBy = validatedBy;
	}




	public String getEditedBy() {
		return editedBy;
	}


	public void setEditedBy(String editedBy) {
		this.editedBy = editedBy;
	}


	public TableUploadComplement(Long numUpload, Set<BordereauComplement> bordereau, String filename,
			String description, String filetype, LocalDate dateUpload, LocalDateTime timeUpload, String username,
			String newFilename, String etatUpload, String color, String orgOrdonnateur, String orgDestinataire,
			LocalDateTime beginAt, LocalDateTime endsAt, String image, String validatedBy, 
			String editedBy) {
		super();
		this.numUpload = numUpload;
		this.bordereau = bordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
		this.newFilename = newFilename;
		this.etatUpload = etatUpload;
		this.color = color;
		this.orgOrdonnateur = orgOrdonnateur;
		this.orgDestinataire = orgDestinataire;
		this.beginAt = beginAt;
		this.endsAt = endsAt;
		this.image = image;
		this.validatedBy = validatedBy;
		
		this.editedBy = editedBy;
	}


	

	


	


	public LocalDateTime getTimeUpload() {
		return timeUpload;
	}


	public void setTimeUpload(LocalDateTime timeUpload) {
		this.timeUpload = timeUpload;
	}


	public TableUploadComplement(Long numUpload, Set<BordereauComplement> bordereau, String filename, String description,
			String filetype, LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename,
			String etatUpload, String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt,
			LocalDateTime endsAt, String image, String validatedBy, String editedBy, int envoi) {
		super();
		this.numUpload = numUpload;
		this.bordereau = bordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
		this.newFilename = newFilename;
		this.etatUpload = etatUpload;
		this.color = color;
		this.orgOrdonnateur = orgOrdonnateur;
		this.orgDestinataire = orgDestinataire;
		this.beginAt = beginAt;
		this.endsAt = endsAt;
		this.image = image;
		this.validatedBy = validatedBy;
		this.editedBy = editedBy;
		this.envoi = envoi;
	}


	public int getEnvoi() {
		return envoi;
	}


	public void setEnvoi(int envoi) {
		this.envoi = envoi;
	}

	/*
	 * @OneToOne
	 * 
	 * @MapsId public TableUpload getTableUp() { return tableUp; }
	 * 
	 * 
	 * public void setTableUp(TableUpload tableUp) { this.tableUp = tableUp; }
	 */

	

	

	
	
	
}
