package dz.ba.portail.dto;



import java.math.BigDecimal;
import java.time.LocalDate;

public interface BeneficiaireProjection {

    Long getIdBenef();

    String getNinBeneficiaire();
    String getNumeroPassport();

    String getNomBeneficiaire();
    String getPrenomBeneficiaire();

    LocalDate getDateNaissanceBeneficiaire();
    LocalDate getDateOctroiChange();

    String getCodeMoyenTransport();
    String getMoyenTransport();

    String getCodePostFrontalier();
    String getDesignationPosteFrontalier();

    LocalDate getDateAllez();
    LocalDate getDateRetour();

    String getCodePaysVisiter();
    String getDesignationPays();

    String getMonnaie();

    BigDecimal getMontant();
    BigDecimal getContreValeur();
    BigDecimal getCours();
    
    String getNinTuteur();
    String getNomTuteur();
    String getPrenomTuteur();
    
    String  getCode_org_real();
}
