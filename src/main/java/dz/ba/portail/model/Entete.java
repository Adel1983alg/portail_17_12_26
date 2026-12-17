package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

//import jakarta.xml.bind.annotation.XmlElement;
//import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class Entete implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 1102089265495126699L;

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "entete_seq")
    @GenericGenerator(
        name = "entete_seq",
        strategy = "native",
        parameters = {
            @Parameter(name = "sequence_name", value = "ENTETE_SEQ")
        }
    )
    private Long id;

    @XmlElement(name = "DateArrete")
    //@XmlJavaTypeAdapter(TrimAdapter.class)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateArrete;

    @XmlElement(name = "EtablissementDeclarant")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String etablissementDeclarant;

    @OneToOne(mappedBy = "entete")
    private Declaration declaration;

	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEtablissementDeclarant() {
		return etablissementDeclarant;
	}

	public void setEtablissementDeclarant(String etablissementDeclarant) {
		this.etablissementDeclarant = etablissementDeclarant;// != null ?  etablissementDeclarant.trim() : null;
	}

	public Declaration getDeclaration() {
		return declaration;
	}

	public void setDeclaration(Declaration declaration) {
		this.declaration = declaration;
	}

	public LocalDate getDateArrete() {
		return dateArrete;
	}

	public void setDateArrete(LocalDate dateArrete) {
		this.dateArrete = dateArrete;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Entete other = (Entete) obj;
		return Objects.equals(id, other.id);
	}

	
    
    
}
