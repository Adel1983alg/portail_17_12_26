package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
@XmlRootElement(name = "Declaration")
@XmlAccessorType(XmlAccessType.FIELD)
public class Declaration implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 4486409774733703466L;

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "declaration_seq")
    @GenericGenerator(
        name = "declaration_seq",
        strategy = "native",
        parameters = {
            @Parameter(name = "sequence_name", value = "DECLARATION_SEQ")
        }
    )
	//@XmlTransient
    private Long id;
    
    private Long numUpload;
    
    public Long getNumUpload() {
		return numUpload;
	}

	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}

	@XmlElement(name = "CodeDeclaration")
	@XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeDeclaration;

    @OneToOne(cascade = CascadeType.ALL)
    @XmlElement(name = "Entete")
    private Entete entete;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "declaration")
    @XmlElement(name = "Details")
    private Collection<Detail> detail= new ArrayList<>();
    
    private String statusDeclaration;
    private String statusDecDescription;
    private String color;
    private int NbrBeneficiaire;
    private BigDecimal totalContreValeur;
    private String montantByMonnaie; // Store JSON string representation
    private String hashCode;
    private String beneficiairesByAgence;
    private String codeBank;
    
    @Transient // JPA: do not persist
    @XmlAttribute(name = "id") // JAXB: read from XML attribute
    private Long xmlProvidedId;
    
    @Transient
    @XmlAttribute(name = "type")
    private String declarationType;  // "REM" = remboursement, null = versement normal
    
    private int version;
    
    private LocalDate dateDeclaration;
    private LocalDateTime dateTimeUpDeclaration;
    
    private int envoi;
    private String filename;
	private String newFilename;
	private String username;
	
	/*
	 * @Lob
	 * 
	 * @Column(name = "BENEFICIAIRES_BY_AGENCE_FULL") private String
	 * beneficiairesByAgenceFull;
	 */

	
	
	@Transient
	private Map<String, String> fieldColors = new HashMap<>();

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
	        if ("red".equalsIgnoreCase(color)) return "red";
	        if ("orange".equalsIgnoreCase(color)) hasOrange = true;
	    }

	    return hasOrange ? "orange" : null;
	}


	
    // Helper method to add a Detail
    public void addDetail(Detail detailEntity) {
    	if (detailEntity != null) {
    	detail.add(detailEntity);
    	detailEntity.setDeclaration(this); // Set the "many" side
    	}
    }

    // Helper method to remove a Detail
    public void removeDetail(Detail detailEntity) {
        detail.remove(detailEntity);
        detailEntity.setDeclaration(null); // Clear the "many" side
    }
	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCodeDeclaration() {
		return codeDeclaration;
	}

	public void setCodeDeclaration(String codeDeclaration) {
		this.codeDeclaration = codeDeclaration;
	}

	public Entete getEntete() {
		return entete;
	}

	public void setEntete(Entete entete) {
		this.entete = entete;
	}

	public Collection<Detail> getDetail() {
		return detail;
	}

	public void setDetail(Collection<Detail> detail) {
		this.detail = detail;
	}

	public String getStatusDeclaration() {
		return statusDeclaration;
	}

	public void setStatusDeclaration(String statusDeclaration) {
		this.statusDeclaration = statusDeclaration;
	}

	public String getStatusDecDescription() {
		return statusDecDescription;
	}

	public void setStatusDecDescription(String statusDecDescription) {
		this.statusDecDescription = statusDecDescription;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public int getNbrBeneficiaire() {
		return NbrBeneficiaire;
	}

	public void setNbrBeneficiaire(int nbrBeneficiaire) {
		NbrBeneficiaire = nbrBeneficiaire;
	}

	public BigDecimal getTotalContreValeur() {
		return totalContreValeur;
	}

	public void setTotalContreValeur(BigDecimal totalContreValeur) {
		this.totalContreValeur = totalContreValeur;
	}

	public String getMontantByMonnaie() {
		return montantByMonnaie;
	}

	public void setMontantByMonnaie(String montantByMonnaie) {
		this.montantByMonnaie = montantByMonnaie;
	}

	public String getHashCode() {
		return hashCode;
	}

	public void setHashCode(String hashCode) {
		this.hashCode = hashCode;
	}

	public String getBeneficiairesByAgence() {
		return beneficiairesByAgence;
	}

	public void setBeneficiairesByAgence(String beneficiairesByAgence) {
		this.beneficiairesByAgence = beneficiairesByAgence;
	}

	

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public Long getXmlProvidedId() {
		return xmlProvidedId;
	}

	public void setXmlProvidedId(Long xmlProvidedId) {
		this.xmlProvidedId = xmlProvidedId;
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
		Declaration other = (Declaration) obj;
		return Objects.equals(id, other.id);
	}

	public LocalDate getDateDeclaration() {
		return dateDeclaration;
	}

	public void setDateDeclaration(LocalDate dateDeclaration) {
		this.dateDeclaration = dateDeclaration;
	}

	public LocalDateTime getDateTimeUpDeclaration() {
		return dateTimeUpDeclaration;
	}

	public void setDateTimeUpDeclaration(LocalDateTime dateTimeUpDeclaration) {
		this.dateTimeUpDeclaration = dateTimeUpDeclaration;
	}

	public int getEnvoi() {
		return envoi;
	}

	public void setEnvoi(int envoi) {
		this.envoi = envoi;
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public String getNewFilename() {
		return newFilename;
	}

	public void setNewFilename(String newFilename) {
		this.newFilename = newFilename;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getCodeBank() {
		return codeBank;
	}

	public void setCodeBank(String codeBank) {
		this.codeBank = codeBank;
	}

	public String getDeclarationType() {
		return declarationType;
	}

	public void setDeclarationType(String declarationType) {
		this.declarationType = declarationType;
	}

	

	
	

	
    
    
}
