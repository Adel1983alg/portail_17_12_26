package dz.ba.portail.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import dz.ba.portail.model.Agence;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.Declaration;
import dz.ba.portail.model.Detail;

public class DeclarationXmlUtils {
	public static List<Beneficiaire> extractAllXmlBeneficiaires(Declaration declaration) {
        if (declaration == null || declaration.getDetail() == null) return Collections.emptyList();

		/*
		 * return declaration.getDetail().stream() .filter(Objects::nonNull)
		 * .flatMap(detail -> detail.getAgences().stream()) .filter(Objects::nonNull)
		 * .flatMap(agence -> agence.getBeneficiaires().stream())
		 * .collect(Collectors.toList());
		 */
        List<Beneficiaire> result = new ArrayList<>();

        for (Detail detail : declaration.getDetail()) {
            if (detail.getAgences() != null) {
                for (Agence agence : detail.getAgences()) {
                    String codeAgence = agence.getCodeAgence();
                    if (agence.getBeneficiaires() != null) {
                        for (Beneficiaire beneficiaire : agence.getBeneficiaires()) {
                            beneficiaire.setCode_agence_use(codeAgence);
                            result.add(beneficiaire);
                        }
                    }
                }
            }
        }

        return result;
    }
}
