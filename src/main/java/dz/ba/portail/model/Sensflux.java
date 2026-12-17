package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the sensflux database table.
 * 
 */
@Entity
//@NamedQuery(name="Sensflux.findAll", query="SELECT s FROM Sensflux s")
public class Sensflux implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="code_sensflux")
	private int codeSensflux;

	private String domaine;

	public Sensflux() {
	}

	public int getCodeSensflux() {
		return this.codeSensflux;
	}

	public void setCodeSensflux(int codeSensflux) {
		this.codeSensflux = codeSensflux;
	}

	public String getDomaine() {
		return this.domaine;
	}

	public void setDomaine(String domaine) {
		this.domaine = domaine;
	}

}