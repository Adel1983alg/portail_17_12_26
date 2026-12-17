package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

@Entity
@Table(name = "BENEFICIAIRE_REMBOURSE")
public class BeneficiaireRembourse implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "beneficiaireRembourssement_seq")
    @GenericGenerator(
        name = "beneficiaireRembourssement_seq",
        strategy = "native",
        parameters = {
        		@Parameter(name = "sequence_name", value = "BENEFICIAIRE_REMBOURSSEMENT_SEQ")
        		}
    )
    @Column(name = "ID_REMBOURSEMENT")
    private Long idRemboursement;

    // ── Lien vers BENEFICIAIRE (null si NON_TROUVE) ─────────────────────────
    @Column(name = "ID_BENEF")
    private Long idBenef;

    // ── Champs de tracking (pas dans le XML — audit applicatif) ────────────
    @Column(name = "NUM_UPLOAD")
    private Long numUpload;
    @Column(name = "CODE_ORG_REAL")
    private String codeOrgReal;
    @Column(name = "CODE_AGENCE_USE")
    private String codeAgenceUse;
    @Column(name = "USERNAME")
    private String username;              // agent qui a téléversé — champ d'audit
    @Column(name = "ANNEE_ALLOCATION")
    private String anneeAllocation;       // dérivé de DateOctroiChange + alc_start_date
    @Column(name = "STATUS_REMBOURSEMENT")
    private String statusRemboursement;   // CONFIRME | NON_TROUVE | DOUBLON
    @Column(name = "LOOKUP_KEY")
    private String lookupKey;             // NIN | PASSPORT — clé qui a trouvé le match
    @Column(name = "DATE_INSERT")
    private LocalDateTime dateInsert;

    // ── Tous les champs XML de <Beneficiaires> — copie fidèle ──────────────
    @Column(name = "NIN_BENEFICIAIRE")
    private String ninBeneficiaire;
    @Column(name = "DATE_OCTROI_CHANGE")
    private LocalDate dateOctroiChange;
    @Column(name = "NOM_BENEFICIAIRE")
    private String nomBeneficiaire;
    @Column(name = "PRENOM_BENEFICIAIRE")
    private String prenomBeneficiaire;
    @Column(name = "NUMERO_PASSPORT")
    private String numeroPassport;
    @Column(name = "DATE_NAISSANCE_BENEFICIAIRE")
    private LocalDate dateNaissanceBeneficiaire;
    @Column(name = "CODE_MOYEN_TRANSPORT")
    private String codeMoyenTransport;
    @Column(name = "MOYEN_TRANSPORT")
    private String moyenTransport;
    @Column(name = "CODE_POST_FRONTALIER")
    private String codePostFrontalier;
    @Column(name = "DESIGNATION_POSTE_FRONTALIER")
    private String designationPosteFrontalier;
    @Column(name = "DATE_ALLEZ")
    private LocalDate dateAllez;
    @Column(name = "DATE_RETOUR")
    private LocalDate dateRetour;
    @Column(name = "CODE_PAYS_VISITER")
    private String codePaysVisiter;
    @Column(name = "DESIGNATION_PAYS")
    private String designationPays;
    @Column(name = "MONNAIE")
    private String monnaie;
    @Column(name = "MONTANT", precision = 17, scale = 2)
    private BigDecimal montant;
    @Column(name = "CONTRE_VALEUR", precision = 17, scale = 2)
    private BigDecimal contreValeur;
    @Column(name = "COURS", precision = 17, scale = 2)
    private BigDecimal cours;
	public Long getIdRemboursement() {
		return idRemboursement;
	}
	public void setIdRemboursement(Long idRemboursement) {
		this.idRemboursement = idRemboursement;
	}
	public Long getIdBenef() {
		return idBenef;
	}
	public void setIdBenef(Long idBenef) {
		this.idBenef = idBenef;
	}
	public Long getNumUpload() {
		return numUpload;
	}
	public void setNumUpload(Long numUpload) {
		this.numUpload = numUpload;
	}
	public String getCodeOrgReal() {
		return codeOrgReal;
	}
	public void setCodeOrgReal(String codeOrgReal) {
		this.codeOrgReal = codeOrgReal;
	}
	public String getCodeAgenceUse() {
		return codeAgenceUse;
	}
	public void setCodeAgenceUse(String codeAgenceUse) {
		this.codeAgenceUse = codeAgenceUse;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getAnneeAllocation() {
		return anneeAllocation;
	}
	public void setAnneeAllocation(String anneeAllocation) {
		this.anneeAllocation = anneeAllocation;
	}
	public String getStatusRemboursement() {
		return statusRemboursement;
	}
	public void setStatusRemboursement(String statusRemboursement) {
		this.statusRemboursement = statusRemboursement;
	}
	public String getLookupKey() {
		return lookupKey;
	}
	public void setLookupKey(String lookupKey) {
		this.lookupKey = lookupKey;
	}
	public LocalDateTime getDateInsert() {
		return dateInsert;
	}
	public void setDateInsert(LocalDateTime dateInsert) {
		this.dateInsert = dateInsert;
	}
	public String getNinBeneficiaire() {
		return ninBeneficiaire;
	}
	public void setNinBeneficiaire(String ninBeneficiaire) {
		this.ninBeneficiaire = ninBeneficiaire;
	}
	public LocalDate getDateOctroiChange() {
		return dateOctroiChange;
	}
	public void setDateOctroiChange(LocalDate dateOctroiChange) {
		this.dateOctroiChange = dateOctroiChange;
	}
	public String getNomBeneficiaire() {
		return nomBeneficiaire;
	}
	public void setNomBeneficiaire(String nomBeneficiaire) {
		this.nomBeneficiaire = nomBeneficiaire;
	}
	public String getPrenomBeneficiaire() {
		return prenomBeneficiaire;
	}
	public void setPrenomBeneficiaire(String prenomBeneficiaire) {
		this.prenomBeneficiaire = prenomBeneficiaire;
	}
	public String getNumeroPassport() {
		return numeroPassport;
	}
	public void setNumeroPassport(String numeroPassport) {
		this.numeroPassport = numeroPassport;
	}
	public LocalDate getDateNaissanceBeneficiaire() {
		return dateNaissanceBeneficiaire;
	}
	public void setDateNaissanceBeneficiaire(LocalDate dateNaissanceBeneficiaire) {
		this.dateNaissanceBeneficiaire = dateNaissanceBeneficiaire;
	}
	public String getCodeMoyenTransport() {
		return codeMoyenTransport;
	}
	public void setCodeMoyenTransport(String codeMoyenTransport) {
		this.codeMoyenTransport = codeMoyenTransport;
	}
	public String getMoyenTransport() {
		return moyenTransport;
	}
	public void setMoyenTransport(String moyenTransport) {
		this.moyenTransport = moyenTransport;
	}
	public String getCodePostFrontalier() {
		return codePostFrontalier;
	}
	public void setCodePostFrontalier(String codePostFrontalier) {
		this.codePostFrontalier = codePostFrontalier;
	}
	public String getDesignationPosteFrontalier() {
		return designationPosteFrontalier;
	}
	public void setDesignationPosteFrontalier(String designationPosteFrontalier) {
		this.designationPosteFrontalier = designationPosteFrontalier;
	}
	public LocalDate getDateAllez() {
		return dateAllez;
	}
	public void setDateAllez(LocalDate dateAllez) {
		this.dateAllez = dateAllez;
	}
	public LocalDate getDateRetour() {
		return dateRetour;
	}
	public void setDateRetour(LocalDate dateRetour) {
		this.dateRetour = dateRetour;
	}
	public String getCodePaysVisiter() {
		return codePaysVisiter;
	}
	public void setCodePaysVisiter(String codePaysVisiter) {
		this.codePaysVisiter = codePaysVisiter;
	}
	public String getDesignationPays() {
		return designationPays;
	}
	public void setDesignationPays(String designationPays) {
		this.designationPays = designationPays;
	}
	public String getMonnaie() {
		return monnaie;
	}
	public void setMonnaie(String monnaie) {
		this.monnaie = monnaie;
	}
	public BigDecimal getMontant() {
		return montant;
	}
	public void setMontant(BigDecimal montant) {
		this.montant = montant;
	}
	public BigDecimal getContreValeur() {
		return contreValeur;
	}
	public void setContreValeur(BigDecimal contreValeur) {
		this.contreValeur = contreValeur;
	}
	public BigDecimal getCours() {
		return cours;
	}
	public void setCours(BigDecimal cours) {
		this.cours = cours;
	}

    // getters / setters ...
}
