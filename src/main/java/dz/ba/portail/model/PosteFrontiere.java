package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class PosteFrontiere implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 9208394078854459745L;

	@Id
    @Column(name = "CODE", nullable = false)
    private String code;

    @Column(name = "LIBELLE")
    private String libelle;

    @Column(name = "CODE_MOYEN")
    private String codeMoyen;

    @Column(name = "CODE_AGENCE")
    private String codeAgence;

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

	public String getCodeMoyen() {
		return codeMoyen;
	}

	public void setCodeMoyen(String codeMoyen) {
		this.codeMoyen = codeMoyen;
	}

	public String getCodeAgence() {
		return codeAgence;
	}

	public void setCodeAgence(String codeAgence) {
		this.codeAgence = codeAgence;
	}
    
    
}
