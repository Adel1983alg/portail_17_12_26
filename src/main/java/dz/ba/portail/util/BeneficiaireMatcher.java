package dz.ba.portail.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import dz.ba.portail.model.Beneficiaire;

public class BeneficiaireMatcher {

	public static List<Beneficiaire> findMatches(Beneficiaire xmlB, List<Beneficiaire> dbList) {
        List<Beneficiaire> matches = new ArrayList<>();

        for (Beneficiaire dbB : dbList) {
            boolean ninMatch = isNonEmpty(xmlB.getNinBeneficiaire()) &&
                xmlB.getNinBeneficiaire().equals(dbB.getNinBeneficiaire());

            boolean passportMatch = isNonEmpty(xmlB.getNumeroPassport()) &&
                xmlB.getNumeroPassport().equals(dbB.getNumeroPassport());

            boolean nameBirthMatch =
                isNonEmpty(xmlB.getNomBeneficiaire()) &&
                isNonEmpty(xmlB.getPrenomBeneficiaire()) &&
                xmlB.getNomBeneficiaire().equalsIgnoreCase(dbB.getNomBeneficiaire()) &&
                xmlB.getPrenomBeneficiaire().equalsIgnoreCase(dbB.getPrenomBeneficiaire()) &&
                Objects.equals(xmlB.getDateNaissanceBeneficiaire(), dbB.getDateNaissanceBeneficiaire());

            if (ninMatch || passportMatch || nameBirthMatch) {
                matches.add(dbB);
            }
        }

        return matches;
    }

    public static String explainMatchReason(Beneficiaire xmlB, Beneficiaire dbB) {
        if (isNonEmpty(xmlB.getNinBeneficiaire()) && xmlB.getNinBeneficiaire().equals(dbB.getNinBeneficiaire()))
            return "NIN identique. ";
        if (isNonEmpty(xmlB.getNumeroPassport()) && xmlB.getNumeroPassport().equals(dbB.getNumeroPassport()))
            return "Numéro de passeport identique. ";
        if (Objects.equals(xmlB.getDateNaissanceBeneficiaire(), dbB.getDateNaissanceBeneficiaire()))
            return "Matched by Name and Birthdate";
        return "Correspondance partielle";
    }

    private static boolean isNonEmpty(String val) {
        return val != null && !val.trim().isEmpty();
    }
}
