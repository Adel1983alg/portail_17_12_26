package dz.ba.portail.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BeneficiaireComparisonDTO {

    private Long idBenef;

    private String ninBeneficiaire;
    private String numeroPassport;

    private String nomBeneficiaire;
    private String prenomBeneficiaire;

    private LocalDate dateNaissanceBeneficiaire;
    private LocalDate dateOctroiChange;

    private String codeMoyenTransport;
    private String moyenTransport;

    private String codePostFrontalier;
    private String designationPosteFrontalier;

    private LocalDate dateAllez;
    private LocalDate dateRetour;

    private String codePaysVisiter;
    private String designationPays;

    private String monnaie;

    private BigDecimal montant;
    private BigDecimal contreValeur;
    private BigDecimal cours;

    private String ninTuteur;
    private String nomTuteur;
    private String prenomTuteur;
	public Long getIdBenef() {
		return idBenef;
	}
	public void setIdBenef(Long idBenef) {
		this.idBenef = idBenef;
	}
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
	public String getPrenomTuteur() {
		return prenomTuteur;
	}
	public void setPrenomTuteur(String prenomTuteur) {
		this.prenomTuteur = prenomTuteur;
	}
	public BeneficiaireComparisonDTO(Long idBenef, String ninBeneficiaire, String numeroPassport,
			String nomBeneficiaire, String prenomBeneficiaire, LocalDate dateNaissanceBeneficiaire,
			LocalDate dateOctroiChange, String codeMoyenTransport, String moyenTransport, String codePostFrontalier,
			String designationPosteFrontalier, LocalDate dateAllez, LocalDate dateRetour, String codePaysVisiter,
			String designationPays, String monnaie, BigDecimal montant, BigDecimal contreValeur, BigDecimal cours,
			String ninTuteur, String nomTuteur, String prenomTuteur) {
		super();
		this.idBenef = idBenef;
		this.ninBeneficiaire = ninBeneficiaire;
		this.numeroPassport = numeroPassport;
		this.nomBeneficiaire = nomBeneficiaire;
		this.prenomBeneficiaire = prenomBeneficiaire;
		this.dateNaissanceBeneficiaire = dateNaissanceBeneficiaire;
		this.dateOctroiChange = dateOctroiChange;
		this.codeMoyenTransport = codeMoyenTransport;
		this.moyenTransport = moyenTransport;
		this.codePostFrontalier = codePostFrontalier;
		this.designationPosteFrontalier = designationPosteFrontalier;
		this.dateAllez = dateAllez;
		this.dateRetour = dateRetour;
		this.codePaysVisiter = codePaysVisiter;
		this.designationPays = designationPays;
		this.monnaie = monnaie;
		this.montant = montant;
		this.contreValeur = contreValeur;
		this.cours = cours;
		this.ninTuteur = ninTuteur;
		this.nomTuteur = nomTuteur;
		this.prenomTuteur = prenomTuteur;
	}
	public BeneficiaireComparisonDTO(String ninBeneficiaire, String numeroPassport, String nomBeneficiaire,
			String prenomBeneficiaire, LocalDate dateNaissanceBeneficiaire, LocalDate dateOctroiChange,
			String codeMoyenTransport, String moyenTransport, String codePostFrontalier,
			String designationPosteFrontalier, LocalDate dateAllez, LocalDate dateRetour, String codePaysVisiter,
			String designationPays, String monnaie, BigDecimal montant, BigDecimal contreValeur, BigDecimal cours,
			String ninTuteur, String nomTuteur, String prenomTuteur) {
		super();
		this.ninBeneficiaire = ninBeneficiaire;
		this.numeroPassport = numeroPassport;
		this.nomBeneficiaire = nomBeneficiaire;
		this.prenomBeneficiaire = prenomBeneficiaire;
		this.dateNaissanceBeneficiaire = dateNaissanceBeneficiaire;
		this.dateOctroiChange = dateOctroiChange;
		this.codeMoyenTransport = codeMoyenTransport;
		this.moyenTransport = moyenTransport;
		this.codePostFrontalier = codePostFrontalier;
		this.designationPosteFrontalier = designationPosteFrontalier;
		this.dateAllez = dateAllez;
		this.dateRetour = dateRetour;
		this.codePaysVisiter = codePaysVisiter;
		this.designationPays = designationPays;
		this.monnaie = monnaie;
		this.montant = montant;
		this.contreValeur = contreValeur;
		this.cours = cours;
		this.ninTuteur = ninTuteur;
		this.nomTuteur = nomTuteur;
		this.prenomTuteur = prenomTuteur;
	}

   
}
