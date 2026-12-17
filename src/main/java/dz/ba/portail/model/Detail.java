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
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class Detail implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 4313249491816258685L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "detail_seq")
    @GenericGenerator(
        name = "detail_seq",
        strategy = "native",
        parameters = {
            @Parameter(name = "sequence_name", value = "DETAIL_SEQ")
        }
    )
    private Long id;

	/*
	 * @ManyToOne private Annex annex;
	 */
    
    @ManyToOne
    private Declaration declaration;

    @OneToMany(mappedBy = "detail" ,cascade = CascadeType.ALL )
    @XmlElement(name = "Agence")
    private Collection<Agence> agences=new ArrayList<>();

    // Helper method to add an Agency
    public void addAgency(Agence agenceEntity) {
    	if (agenceEntity != null) {
    	agences.add(agenceEntity);
    	agenceEntity.setDetail(this); // Set the "many" side
    	}
    }

    // Helper method to remove an Agency
    public void removeAgency(Agence agenceEntity) {
        agences.remove(agenceEntity);
        agenceEntity.setDetail(null); // Clear the "many" side
    }

	public Declaration getDeclaration() {
		return declaration;
	}

	public void setDeclaration(Declaration declaration) {
		this.declaration = declaration;
	}

	public Collection<Agence> getAgences() {
		return agences;
	}

	public void setAgences(Collection<Agence> agences) {
		this.agences = agences;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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
		Detail other = (Detail) obj;
		return Objects.equals(id, other.id);
	}

	
    

}
