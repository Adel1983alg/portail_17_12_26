package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.DeclarationUpdate;

@Repository
public interface DeclarationUpdateRepo extends JpaRepository<DeclarationUpdate,Long> {

	// Retourne la dernière mise à jour pour un bénéficiaire précis d'une déclaration
    DeclarationUpdate findTopByDeclarationIdAndIdBenefOrderByDateTimeUpdateDesc( Long declarationId,  Long idBenef );

    // Si tu veux toutes les updates d’un bénéficiaire pour une déclaration (par ex. historique complet)
    //List<DeclarationUpdate> findByDeclarationIdAndIdBenefOrderByDateTimeUpdateDesc(       Long declarationId,    Long idBenef  );
}
