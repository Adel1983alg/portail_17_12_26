package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
@Table(name = "TRANSACTION_INFO")
@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @Table(name = "transaction_info", indexes = {
 * 
 * @Index(name = "idx_reference", columnList = "reference_transaction"),
 * 
 * @Index(name = "idx_date", columnList = "date_transaction"),
 * 
 * @Index(name = "idx_statut", columnList = "code_statut"),
 * 
 * @Index(name = "idx_agence", columnList = "agence_id") })
 */
public class TransactionInfo implements Serializable{

    /**
	 * 
	 */
	private static final long serialVersionUID = 190798244616175959L;

	@Id	
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "transactionInfo_seq")
	@GenericGenerator( name = "transactionInfo_seq", strategy = "native", parameters = {
	@Parameter(name = "sequence_name", value = "TransactionInfo_SEQ") } )
    private Long id;

    @XmlElement(name = "ReferenceTransaction")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String referenceTransaction;
    
    @ManyToOne//(fetch = FetchType.LAZY)
    @JoinColumn(name = "declaration_id", nullable = false)
    @XmlTransient
    private TransactionDeclaration declaration;
    
    //@ManyToOne
   // @JoinColumn(name = "agence_transaction_id")
    //@XmlTransient
    //@JoinColumn(name = "code_agence", referencedColumnName = "code_agence")
    //private AgenceTransaction agenceTransaction;
    
 // Link to AgenceTransBank (master data - reusable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_agence", referencedColumnName = "code_agence")
    @XmlTransient
    private AgenceBanque agenceBanque; 

    //@XmlElement(name = "CodeTypeTransaction")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code_type_transaction", referencedColumnName = "code")
    @XmlTransient
    private TypeTransactionBank typeTransaction;
    
    @XmlElement(name = "CodeTypeTransaction")
    @Transient
    private String codeTypeTransaction;    

    //@XmlElement(name = "CodeModePaiement")
    //private String modePaiement;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code_mode_paiement", referencedColumnName = "code")
    @XmlTransient
    private ModePaiement modePaiement;
    
    @XmlElement(name = "CodeModePaiement")
    @Transient
    private String codeModePaiement;

    @XmlElement(name = "Montant")
    @XmlJavaTypeAdapter(AlcBigDecimalAdapter.class)
    private BigDecimal montant;

    @XmlElement(name = "Monnaie")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String monnaie;

    @XmlElement(name = "DateTransaction")
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate dateTransaction;

    @XmlElement(name = "HeureTransaction")
    //@XmlJavaTypeAdapter(LocalTimeAdapter.class)
    private String heureTransaction;
    
   // @XmlElement(name = "HeureTransaction")
    private LocalDateTime heureTransactionTime;

    //@XmlElement(name = "CodeCanal")
    //private String canal;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code_canal", referencedColumnName = "code")
    @XmlTransient
    private Canal canal;
    
    @XmlElement(name = "CodeCanal")
    @Transient
    private String codeCanal;
    
    @XmlElement(name = "Motif")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String motif;

    //@XmlElement(name = "CodeStatut")
    //private String statut;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code_statut", referencedColumnName = "code")
    @XmlTransient
    private StatutTransaction statut;
    
    @XmlElement(name = "CodeStatut")
    @Transient
    private String codeStatut;

    @XmlElement(name = "CodePaysOrigine")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codePaysOrigine;

    @XmlElement(name = "CodePaysDestination")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String codePaysDestination;

    @XmlElement(name = "NumeroPiece")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String numeroPiece;

    //@XmlElement(name = "CodeNatureOperation")
    //private String natureOperation;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code_nature_operation", referencedColumnName = "code")
    @XmlTransient
    private NatureOperation natureOperation;
    
    @XmlElement(name = "CodeNatureOperation")
    @Transient
    private String codeNatureOperation;

    //@XmlElement(name = "CodeCategorieClient")
    //private String categorieClient;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "code_categorie_client", referencedColumnName = "code")
    @XmlTransient
    private CategorieClient categorieClient;
    
    @XmlElement(name = "CodeCategorieClient")
    @Transient
    private String codeCategorieClient;

    @XmlElement(name = "Commentaires")
    @XmlJavaTypeAdapter(TrimAdapter.class)
    private String commentaires;

    

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "emetteur_id")
    @XmlElement(name = "EmetteurTransaction")
    private EmetteurTransaction emetteur;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "beneficiaire_id")
    @XmlElement(name = "BeneficiaireTransaction")
    private BeneficiaireTransaction beneficiaire;
    
    @XmlTransient
    private String codeBank;
    @XmlTransient
    private Long numUpload;

	public String getReferenceTransaction() {
		return referenceTransaction;
	}

	public void setReferenceTransaction(String referenceTransaction) {
		this.referenceTransaction = referenceTransaction;
	}

	
	public BigDecimal getMontant() {
		return montant;
	}

	public void setMontant(BigDecimal montant) {
		this.montant = montant;
	}

	

	public LocalDate getDateTransaction() {
		return dateTransaction;
	}

	public void setDateTransaction(LocalDate dateTransaction) {
		this.dateTransaction = dateTransaction;
	}

	

	public String getMotif() {
		return motif;
	}

	public void setMotif(String motif) {
		this.motif = motif;
	}



	public String getNumeroPiece() {
		return numeroPiece;
	}

	public void setNumeroPiece(String numeroPiece) {
		this.numeroPiece = numeroPiece;
	}	

	public String getCommentaires() {
		return commentaires;
	}

	public void setCommentaires(String commentaires) {
		this.commentaires = commentaires;
	}

	

	public EmetteurTransaction getEmetteur() {
		return emetteur;
	}

	public void setEmetteur(EmetteurTransaction emetteur) {
		this.emetteur = emetteur;
	}

	public BeneficiaireTransaction getBeneficiaire() {
		return beneficiaire;
	}

	public void setBeneficiaire(BeneficiaireTransaction beneficiaire) {
		this.beneficiaire = beneficiaire;
	}

	

	public ModePaiement getModePaiement() {
		return modePaiement;
	}

	public void setModePaiement(ModePaiement modePaiement) {
		this.modePaiement = modePaiement;
	}

	public Canal getCanal() {
		return canal;
	}

	public void setCanal(Canal canal) {
		this.canal = canal;
	}

	public StatutTransaction getStatut() {
		return statut;
	}

	public void setStatut(StatutTransaction statut) {
		this.statut = statut;
	}

	public NatureOperation getNatureOperation() {
		return natureOperation;
	}

	public void setNatureOperation(NatureOperation natureOperation) {
		this.natureOperation = natureOperation;
	}

	public CategorieClient getCategorieClient() {
		return categorieClient;
	}

	public void setCategorieClient(CategorieClient categorieClient) {
		this.categorieClient = categorieClient;
	}

	

	public String getCodeBank() {
		return codeBank;
	}

	public void setCodeBank(String codeBank) {
		this.codeBank = codeBank;
	}

	

	public TransactionDeclaration getDeclaration() {
		return declaration;
	}

	public void setDeclaration(TransactionDeclaration declaration) {
		this.declaration = declaration;
	}

	public String getCodePaysOrigine() {
		return codePaysOrigine;
	}

	public void setCodePaysOrigine(String codePaysOrigine) {
		this.codePaysOrigine = codePaysOrigine;
	}

	public String getCodePaysDestination() {
		return codePaysDestination;
	}

	public void setCodePaysDestination(String codePaysDestination) {
		this.codePaysDestination = codePaysDestination;
	}

	public String getMonnaie() {
		return monnaie;
	}

	public void setMonnaie(String monnaie) {
		this.monnaie = monnaie;
	}

	public AgenceBanque getAgenceBanque() {
		return agenceBanque;
	}

	public void setAgenceBanque(AgenceBanque agenceBanque) {
		this.agenceBanque = agenceBanque;
	}

	public TypeTransactionBank getTypeTransaction() {
		return typeTransaction;
	}

	public void setTypeTransaction(TypeTransactionBank typeTransaction) {
		this.typeTransaction = typeTransaction;
	}

	public Long getNumUpload() {
		return numUpload;
	}

	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}

	public String getHeureTransaction() {
		return heureTransaction;
	}

	public void setHeureTransaction(String heureTransaction) {
		this.heureTransaction = heureTransaction;
	}

	public LocalDateTime getHeureTransactionTime() {
		return heureTransactionTime;
	}

	public void setHeureTransactionTime(LocalDateTime heureTransactionTime) {
		this.heureTransactionTime = heureTransactionTime;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCodeTypeTransaction() {
		return codeTypeTransaction;
	}

	public void setCodeTypeTransaction(String codeTypeTransaction) {
		this.codeTypeTransaction = codeTypeTransaction;
	}

	public String getCodeModePaiement() {
		return codeModePaiement;
	}

	public void setCodeModePaiement(String codeModePaiement) {
		this.codeModePaiement = codeModePaiement;
	}

	public String getCodeCanal() {
		return codeCanal;
	}

	public void setCodeCanal(String codeCanal) {
		this.codeCanal = codeCanal;
	}

	public String getCodeStatut() {
		return codeStatut;
	}

	public void setCodeStatut(String codeStatut) {
		this.codeStatut = codeStatut;
	}

	public String getCodeNatureOperation() {
		return codeNatureOperation;
	}

	public void setCodeNatureOperation(String codeNatureOperation) {
		this.codeNatureOperation = codeNatureOperation;
	}

	public String getCodeCategorieClient() {
		return codeCategorieClient;
	}

	public void setCodeCategorieClient(String codeCategorieClient) {
		this.codeCategorieClient = codeCategorieClient;
	}

	

}
