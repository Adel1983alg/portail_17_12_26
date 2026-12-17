package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the referentiel_formules database table.
 * 
 */
@Entity
@Table(name="referentiel_formules")
@NamedQuery(name="ReferentielFormule.findAll", query="SELECT r FROM ReferentielFormule r")
public class ReferentielFormule implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private int code;

	@Column(name="condition_formule")
	private String conditionFormule;

	private String description;

	private String domaine;

	public ReferentielFormule() {
	}

	public int getCode() {
		return this.code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getConditionFormule() {
		return this.conditionFormule;
	}

	public void setConditionFormule(String conditionFormule) {
		this.conditionFormule = conditionFormule;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDomaine() {
		return this.domaine;
	}

	public void setDomaine(String domaine) {
		this.domaine = domaine;
	}

}