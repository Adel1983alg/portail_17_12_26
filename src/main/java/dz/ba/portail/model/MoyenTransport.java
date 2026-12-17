package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class MoyenTransport implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7625633955208126386L;

	@Id
    @Column(name = "CODE", nullable = false)
    private String code;

    @Column(name = "LIBELLE")
    private String libelle;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getLibelle() {
		return libelle;
	}

	public void setLibelle(String libelle) {
		this.libelle = libelle;
	}
}
