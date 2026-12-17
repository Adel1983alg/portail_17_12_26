package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
@Table(name = "transaction_declaration")
@XmlRootElement(name = "TransactionDeclaration")
@XmlAccessorType(XmlAccessType.FIELD)
public class TransactionDeclaration implements Serializable{

	@Id	
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "transactionDeclaration_seq")
	@GenericGenerator( name = "transactionDeclaration_seq", strategy = "native", parameters = {
	@Parameter(name = "sequence_name", value = "TransactionDeclaration_SEQ") } )
    private Long id;

    @Column(name = "code_declaration")
    @XmlElement(name = "CodeDeclaration")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codeDeclaration;

    //@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    //@JoinColumn(name = "entete_id")
    @XmlElement(name = "Entete")
    @Embedded   
    private EnteteTransaction entete;
    

    //@OneToMany(mappedBy = "transactionDeclaration", cascade = CascadeType.ALL, orphanRemoval = true)
    //@XmlElement(name = "AgenceTransaction")
    //private List<AgenceTransaction> agences;
    
    //@OneToMany(mappedBy = "declaration", cascade = CascadeType.ALL, orphanRemoval = true)
    //private List<AgenceTransaction> agences = new ArrayList<>();
      
 // List of AgenceTransaction wrappers (NOT entities, just for XML parsing)
    // Maps to XML: <AgenceTransaction> (multiple)
    @Transient // NOT stored in database
    @XmlElement(name = "AgenceTransaction")
    private List<AgenceTransaction> agences = new ArrayList<>();

    
 // Actual database relationship: declaration has many transactions
    @OneToMany(mappedBy = "declaration", cascade = CascadeType.ALL, orphanRemoval = true)
    @XmlTransient
    private List<TransactionInfo> transactions = new ArrayList<>();
    
    @Column(name = "statut_import", length = 20)
    @XmlTransient
    private String statutImport; // EN_COURS, VALIDE, ERREUR
    
    //@Column(name = "nom_fichier", length = 255)
    //private String nomFichier;
    @XmlTransient
    private Integer NbrTransaction;
    @XmlTransient
    private BigDecimal totalValeur;
    @XmlTransient
    private String montantByMonnaie; // Store JSON string representation
    @XmlTransient
    private String hashCode;
    @XmlTransient
    private String transactionByAgence;
    @XmlTransient
    private String codeBank;
    @XmlTransient
    private int version;
    @XmlTransient
    private LocalDate dateDeclaration;
    @XmlTransient
    private LocalDateTime dateTimeUpDeclaration;
    @XmlTransient
    private int envoi;
    @XmlTransient
    private String filename;
    @XmlTransient
	private String newFilename;
    @XmlTransient
	private String username;
    @XmlTransient
	private Long numUpload;
    
    @Transient
    @XmlTransient
 // Actual database relationship: declaration has many transactions directly
    @OneToMany(mappedBy = "declaration", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransactionInfo> allTransactions = new ArrayList<>();
    
    

	public String getCodeDeclaration() {
		return codeDeclaration;
	}

	public void setCodeDeclaration(String codeDeclaration) {
		this.codeDeclaration = codeDeclaration;
	}

	

	public String getStatutImport() {
		return statutImport;
	}

	public void setStatutImport(String statutImport) {
		this.statutImport = statutImport;
	}

	

	public BigDecimal getTotalValeur() {
		return totalValeur;
	}

	public void setTotalValeur(BigDecimal totalValeur) {
		this.totalValeur = totalValeur;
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

	public String getTransactionByAgence() {
		return transactionByAgence;
	}

	public void setTransactionByAgence(String transactionByAgence) {
		this.transactionByAgence = transactionByAgence;
	}

	public String getCodeBank() {
		return codeBank;
	}

	public void setCodeBank(String codeBank) {
		this.codeBank = codeBank;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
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

	

	public EnteteTransaction getEntete() {
		return entete;
	}

	public void setEntete(EnteteTransaction entete) {
		this.entete = entete;
	}

	

	public List<TransactionInfo> getTransactions() {
		return transactions;
	}

	public void setTransactions(List<TransactionInfo> transactions) {
		this.transactions = transactions;
	}

	public List<TransactionInfo> getAllTransactions() {
		return allTransactions;
	}

	public void setAllTransactions(List<TransactionInfo> allTransactions) {
		this.allTransactions = allTransactions;
	}

	public void setNbrTransaction(Integer nbrTransaction) {
		NbrTransaction = nbrTransaction;
	}
	
	// Helper method to get all transactions from wrappers after XML parsing
    public void flattenTransactions() {
        transactions.clear();
        if (agences != null) {
            for (AgenceTransaction wrapper : agences) {
                transactions.addAll(wrapper.getTransactions());
            }
        }
    }

	public Integer getNbrTransaction() {
		return NbrTransaction;
	}

	public List<AgenceTransaction> getAgences() {
		return agences;
	}

	public void setAgences(List<AgenceTransaction> agences) {
		this.agences = agences;
	}

	public Long getNumUpload() {
		return numUpload;
	}

	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	

}
