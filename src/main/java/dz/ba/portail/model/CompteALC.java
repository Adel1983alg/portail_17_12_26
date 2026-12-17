package dz.ba.portail.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@Entity
@XmlAccessorType(XmlAccessType.FIELD)
public class CompteALC implements Serializable {   
   
    
    /**
	 * 
	 */
	private static final long serialVersionUID = 5570153743851562551L;

	@Id
    @XmlElement(name = "NumCompte")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String numCompte; // Clé primaire (identifiant unique du compte)
    
    @XmlElement(name = "NINTitulaireCompte")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String ninTitulaireCompte;
    
    @XmlElement(name = "NomTitulaireCompte")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String nomTitulaireCompte;
    
    @XmlElement(name = "PrenomTitulaireCompte")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String prenomTitulaireCompte;
    
    @XmlElement(name = "TelephoneTitulaireCompte")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String telephoneTitulaireCompte;
    
    @XmlElement(name = "CodeLienParente")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeLienParente;
    @Transient
    private String origin_codeLienParente;
    
    // État du compte pour tracer les incohérences
    private String statusCompte;    // OK, DIFFERENCE, A_VERIFIER
    private String statusCompteDesc;
    private String colorCompte;
    
    // Pour logger les différences détectées
    @Transient
    private Map<String, String> fieldColors = new HashMap<>();
    
    //@OneToMany(mappedBy = "compteALC")
    @Transient
    private Collection<Beneficiaire> beneficiaires = new ArrayList<>();
    
    // Méthodes similaires à Beneficiaire pour la gestion des couleurs
    public void setFieldColor(String field, String color) {
        if (field != null && color != null) {
            fieldColors.put(field, color);
        }
    }
    
    public String getFieldColor(String field) {
        return fieldColors.getOrDefault(field, "green");
    }
    
    public String resolveFieldLevelColorOverride() {
        if (fieldColors == null || fieldColors.isEmpty()) return null;
        
        boolean hasRed = false;
        boolean hasOrange = false;
        
        for (String color : fieldColors.values()) {
            if ("red".equalsIgnoreCase(color)) {
                hasRed = true;
                break;
            }
            if ("orange".equalsIgnoreCase(color)) {
                hasOrange = true;
            }
        }
        
        if (hasRed) return "red";
        if (hasOrange) return "orange";
        
        return null;
    }
    
    // getters, setters, constructors
}
