package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the typeoperateur database table.
 * 
 */
@Entity
//@NamedQuery(name="Typeoperateur.findAll", query="SELECT t FROM Typeoperateur t")
public class Typeoperateur implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="code_typeoperateur")
	private int codeTypeoperateur;

	private String codeoperateur;

	private String descriptif;

	private String domaine;

	public Typeoperateur() {
	}

	public int getCodeTypeoperateur() {
		return this.codeTypeoperateur;
	}

	public void setCodeTypeoperateur(int codeTypeoperateur) {
		this.codeTypeoperateur = codeTypeoperateur;
	}

	public String getCodeoperateur() {
		return this.codeoperateur;
	}

	public void setCodeoperateur(String codeoperateur) {
		this.codeoperateur = codeoperateur;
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