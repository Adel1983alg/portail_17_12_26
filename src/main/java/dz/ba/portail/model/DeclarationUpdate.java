package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
public class DeclarationUpdate implements Serializable{
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "declarationUpdate_seq")
    @GenericGenerator(
        name = "declarationUpdate_seq",
        strategy = "native",
        parameters = {
            @Parameter(name = "sequence_name", value = "DeclarationUpdate_SEQ")
        }
    )
	//@XmlTransient
    private Long id;
    private Long declarationId;
    private LocalDate dateUpdate;
    private LocalDateTime dateTimeUpdate;
    private String username;
    @Lob
    private String diffDescription; // JSON or text diff
    
    private Long numUpload;
    private String codeBank;
    private String fileName;
    private String newFileName;
    private String pdfFileName;
    private String status;
    private String comments;
    private Long idBenef;           // toujours DB (clé primaire Beneficiaire)
    private String ninBeneficiaire; // snapshot au moment de l’update
    private String numeroPassport;  // snapshot au moment de l’update
    private String organisme;

    
	public Long getDeclarationId() {
		return declarationId;
	}
	public void setDeclarationId(Long declarationId) {
		this.declarationId = declarationId;
	}
	public LocalDate getDateUpdate() {
		return dateUpdate;
	}
	public void setDateUpdate(LocalDate dateUpdate) {
		this.dateUpdate = dateUpdate;
	}
	public LocalDateTime getDateTimeUpdate() {
		return dateTimeUpdate;
	}
	public void setDateTimeUpdate(LocalDateTime dateTimeUpdate) {
		this.dateTimeUpdate = dateTimeUpdate;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getDiffDescription() {
		return diffDescription;
	}
	public void setDiffDescription(String diffDescription) {
		this.diffDescription = diffDescription;
	}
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
	public String getCodeBank() {
		return codeBank;
	}
	public void setCodeBank(String codeBank) {
		this.codeBank = codeBank;
	}
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public String getNewFileName() {
		return newFileName;
	}
	public void setNewFileName(String newFileName) {
		this.newFileName = newFileName;
	}
	public String getPdfFileName() {
		return pdfFileName;
	}
	public void setPdfFileName(String pdfFileName) {
		this.pdfFileName = pdfFileName;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	public Long getIdBenef() {
		return idBenef;
	}
	public void setIdBenef(Long idBenef) {
		this.idBenef = idBenef;
	}
	public String getNinBeneficiaire() {
		return ninBeneficiaire;
	}
	public void setNinBeneficiaire(String ninBeneficiaire) {
		this.ninBeneficiaire = ninBeneficiaire;
	}
	public String getNumeroPassport() {
		return numeroPassport;
	}
	public void setNumeroPassport(String numeroPassport) {
		this.numeroPassport = numeroPassport;
	}
	
	public String getOrganisme() {
		return organisme;
	}
	public void setOrganisme(String organisme) {
		this.organisme = organisme;
	}
}

