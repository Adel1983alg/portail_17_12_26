package dz.ba.portail.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class Tuteur implements Serializable{

   
	/**
	 * 
	 */
	private static final long serialVersionUID = 6262634999205405108L;

	/*
	 * @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
	 */
	 @Id
    @XmlElement(name = "NINTuteur")
	 @XmlJavaTypeAdapter(TrimAdapter.class)
    private String ninTuteur;

    @XmlElement(name = "NomTuteur")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String nomTuteur;
    
    @XmlElement(name = "PrenomTuteur")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String prenomTuteur;
    
    
    @OneToMany(mappedBy = "tuteur")
    private Collection<Beneficiaire> beneficiaires = new ArrayList<>();
    
    //@OneToOne(mappedBy = "tuteur")
    //private Beneficiaire beneficiaire;

	public String getNinTuteur() {
		return ninTuteur;
	}

	public void setNinTuteur(String ninTuteur) {
		this.ninTuteur = ninTuteur;
	}

	public String getNomTuteur() {
		return nomTuteur;
	}

	public void setNomTuteur(String nomTuteur) {
		this.nomTuteur = nomTuteur;
	}

	public Collection<Beneficiaire> getBeneficiaires() {
		return beneficiaires;
	}

	public void setBeneficiaires(Collection<Beneficiaire> beneficiaires) {
		this.beneficiaires = beneficiaires;
	}

	public String getPrenomTuteur() {
		return prenomTuteur;
	}

	public void setPrenomTuteur(String prenomTuteur) {
		this.prenomTuteur = prenomTuteur;
	}

	@Override
	public int hashCode() {
		return Objects.hash(ninTuteur);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Tuteur other = (Tuteur) obj;
		return Objects.equals(ninTuteur, other.ninTuteur);
	}

	@Override
	public String toString() {
		// removed 05/05/26 return "Tuteur [ninTuteur=" + ninTuteur + ", nomTuteur=" + nomTuteur + ", prenomTuteur=" + prenomTuteur	+ ", beneficiairesCount=" + (beneficiaires != null ? beneficiaires.size() : 0) + "]";
		return "Tuteur{" +
        "ninTuteur='" + ninTuteur + '\'' +
        ", nomTuteur='" + nomTuteur + '\'' +
        ", prenomTuteur='" + prenomTuteur + '\'' +
        '}';
	}

	

	
    
    

}
