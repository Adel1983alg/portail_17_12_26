package dz.ba.portail.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class Agence implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 3447621010331815166L;


	@Id
	
	
	  @GeneratedValue(strategy = GenerationType.AUTO, generator = "agence_seq")
	  
	  @GenericGenerator( name = "agence_seq", strategy = "native", parameters = {
	  
	  @Parameter(name = "sequence_name", value = "AGENCE_SEQ") } ) private Long
	  idAgence;
	 
  
	@XmlAttribute(name = "CodeAgence")
	@XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeAgence;

	/*
	 * @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
	 */

    @ManyToOne //  removed same day 14h00 (cascade = CascadeType.MERGE) // added 26/01/25
    private Detail detail;

    
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "agence")
    @XmlElement(name = "Beneficiaires")
    private Collection<Beneficiaire> beneficiaires=new ArrayList<>();

    @Transient
    private String originCodeAgence;
    @Transient
    private String colorAgence;
    
 // Helper method to add a Beneficiaire
    public void addBeneficiaire(Beneficiaire beneficiaireEntity) {
    	if (beneficiaireEntity != null) {
    	beneficiaires.add(beneficiaireEntity);
    	beneficiaireEntity.setAgence(this); // Set the "many" side
    	}
    }

    // Helper method to remove a Beneficiaire
    public void removeBeneficiaire(Beneficiaire beneficiaireEntity) {
    	beneficiaires.remove(beneficiaireEntity);
    	beneficiaireEntity.setAgence(null); // Clear the "many" side
    }

	public String getCodeAgence() {
		return codeAgence;
	}


	public void setCodeAgence(String codeAgence) {
		this.codeAgence = codeAgence;
	}


	public Detail getDetail() {
		return detail;
	}


	public void setDetail(Detail detail) {
		this.detail = detail;
	}


	public Collection<Beneficiaire> getBeneficiaires() {
		return beneficiaires;
	}


	public void setBeneficiaires(Collection<Beneficiaire> beneficiaires) {
		this.beneficiaires = beneficiaires;
	}

	public Long getIdAgence() {
		return idAgence;
	}

	public void setIdAgence(Long idAgence) {
		this.idAgence = idAgence;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idAgence);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Agence other = (Agence) obj;
		return Objects.equals(idAgence, other.idAgence);
	}

	public String getOriginCodeAgence() {
		return originCodeAgence;
	}

	public void setOriginCodeAgence(String originCodeAgence) {
		this.originCodeAgence = originCodeAgence;
	}

	public String getColorAgence() {
		return colorAgence;
	}

	public void setColorAgence(String colorAgence) {
		this.colorAgence = colorAgence;
	}

	

	
    
    

}
