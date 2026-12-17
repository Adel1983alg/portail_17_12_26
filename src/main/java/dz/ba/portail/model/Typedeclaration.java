package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the typedeclaration database table.
 * 
 */
@Entity

public class Typedeclaration implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="code_typedeclaration")
	private String codeTypedeclaration;

	@Column(name="code_sensflux")
	private int code_Sensflux;

	private String descriptif;

	private String domaine;

	public Typedeclaration() {
	}

	public String getCodeTypedeclaration() {
		return this.codeTypedeclaration;
	}

	public void setCodeTypedeclaration(String codeTypedeclaration) {
		this.codeTypedeclaration = codeTypedeclaration;
	}

	public int getCode_Sensflux() {
		return this.code_Sensflux;
	}

	public void setCode_Sensflux(int code_Sensflux) {
		this.code_Sensflux = code_Sensflux;
	}

	public String getDescriptif() {
		return this.descriptif;
	}

	public void setDescriptif(String descriptif) {
		this.descriptif = descriptif;
	}

	public String getDomaine() {
		return this.domaine;
	}

	public void setDomaine(String domaine) {
		this.domaine = domaine;
	}

}