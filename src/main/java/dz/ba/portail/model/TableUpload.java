package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import javax.persistence.*;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.LazyCollection;
import org.hibernate.annotations.LazyCollectionOption;
//import java.util.Date;


/**
 * The persistent class for the TABLE_UPLOADS database table.
 * 
 */
@Entity
@Table(name="TABLE_UPLOADS")

public class TableUpload implements Serializable {
	private static final long serialVersionUID = 1L;

	
	

	
	@Column(name="NUM_UPLOAD")
	private Long numUpload;

	
	//private TableUploadComplement tabC;
	
	private Collection<Bordereau> bordereau;
	
	private Collection<BordereauInfo> bordInfo;
	private String filename;
	private String description;
	private String filetype;
	
	//@Temporal(TemporalType.DATE)
	//@Column(name="DATE_UPLOAD")
	private LocalDate dateUpload;
	
	//@Temporal(TemporalType.TIMESTAMP)
	//@Column(name = "Time_Upload")
	private LocalDateTime timeUpload;
	

	private String username;
	
	private String newFilename;
	private String etatUpload;
	private String color;
    private String orgOrdonnateur;
    private String orgDestinataire;
    private String bank;
    private LocalDateTime beginAt;
    private LocalDateTime endsAt;
    private String image;
    private String validatedBy;
    
    private String editedBy;
    
    private Long elapsedSecond;
    private Long elapsedMillS;
    
    
    
    private int envoi;
	
    private LocalDate dateValidate;
    private LocalDate dateReject;
    
    private String serviceError;
    private String serviceErrorDescription;
    
    
	public TableUpload() {
	}

	
	
	
	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	public Long getNumUpload() {
		return numUpload;
	}

	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}

	

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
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
	
	public TableUpload description(String description) {
		this.description=description;
		return this;
	}
	
	public TableUpload filetype(String filetype) {
		this.filetype=filetype;
		return this;
	}
	
	public TableUpload filename(String filename) {
		this.filename=filename;
		return this;
	}
	
	
	public TableUpload username(String username) {
		this.username=username;
		return this;
	}

	public LocalDate getDateUpload() {
		return dateUpload;
	}

	public void setDateUpload(LocalDate dateUpload) {
		this.dateUpload = dateUpload;
	}

	


	//@OneToMany(mappedBy = "tableUpload",orphanRemoval = true,fetch = FetchType.EAGER,cascade = CascadeType.ALL)
	@OneToMany(mappedBy = "tableUpload",orphanRemoval = true,cascade = CascadeType.ALL)//  removed 9/8/22  ,fetch = FetchType.EAGER,)
	@LazyCollection(LazyCollectionOption.TRUE)
	public Collection<Bordereau> getBordereau() {
		return bordereau;
	}


	@OneToMany(mappedBy = "tableUpload",orphanRemoval = true,cascade = CascadeType.ALL)
	@LazyCollection(LazyCollectionOption.TRUE)    // 9/8/22  FALSE)
	public Collection<BordereauInfo> getBordInfo() {
		return bordInfo;
	}



	public void setBordInfo(Collection<BordereauInfo> bordInfo) {
		this.bordInfo = bordInfo;
	}



	public void setBordereau(Collection<Bordereau> bordereau) {
		this.bordereau = bordereau;
	}
	
	



	public TableUpload(List<Bordereau> liBordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username) {
		super();
		this.bordereau = liBordereau;
		this.filename = filename;
		this.description = description;
		this.filetype = filetype;
		this.dateUpload = dateUpload;
		this.timeUpload = timeUpload;
		this.username = username;
	}
	
	



	public TableUpload(List<Bordereau> bordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename, String etatUpload,
			String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt) {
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
		this.orgOrdonnateur = orgOrdonnateur;
		this.orgDestinataire = orgDestinataire;
		this.beginAt = beginAt;
		this.endsAt = endsAt;
	}



	public TableUpload(List<Bordereau> bordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename, String etatUpload,
			String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt) {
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



	public TableUpload(List<Bordereau> bordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename, String etatUpload,
			String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt,
			String image) {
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



	@Override
	public int hashCode() {
		return Objects.hash(numUpload);
	}



	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!(obj instanceof TableUpload))
			return false;
		TableUpload other = (TableUpload) obj;
		return numUpload == other.numUpload;
	}



	public TableUpload(Long numUpload, String filename, String filetype) {
		super();
		this.numUpload = numUpload;
		this.filename = filename;
		this.filetype = filetype;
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



	public TableUpload(List<Bordereau> bordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename, String etatUpload,
			String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt,
			String image, String validatedBy, String editedBy) {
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
		this.validatedBy = validatedBy;
		
		this.editedBy = editedBy;
	}



	public Long getElapsedSecond() {
		return elapsedSecond;
	}



	public void setElapsedSecond(Long elapsedSecond) {
		this.elapsedSecond = elapsedSecond;
	}



	public Long getElapsedMillS() {
		return elapsedMillS;
	}



	public void setElapsedMillS(Long elapsedMillS) {
		this.elapsedMillS = elapsedMillS;
	}



	public TableUpload(List<Bordereau> bordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename, String etatUpload,
			String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt,
			String image, String validatedBy,  String editedBy, Long elapsedSecond,
			Long elapsedMillS) {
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
		this.validatedBy = validatedBy;
		
		this.editedBy = editedBy;
		this.elapsedSecond = elapsedSecond;
		this.elapsedMillS = elapsedMillS;
	}



	public LocalDateTime getTimeUpload() {
		return timeUpload;
	}



	public void setTimeUpload(LocalDateTime timeUpload) {
		this.timeUpload = timeUpload;
	}


	


	



	public TableUpload(List<Bordereau> bordereau, String filename, String description, String filetype,
			LocalDate dateUpload, LocalDateTime timeUpload, String username, String newFilename, String etatUpload,
			String color, String orgOrdonnateur, String orgDestinataire, LocalDateTime beginAt, LocalDateTime endsAt,
			String image, String validatedBy, String editedBy, Long elapsedSecond, Long elapsedMillS,
			int envoi) {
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
		this.validatedBy = validatedBy;
		this.editedBy = editedBy;
		this.elapsedSecond = elapsedSecond;
		this.elapsedMillS = elapsedMillS;
		
		this.envoi = envoi;
	}



	public int getEnvoi() {
		return envoi;
	}



	public void setEnvoi(int envoi) {
		this.envoi = envoi;
	}



	public boolean isQualified(TableUpload item, Set<Direction> setDirection) {
		// TODO Auto-generated method stub
	return	setDirection.stream().anyMatch(dir->dir.getIddirection().equalsIgnoreCase(item.getOrgOrdonnateur()));
		
		
	}



	public LocalDate getDateValidate() {
		return dateValidate;
	}



	public void setDateValidate(LocalDate dateValidate) {
		this.dateValidate = dateValidate;
	}



	public LocalDate getDateReject() {
		return dateReject;
	}



	public void setDateReject(LocalDate dateReject) {
		this.dateReject = dateReject;
	}





	public String getBank() {
		return bank;
	}





	public void setBank(String bank) {
		this.bank = bank;
	}





	public String getServiceError() {
		return serviceError;
	}





	public void setServiceError(String serviceError) {
		this.serviceError = serviceError;
	}





	public String getServiceErrorDescription() {
		return serviceErrorDescription;
	}





	public void setServiceErrorDescription(String serviceErrorDescription) {
		this.serviceErrorDescription = serviceErrorDescription;
	}


	/*
	 * @OneToOne(mappedBy = "tableUp",cascade = CascadeType.ALL) public
	 * TableUploadComplement getTabC() { return tabC; }
	 * 
	 * 
	 * 
	 * public void setTabC(TableUploadComplement tabC) { this.tabC = tabC; }
	 */



	
	
	
	

}