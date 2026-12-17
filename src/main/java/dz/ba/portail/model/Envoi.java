package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class Envoi implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    //@Basic(optional = false)
    @Column(name = "idenvoi")
    private Integer idenvoi;
    
	/*
	 * @JoinColumn(name = "id_direction_dest", referencedColumnName = "iddirection")
	 * 
	 * @ManyToOne private Direction idDirectionDest;
	 * 
	 * @JoinColumn(name = "id_direction_source", referencedColumnName =
	 * "iddirection")
	 * 
	 * @ManyToOne private Direction idDirectionSource;
	 */
    
	/*
	 * @JoinColumn(name = "id_echeancier", referencedColumnName = "idecheancier")
	 * 
	 * @ManyToOne private Echeancier idEcheancier;
	 * 
	 * @JoinColumn(name = "id_files", referencedColumnName = "idfiles")
	 * 
	 * @ManyToOne(optional = false) private Files idFiles;
	 */
    
    private String status;
    private String controleFileName;
    
    private String controleType;
    
    private String pathEnvoi;
    private String statusPath;
    
    
    
    public Envoi() {
    }

    public Envoi(Integer idenvoi) {
        this.idenvoi = idenvoi;
    }

    public Integer getIdenvoi() {
        return idenvoi;
    }

    public void setIdenvoi(Integer idenvoi) {
        this.idenvoi = idenvoi;
    }

    
	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getControleFileName() {
		return controleFileName;
	}

	public void setControleFileName(String controleFileName) {
		this.controleFileName = controleFileName;
	}

	public String getControleType() {
		return controleType;
	}

	public void setControleType(String controleType) {
		this.controleType = controleType;
	}

	

	public String getPathEnvoi() {
		return pathEnvoi;
	}

	public void setPathEnvoi(String pathEnvoi) {
		this.pathEnvoi = pathEnvoi;
	}

	public String getStatusPath() {
		return statusPath;
	}

	public void setStatusPath(String statusPath) {
		this.statusPath = statusPath;
	}

	

	}
