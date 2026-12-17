package dz.ba.portail.model;

import java.io.Serializable;
import java.util.Collection;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.validation.constraints.Size;

@Entity
public class Direction implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    //@Basic(optional = false)
    //@NotNull
    @Size(min = 1, max = 45)
    @Column(name = "iddirection")
    private String iddirection;
    
    //@Basic(optional = false)
    //@NotNull
    @Size(min = 1, max = 120)
    @Column(name = "directionname")
    private String directionname;
    
    @OneToMany(mappedBy = "idDirection")
    private Collection<Files> filesCollection;
    
    @OneToMany(mappedBy = "idDirection",cascade = CascadeType.ALL,orphanRemoval =true,fetch = FetchType.EAGER)
    private Collection<User> userCollection;
    
    @JoinColumn(name = "id_organisme", referencedColumnName = "code_Num")
    @ManyToOne(optional = false)
    private Organisme idOrganisme;

    public Direction() {
    }

    public Direction(String iddirection) {
        this.iddirection = iddirection;
    }

    public Direction(String iddirection, String directionname) {
        this.iddirection = iddirection;
        this.directionname = directionname;
    }

    public String getIddirection() {
        return iddirection;
    }

    public void setIddirection(String iddirection) {
        this.iddirection = iddirection;
    }

    public String getDirectionname() {
        return directionname;
    }

    public void setDirectionname(String directionname) {
        this.directionname = directionname;
    }

   
    //@XmlTransient
    public Collection<Files> getFilesCollection() {
        return filesCollection;
    }

    public void setFilesCollection(Collection<Files> filesCollection) {
        this.filesCollection = filesCollection;
    }

    //@XmlTransient
    public Collection<User> getUserCollection() {
        return userCollection;
    }

    public void setUserCollection(Collection<User> userCollection) {
        this.userCollection = userCollection;
    }

    public Organisme getIdOrganisme() {
        return idOrganisme;
    }

    public void setIdOrganisme(Organisme idOrganisme) {
        this.idOrganisme = idOrganisme;
    }
}
