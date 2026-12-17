package dz.ba.portail.util;

import java.math.BigDecimal;
import java.time.LocalDate;

//import lombok.Data;

//@Data
public class BeneficiaireDTO {
    private String ninBeneficiaire;
    private LocalDate dateOctroiChange;
    private String numeroPassport;
    private String nomBeneficiaire;
    private String prenomBeneficiaire;
    private LocalDate dateNaissanceBeneficiaire;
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
    private String codeAgenceUse; // <<== important, la version "plate"
    private BigDecimal cours;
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
	public String getCodeAgenceUse() {
		return codeAgenceUse;
	}
	public void setCodeAgenceUse(String codeAgenceUse) {
		this.codeAgenceUse = codeAgenceUse;
	}
	public BigDecimal getCours() {
		return cours;
	}
	public void setCours(BigDecimal cours) {
		this.cours = cours;
	}
}
