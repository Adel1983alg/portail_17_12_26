package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the pays database table.
 * 
 */
@Entity

//@NamedQuery(name="Pay.findAll", query="SELECT p FROM Pay p")
public class Pay implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="ISO_NUMERIQUE")
	private String iso_numerique;

	@Column(name="ALPHA3")
	private String alpha_3;

	private String pays;

	public Pay() {
	}

	

	public String getAlpha_3() {
		return this.alpha_3;
	}

	public void setAlpha_3(String alpha_3) {
		this.alpha_3 = alpha_3;
	}

	public String getPays() {
		return this.pays;
	}

	public void setPays(String pays) {
		this.pays = pays;
	}



	public String getIso_numerique() {
		return iso_numerique;
	}



	public void setIso_numerique(String iso_numerique) {
		this.iso_numerique = iso_numerique;
	}

}