package dz.ba.portail.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import javax.xml.bind.annotation.XmlAccessType;


@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class ActiviteBeneficiaire implements Serializable {
    
   
    
    /**
	 * 
	 */
	private static final long serialVersionUID = 5692679383423795382L;

	@Id
    @XmlElement(name = "CodeActivite")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeActivite;
    
    @XmlElement(name = "DesignationActivite")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String designationActivite;
    
    private Boolean actif = true;
    
    //@OneToMany(mappedBy = "activite")
    @Transient
    private Collection<Beneficiaire> beneficiaires = new ArrayList<>();

	public String getCodeActivite() {
		return codeActivite;
	}

	public void setCodeActivite(String codeActivite) {
		this.codeActivite = codeActivite;
	}

	public String getDesignationActivite() {
		return designationActivite;
	}

	public void setDesignationActivite(String designationActivite) {
		this.designationActivite = designationActivite;
	}

	public Collection<Beneficiaire> getBeneficiaires() {
		return beneficiaires;
	}

	public void setBeneficiaires(Collection<Beneficiaire> beneficiaires) {
		this.beneficiaires = beneficiaires;
	}

	public Boolean getActif() {
		return actif;
	}

	public void setActif(Boolean actif) {
		this.actif = actif;
	}
    
   
}
