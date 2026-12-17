package dz.ba.portail.model;

import java.io.Serializable;
//import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity
public class Echeancier implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    //@Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 10)
    @Column(name = "idecheancier")
    private String idecheancier;
    
    //@Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 80)
    @Column(name = "echeanciername")
    private String echeanciername;
    
       
    @OneToMany(mappedBy = "idEcheancier")
    private Set<Files> SetFiles=new HashSet<Files>();

    public Echeancier() {
    }

    public Echeancier(String idecheancier) {
        this.idecheancier = idecheancier;
    }

    public Echeancier(String idecheancier, String echeanciername) {
        this.idecheancier = idecheancier;
        this.echeanciername = echeanciername;
    }

    public String getIdecheancier() {
        return idecheancier;
    }

    public void setIdecheancier(String idecheancier) {
        this.idecheancier = idecheancier;
    }

    public String getEcheanciername() {
        return echeanciername;
    }

    public void setEcheanciername(String echeanciername) {
        this.echeanciername = echeanciername;
    }

 

	public Set<Files> getSetFiles() {
		return SetFiles;
	}

	public void setSetFiles(Set<Files> setFiles) {
		SetFiles = setFiles;
	}

	@Override
	public String toString() {
		return "Echeancier [idecheancier=" + idecheancier + ", echeanciername=" + echeanciername + "]";
	}
    
}
