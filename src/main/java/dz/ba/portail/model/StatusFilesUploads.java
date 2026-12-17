package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;

public class StatusFilesUploads implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 3115229653202972737L;

	private Long statusFileId;
	
	private Long fileUploadedId;
	
	private String UploaddedBy;
	
	private String complementedBy;
	
	private String editedBy;
	
	private String validatedBy;
	
	private String rejectedBy;
	
	private LocalDate uploadedAtDateOf;
	
	private LocalDate complementedAtDateOf;
	
	private LocalDate editedAtDateOf;
	
	private LocalDate validatedAtDateOf;
	
	private LocalDate rejectedAtDateOf;

	public Long getStatusFileId() {
		return statusFileId;
	}

	public void setStatusFileId(Long statusFileId) {
		this.statusFileId = statusFileId;
	}

	public Long getFileUploadedId() {
		return fileUploadedId;
	}

	public void setFileUploadedId(Long fileUploadedId) {
		this.fileUploadedId = fileUploadedId;
	}

	public String getUploaddedBy() {
		return UploaddedBy;
	}

	public void setUploaddedBy(String uploaddedBy) {
		UploaddedBy = uploaddedBy;
	}

	public String getComplementedBy() {
		return complementedBy;
	}

	public void setComplementedBy(String complementedBy) {
		this.complementedBy = complementedBy;
	}

	public String getEditedBy() {
		return editedBy;
	}

	public void setEditedBy(String editedBy) {
		this.editedBy = editedBy;
	}

	public String getValidatedBy() {
		return validatedBy;
	}

	public void setValidatedBy(String validatedBy) {
		this.validatedBy = validatedBy;
	}

	public String getRejectedBy() {
		return rejectedBy;
	}

	public void setRejectedBy(String rejectedBy) {
		this.rejectedBy = rejectedBy;
	}

	public LocalDate getUploadedAtDateOf() {
		return uploadedAtDateOf;
	}

	public void setUploadedAtDateOf(LocalDate uploadedAtDateOf) {
		this.uploadedAtDateOf = uploadedAtDateOf;
	}

	public LocalDate getComplementedAtDateOf() {
		return complementedAtDateOf;
	}

	public void setComplementedAtDateOf(LocalDate complementedAtDateOf) {
		this.complementedAtDateOf = complementedAtDateOf;
	}

	public LocalDate getEditedAtDateOf() {
		return editedAtDateOf;
	}

	public void setEditedAtDateOf(LocalDate editedAtDateOf) {
		this.editedAtDateOf = editedAtDateOf;
	}

	public LocalDate getValidatedAtDateOf() {
		return validatedAtDateOf;
	}

	public void setValidatedAtDateOf(LocalDate validatedAtDateOf) {
		this.validatedAtDateOf = validatedAtDateOf;
	}

	public LocalDate getRejectedAtDateOf() {
		return rejectedAtDateOf;
	}

	public void setRejectedAtDateOf(LocalDate rejectedAtDateOf) {
		this.rejectedAtDateOf = rejectedAtDateOf;
	}

	public StatusFilesUploads() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
	
}
