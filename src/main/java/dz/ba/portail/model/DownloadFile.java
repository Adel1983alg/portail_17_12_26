package dz.ba.portail.model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class DownloadFile implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 71864655713507096L;
	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long idFileDownload;
	
	private String nameFileDownload;
	
	private String labelFileDownload;
	
	private String typeFileDownload;
	
	private String pathFileDownload;
	
	private String descriptionFileDownload;
	
	@ManyToMany(mappedBy = "downloadFile")
	private Set<Organisme> setOrganisme;
			
	@Enumerated(EnumType.STRING)
	private Status statusFileDownload;

	@JoinColumn(name = "code_Nature_Document", referencedColumnName = "codeNatureDocument")
    @ManyToOne
    @OrderBy("codeNatureDocument ASC")
    private Nature_Document natureDocument;
	
	// --- AJOUTE LA MÉTHODE ICI ---
    public String getTypeIcon() {
        if (this.typeFileDownload == null) {
            return "file";
        }
        String t = this.typeFileDownload.toLowerCase();
        if (t.contains("spreadsheetml") || t.contains("ms-excel")) return "xlsx";
        if (t.contains("pdf"))  return "pdf";
        if (t.contains("xml"))  return "xml";
        if (t.contains("csv"))  return "csv";
        
        return "file";
    }
	
	public Long getIdFileDownload() {
		return idFileDownload;
	}

	public void setIdFileDownload(Long idFileDownload) {
		this.idFileDownload = idFileDownload;
	}

	public String getNameFileDownload() {
		return nameFileDownload;
	}

	public void setNameFileDownload(String nameFileDownload) {
		this.nameFileDownload = nameFileDownload;
	}

	public String getLabelFileDownload() {
		return labelFileDownload;
	}

	public void setLabelFileDownload(String labelFileDownload) {
		this.labelFileDownload = labelFileDownload;
	}

	public String getTypeFileDownload() {
		return typeFileDownload;
	}

	public void setTypeFileDownload(String typeFileDownload) {
		this.typeFileDownload = typeFileDownload;
	}

	public String getPathFileDownload() {
		return pathFileDownload;
	}

	public void setPathFileDownload(String pathFileDownload) {
		this.pathFileDownload = pathFileDownload;
	}

	public String getDescriptionFileDownload() {
		return descriptionFileDownload;
	}

	public void setDescriptionFileDownload(String descriptionFileDownload) {
		this.descriptionFileDownload = descriptionFileDownload;
	}

	public Set<Organisme> getSetOrganisme() {
		return setOrganisme;
	}

	public void setSetOrganisme(Set<Organisme> setOrganisme) {
		this.setOrganisme = setOrganisme;
	}

	public Status getStatusFileDownload() {
		return statusFileDownload;
	}

	public void setStatusFileDownload(Status statusFileDownload) {
		this.statusFileDownload = statusFileDownload;
	}

	
	
	public DownloadFile(String nameFileDownload, String labelFileDownload, String typeFileDownload,
			String pathFileDownload, String descriptionFileDownload, Set<Organisme> setOrganisme,
			Status statusFileDownload) {
		super();
		this.nameFileDownload = nameFileDownload;
		this.labelFileDownload = labelFileDownload;
		this.typeFileDownload = typeFileDownload;
		this.pathFileDownload = pathFileDownload;
		this.descriptionFileDownload = descriptionFileDownload;
		this.setOrganisme = setOrganisme;
		this.statusFileDownload = statusFileDownload;
	}

	public DownloadFile() {
		super();
		// TODO Auto-generated constructor stub
	}
	


	
	
	

	public DownloadFile(Nature_Document natureDocument, String nameFileDownload, String labelFileDownload,
			String typeFileDownload, String pathFileDownload, String descriptionFileDownload) {
		super();
		this.natureDocument = natureDocument;
		this.nameFileDownload = nameFileDownload;
		this.labelFileDownload = labelFileDownload;
		this.typeFileDownload = typeFileDownload;
		this.pathFileDownload = pathFileDownload;
		this.descriptionFileDownload = descriptionFileDownload;
	}

	public Nature_Document getNatureDocument() {
		return natureDocument;
	}

	public void setNatureDocument(Nature_Document natureDocument) {
		this.natureDocument = natureDocument;
	}

}
