package dz.ba.portail.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "AGENCE_BANQUE")
public class AgenceBanque {

	@Id
    @Column(name = "CODE_AGENCE")
    private String codeAgence;

    @Column(name = "SIGLE")
    private String sigle;

    @Column(name = "AGENCE")
    private String agence;

    @Column(name = "WILAYA")
    private String wilaya;

	public String getCodeAgence() {
		return codeAgence;
	}

	public void setCodeAgence(String codeAgence) {
		this.codeAgence = codeAgence;
	}

	public String getSigle() {
		return sigle;
	}

	public void setSigle(String sigle) {
		this.sigle = sigle;
	}

	public String getAgence() {
		return agence;
	}

	public void setAgence(String agence) {
		this.agence = agence;
	}

	public String getWilaya() {
		return wilaya;
	}

	public void setWilaya(String wilaya) {
		this.wilaya = wilaya;
	}
}
