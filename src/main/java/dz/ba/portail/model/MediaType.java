package dz.ba.portail.model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity
public class MediaType implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -3305335797256879110L;

	@Id
	private String mediaType;
	
	private String mediaTypeLabel;
	
	private String extention;
	
	@Enumerated(EnumType.STRING)
	private Status status;
	
	@OneToMany(mappedBy = "mediaTypeFile")
    private Set<Files> setFiles=new HashSet<Files>();

	public String getMediaType() {
		return mediaType;
	}

	public void setMediaType(String mediaType) {
		this.mediaType = mediaType;
	}

	public String getMediaTypeLabel() {
		return mediaTypeLabel;
	}

	public void setMediaTypeLabel(String mediaTypeLabel) {
		this.mediaTypeLabel = mediaTypeLabel;
	}

	public String getExtention() {
		return extention;
	}

	public void setExtention(String extention) {
		this.extention = extention;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public Set<Files> getSetFiles() {
		return setFiles;
	}

	public void setSetFiles(Set<Files> setFiles) {
		this.setFiles = setFiles;
	}
	
	
}
