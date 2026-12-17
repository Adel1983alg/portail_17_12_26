package dz.ba.portail.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.validation.constraints.Email;
import javax.validation.constraints.Size;

@Entity
public class Organisme implements Serializable {

    private static final long serialVersionUID = 1L;
    //@Id
    //@Basic(optional = false)
    //@NotNull
    //***@Size(min = 1, max = 45)
    @Column(name = "idorganisme")
    private String idorganisme;
    //@Basic(optional = false)
    //@NotNull
    private String organismeAbreviation;
    
    //***@Size(min = 1, max = 120)
    @Column(name = "organismename")
    private String organismename;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idOrganisme")
    private Collection<Direction> directionCollection;
        
    private String image_small;
    private String image_large;
    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "organisme")
    private Collection<TransactionBanque> transactionCollection;
    
    @Id
    @Column(name = "CODE_NUM")
    private String codeNum;
    
    @ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "org_downfile", 
    joinColumns = { @JoinColumn(name = "fk_org") }, 
    inverseJoinColumns = { @JoinColumn(name = "fk_downfile") })
    private Collection<DownloadFile> downloadFile;
    
    @ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "organisme_files", 
            joinColumns = { @JoinColumn(name = "fk_organisme") }, 
            inverseJoinColumns = { @JoinColumn(name = "fk_files") })
	private Set<Files> setFilesOrg = new HashSet<Files>();

    @ManyToMany(mappedBy = "setOrganismes")
    private Set<Mail_Bean> setEmailBA=new HashSet<Mail_Bean>();
    
    public Set<Mail_Bean> getSetEmailBA() {
		return setEmailBA;
	}

	public void setSetEmailBA(Set<Mail_Bean> setEmailBA) {
		this.setEmailBA = setEmailBA;
	}

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "organisme")
    private Set<User> setUsers=new HashSet<User>();
    
    
    
    private int canAdd;
    
    
    
    public Organisme() {
    }

    public void addFilesDownload(DownloadFile downFile) {
    	this.downloadFile.add(downFile);
    	downFile.getSetOrganisme().add(this);
    }
    
    public void removeFilesDownload(DownloadFile downFile) {
    	this.downloadFile.remove(downFile);
    	downFile.getSetOrganisme().remove(this);
    }
    
    public void addFiles(Files files) {
    	this.setFilesOrg.add(files);
    	files.getSetOrganisme().add(this);
    }
    
    public void removeFiles(Files files) {
    	this.setFilesOrg.remove(files);
    	files.getSetOrganisme().remove(this);
    }
    
    
   

    public Organisme(String idorganisme, String organismename) {
        this.idorganisme = idorganisme;
        this.organismename = organismename;
    }

    public String getIdorganisme() {
        return idorganisme;
    }

    public void setIdorganisme(String idorganisme) {
        this.idorganisme = idorganisme;
    }

    public String getOrganismename() {
        return organismename;
    }

    public void setOrganismename(String organismename) {
        this.organismename = organismename;
    }

   
    public Collection<Direction> getDirectionCollection() {
        return directionCollection;
    }

    public void setDirectionCollection(Collection<Direction> directionCollection) {
        this.directionCollection = directionCollection;
    }

	public String getImage_small() {
		return image_small;
	}

	public void setImage_small(String image_small) {
		this.image_small = image_small;
	}

	public String getImage_large() {
		return image_large;
	}

	public void setImage_large(String image_large) {
		this.image_large = image_large;
	}

	public String getOrganismeAbreviation() {
		return organismeAbreviation;
	}

	public void setOrganismeAbreviation(String organismeAbreviation) {
		this.organismeAbreviation = organismeAbreviation;
	}

	public Collection<TransactionBanque> getTransactionCollection() {
		return transactionCollection;
	}

	public void setTransactionCollection(Collection<TransactionBanque> transactionCollection) {
		this.transactionCollection = transactionCollection;
	}

	public String getCodeNum() {
		return codeNum;
	}

	public void setCodeNum(String codeNum) {
		this.codeNum = codeNum;
	}

	public Collection<DownloadFile> getDownloadFile() {
		return downloadFile;
	}

	public void setDownloadFile(Collection<DownloadFile> downloadFile) {
		this.downloadFile = downloadFile;
	}

	public Organisme(String organismeAbreviation, String organismename, Collection<Direction> directionCollection,
			String image_small, String image_large, Collection<TransactionBanque> transactionCollection, String codeNum,
			Collection<DownloadFile> downloadFile) {
		super();
		this.organismeAbreviation = organismeAbreviation;
		this.organismename = organismename;
		this.directionCollection = directionCollection;
		this.image_small = image_small;
		this.image_large = image_large;
		this.transactionCollection = transactionCollection;
		this.codeNum = codeNum;
		this.downloadFile = downloadFile;
	}

	public Set<Files> getSetFilesOrg() {
		return setFilesOrg;
	}

	public void setSetFilesOrg(Set<Files> setFilesOrg) {
		this.setFilesOrg = setFilesOrg;
	}

	

	public int getCanAdd() {
		return canAdd;
	}

	public void setCanAdd(int canAdd) {
		this.canAdd = canAdd;
	}

	public Set<User> getSetUsers() {
		return setUsers;
	}

	public void setSetUsers(Set<User> setUsers) {
		this.setUsers = setUsers;
	}

	public Organisme(String idorganisme) {
		super();
		this.idorganisme = idorganisme;
	}

	

	
    
}
