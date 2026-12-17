package dz.ba.portail.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PartialMatchResult implements Serializable {
    private static final long serialVersionUID = 1L;

    // ── Données XML du bénéficiaire ──────────────────────────────────────────
    private String ninBeneficiaire;
    private String numeroPassport;
    private String nomBeneficiaire;
    private String prenomBeneficiaire;
    private LocalDate dateNaissanceBeneficiaire;
    private LocalDate dateOctroiChange;
    private BigDecimal montant;
    private String monnaie;
    private String codeAgence;

    // ── Meilleur candidat DB ─────────────────────────────────────────────────
    private Long   idBenefDb;
    private String dbNin;
    private String dbPassport;
    private String dbNom;
    private String dbPrenom;
    private LocalDate dbDateNaissance;
    private LocalDate dbDateOctroi;

    // ── Info de matching ─────────────────────────────────────────────────────
    private String       lookupKey;      // "NIN" | "PASSPORT"
    private int          matchScore;     // 0-100
    private String       matchLevel;     // "FORT" | "MOYEN" | "FAIBLE"
    private List<String> matchedFields;
    private List<String> unmatchedFields;
	public String getNinBeneficiaire() {
		return ninBeneficiaire;
	}
	public void setNinBeneficiaire(String ninBeneficiaire) {
		this.ninBeneficiaire = ninBeneficiaire;
	}
	public String getNumeroPassport() {
		return numeroPassport;
	}
	public void setNumeroPassport(String numeroPassport) {
		this.numeroPassport = numeroPassport;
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
	public LocalDate getDateNaissanceBeneficiaire() {
		return dateNaissanceBeneficiaire;
	}
	public void setDateNaissanceBeneficiaire(LocalDate dateNaissanceBeneficiaire) {
		this.dateNaissanceBeneficiaire = dateNaissanceBeneficiaire;
	}
	public LocalDate getDateOctroiChange() {
		return dateOctroiChange;
	}
	public void setDateOctroiChange(LocalDate dateOctroiChange) {
		this.dateOctroiChange = dateOctroiChange;
	}
	public BigDecimal getMontant() {
		return montant;
	}
	public void setMontant(BigDecimal montant) {
		this.montant = montant;
	}
	public String getMonnaie() {
		return monnaie;
	}
	public void setMonnaie(String monnaie) {
		this.monnaie = monnaie;
	}
	public String getCodeAgence() {
		return codeAgence;
	}
	public void setCodeAgence(String codeAgence) {
		this.codeAgence = codeAgence;
	}
	public Long getIdBenefDb() {
		return idBenefDb;
	}
	public void setIdBenefDb(Long idBenefDb) {
		this.idBenefDb = idBenefDb;
	}
	public String getDbNin() {
		return dbNin;
	}
	public void setDbNin(String dbNin) {
		this.dbNin = dbNin;
	}
	public String getDbPassport() {
		return dbPassport;
	}
	public void setDbPassport(String dbPassport) {
		this.dbPassport = dbPassport;
	}
	public String getDbNom() {
		return dbNom;
	}
	public void setDbNom(String dbNom) {
		this.dbNom = dbNom;
	}
	public String getDbPrenom() {
		return dbPrenom;
	}
	public void setDbPrenom(String dbPrenom) {
		this.dbPrenom = dbPrenom;
	}
	public LocalDate getDbDateNaissance() {
		return dbDateNaissance;
	}
	public void setDbDateNaissance(LocalDate dbDateNaissance) {
		this.dbDateNaissance = dbDateNaissance;
	}
	public LocalDate getDbDateOctroi() {
		return dbDateOctroi;
	}
	public void setDbDateOctroi(LocalDate dbDateOctroi) {
		this.dbDateOctroi = dbDateOctroi;
	}
	public String getLookupKey() {
		return lookupKey;
	}
	public void setLookupKey(String lookupKey) {
		this.lookupKey = lookupKey;
	}
	public int getMatchScore() {
		return matchScore;
	}
	public void setMatchScore(int matchScore) {
		this.matchScore = matchScore;
	}
	public String getMatchLevel() {
		return matchLevel;
	}
	public void setMatchLevel(String matchLevel) {
		this.matchLevel = matchLevel;
	}
	public List<String> getMatchedFields() {
		return matchedFields;
	}
	public void setMatchedFields(List<String> matchedFields) {
		this.matchedFields = matchedFields;
	}
	public List<String> getUnmatchedFields() {
		return unmatchedFields;
	}
	public void setUnmatchedFields(List<String> unmatchedFields) {
		this.unmatchedFields = unmatchedFields;
	}

    // getters / setters...
}