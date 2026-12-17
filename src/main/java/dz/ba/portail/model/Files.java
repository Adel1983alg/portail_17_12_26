package dz.ba.portail.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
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
import javax.validation.constraints.Email;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class Files implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    //@Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 45)
    @Column(name = "idfiles")
    private Integer idfiles;
    
    //@Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 150)
    @Column(name = "filesname")
    private String filesname;
    
    //@Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 45)
    @Column(name = "filestype")
    private String filestype;
    
       
    @JoinColumn(name = "id_direction", referencedColumnName = "iddirection")
    @ManyToOne(optional = true)
    private Direction idDirection;
    
    //@JoinColumn(name = "code_natureDocument", referencedColumnName = "codeNatureDocument")
    //@ManyToOne
    //private Nature_Document idNatureDocument;

    private String dtdName_schemaName;
    private String dtdPath_schemaPath;
    
    private String mediaType;
    
    @Enumerated(EnumType.STRING)
    private Status status;
    
    private String controleType;
    
    @JoinColumn(name = "id_echeancier", referencedColumnName = "idecheancier")
    @ManyToOne
    private Echeancier idEcheancier;
    
    
    @JoinColumn(name = "code_Nature_Document", referencedColumnName = "codeNatureDocument")
    @ManyToOne
    private Nature_Document natureDocument;
    
    @JoinColumn(name = "MEDIA_DOCUMENT", referencedColumnName = "mediaType")
    @ManyToOne
    private MediaType mediaTypeFile;
    
    @ManyToMany(mappedBy = "setFiles")
	//@JoinColumn(name = "idUser")
	private Set<User>  setUser=new HashSet<User>();
    
    @ManyToMany(mappedBy = "setFilesOrg")
	//@JoinColumn(name = "idUser")
	private Set<Organisme>  setOrganisme=new HashSet<Organisme>();
    
    @ManyToMany(mappedBy = "setFiles")
    private Set<Mail_Bean> setEmail=new HashSet<Mail_Bean>();
    
    private String defProvNone;
    private String codeFile;
    
    public Set<Mail_Bean> getSetEmail() {
		return setEmail;
	}

	public void setSetEmail(Set<Mail_Bean> setEmail) {
		this.setEmail = setEmail;
	}

	private String pathEnvoi;
    private String dateDebut;
    private String dateFin;
    
    private String copyFunction;
    private String controleEcheancier;
    private String calendarType;
    
    
    
    public Files() {
    }

    public Files(Integer idfiles) {
        this.idfiles = idfiles;
    }

    public Files(Integer idfiles, String filesname, String filestype) {
        this.idfiles = idfiles;
        this.filesname = filesname;
        this.filestype = filestype;
    }

    public Integer getIdfiles() {
        return idfiles;
    }

    public void setIdfiles(Integer idfiles) {
        this.idfiles = idfiles;
    }

    public String getFilesname() {
        return filesname;
    }

    public void setFilesname(String filesname) {
        this.filesname = filesname;
    }

    public String getFilestype() {
        return filestype;
    }

    public void setFilestype(String filestype) {
        this.filestype = filestype;
    }

   

    public Direction getIdDirection() {
        return idDirection;
    }

    public void setIdDirection(Direction idDirection) {
        this.idDirection = idDirection;
    }

	

	

	public String getMediaType() {
		return mediaType;
	}

	public void setMediaType(String mediaType) {
		this.mediaType = mediaType;
	}

	public String getDtdName_schemaName() {
		return dtdName_schemaName;
	}

	public void setDtdName_schemaName(String dtdName_schemaName) {
		this.dtdName_schemaName = dtdName_schemaName;
	}

	public String getDtdPath_schemaPath() {
		return dtdPath_schemaPath;
	}

	public void setDtdPath_schemaPath(String dtdPath_schemaPath) {
		this.dtdPath_schemaPath = dtdPath_schemaPath;
	}

	

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public String getControleType() {
		return controleType;
	}

	public void setControleType(String controleType) {
		this.controleType = controleType;
	}

	

	public Echeancier getIdEcheancier() {
		return idEcheancier;
	}

	public void setIdEcheancier(Echeancier idEcheancier) {
		this.idEcheancier = idEcheancier;
	}

	
	public Nature_Document getNatureDocument() {
		return natureDocument;
	}

	public void setNatureDocument(Nature_Document natureDocument) {
		this.natureDocument = natureDocument;
	}

	public Set<User> getSetUser() {
		return setUser;
	}

	public void setSetUser(Set<User> setUser) {
		this.setUser = setUser;
	}

	public String getDefProvNone() {
		return defProvNone;
	}

	public void setDefProvNone(String defProvNone) {
		this.defProvNone = defProvNone;
	}

	public String getCodeFile() {
		return codeFile;
	}

	public void setCodeFile(String codeFile) {
		this.codeFile = codeFile;
	}

	public String getPathEnvoi() {
		return pathEnvoi;
	}

	public void setPathEnvoi(String pathEnvoi) {
		this.pathEnvoi = pathEnvoi;
	}

	public String getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(String dateDebut) {
		this.dateDebut = dateDebut;
	}

	public String getDateFin() {
		return dateFin;
	}

	public void setDateFin(String dateFin) {
		this.dateFin = dateFin;
	}

	public Set<Organisme> getSetOrganisme() {
		return setOrganisme;
	}

	public void setSetOrganisme(Set<Organisme> setOrganisme) {
		this.setOrganisme = setOrganisme;
	}

	public String getCopyFunction() {
		return copyFunction;
	}

	public void setCopyFunction(String copyFunction) {
		this.copyFunction = copyFunction;
	}

	public String getControleEcheancier() {
		return controleEcheancier;
	}

	public void setControleEcheancier(String controleEcheancier) {
		this.controleEcheancier = controleEcheancier;
	}

	public String getCalendarType() {
		return calendarType;
	}

	public void setCalendarType(String calendarType) {
		this.calendarType = calendarType;
	}

	public Files(String filesname, String filestype, Direction idDirection, String dtdName_schemaName,
			String dtdPath_schemaPath, String mediaType, Status status, String controleType, Echeancier idEcheancier,
			Nature_Document natureDocument, Set<User> setUser, Set<Organisme> setOrganisme, String defProvNone,
			String codeFile, String pathEnvoi, String dateDebut, String dateFin, String copyFunction,
			String controleEcheancier, String calendarType) {
		super();
		this.filesname = filesname;
		this.filestype = filestype;
		this.idDirection = idDirection;
		this.dtdName_schemaName = dtdName_schemaName;
		this.dtdPath_schemaPath = dtdPath_schemaPath;
		this.mediaType = mediaType;
		this.status = status;
		this.controleType = controleType;
		this.idEcheancier = idEcheancier;
		this.natureDocument = natureDocument;
		this.setUser = setUser;
		this.setOrganisme = setOrganisme;
		this.defProvNone = defProvNone;
		this.codeFile = codeFile;
		this.pathEnvoi = pathEnvoi;
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
		this.copyFunction = copyFunction;
		this.controleEcheancier = controleEcheancier;
		this.calendarType = calendarType;
	}

	public Files(String filesname) {
		super();
		this.filesname = filesname;
	}

	public MediaType getMediaTypeFile() {
		return mediaTypeFile;
	}

	public void setMediaTypeFile(MediaType mediaTypeFile) {
		this.mediaTypeFile = mediaTypeFile;
	}

	
    }
