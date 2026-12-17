package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the `nature contrat` database table.
 * 
 */
@Entity
//@Table(name="`nature contrat`")
//@NamedQuery(name="Nature_contrat.findAll", query="SELECT n FROM Nature_contrat n")
public class Nature_contrat implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private String code;

	private String designation;

	public Nature_contrat() {
	}

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDesignation() {
		return this.designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

}