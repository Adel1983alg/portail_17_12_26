package dz.ba.portail.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
@Entity
public class Nature_Document implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7731744437687667862L;
	
	@Id
	//@Column(name="code_nature")
	private String codeNatureDocument;
	
	private String libNatureDocument;
	
	private String classNatureDocument;
	
	private String iconNatureDocument;
	
	@OneToMany(mappedBy = "natureDocument")
    private Set<Files> setFiles=new HashSet<Files>();

    private String descriptionNatureDocument;
    private String abreviation;
    
    @OneToMany(mappedBy = "natureDocument")
    //@OrderBy("codeNatureDocument ASC")
    private Set<DownloadFile> setDownFiles=new HashSet<DownloadFile>();
    
	public String getCodeNatureDocument() {
		return codeNatureDocument;
	}

	public void setCodeNatureDocument(String codeNatureDocument) {
		this.codeNatureDocument = codeNatureDocument;
	}

	public String getLibNatureDocument() {
		return libNatureDocument;
	}

	public void setLibNatureDocument(String libNatureDocument) {
		this.libNatureDocument = libNatureDocument;
	}

	public String getClassNatureDocument() {
		return classNatureDocument;
	}

	public void setClassNatureDocument(String classNatureDocument) {
		this.classNatureDocument = classNatureDocument;
	}

	public String getIconNatureDocument() {
		return iconNatureDocument;
	}

	public void setIconNatureDocument(String iconNatureDocument) {
		this.iconNatureDocument = iconNatureDocument;
	}

	
	public Nature_Document() {
		super();
		// TODO Auto-generated constructor stub
	}

	

	public String getDescriptionNatureDocument() {
		return descriptionNatureDocument;
	}

	public void setDescriptionNatureDocument(String descriptionNatureDocument) {
		this.descriptionNatureDocument = descriptionNatureDocument;
	}

	public Set<Files> getSetFiles() {
		return setFiles;
	}

	public void setSetFiles(Set<Files> setFiles) {
		this.setFiles = setFiles;
	}

	

	public String getAbreviation() {
		return abreviation;
	}

	public void setAbreviation(String abreviation) {
		this.abreviation = abreviation;
	}

	public Nature_Document(String codeNatureDocument, String libNatureDocument, String classNatureDocument,
			String iconNatureDocument, Set<Files> setFiles, String descriptionNatureDocument, String abreviation) {
		super();
		this.codeNatureDocument = codeNatureDocument;
		this.libNatureDocument = libNatureDocument;
		this.classNatureDocument = classNatureDocument;
		this.iconNatureDocument = iconNatureDocument;
		this.setFiles = setFiles;
		this.descriptionNatureDocument = descriptionNatureDocument;
		this.abreviation = abreviation;
	}

	public Nature_Document(String libNatureDocument) {
		super();
		this.libNatureDocument = libNatureDocument;
	}

	

	

}
