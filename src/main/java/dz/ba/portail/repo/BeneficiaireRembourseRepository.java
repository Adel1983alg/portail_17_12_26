package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.dto.BeneficiaireProjection;
import dz.ba.portail.model.BeneficiaireRembourse;

@Repository
public interface BeneficiaireRembourseRepository extends JpaRepository<BeneficiaireRembourse, Long> {

List<BeneficiaireRembourse> findByNumUpload(Long numUpload);

boolean existsByIdBenefAndAnneeAllocationAndCodeOrgReal(Long idBenef, String anneeAllocation, String codeOrgReal);




	//── Par NIN + codeOrg + plage dates ──────────────────────────────────────────
	@Query(
	 "select " +
	 "b.idBenef as idBenef, " +
	 "b.ninBeneficiaire as ninBeneficiaire, " +
	 "b.numeroPassport as numeroPassport, " +
	 "b.nomBeneficiaire as nomBeneficiaire, " +
	 "b.prenomBeneficiaire as prenomBeneficiaire, " +
	 "b.dateNaissanceBeneficiaire as dateNaissanceBeneficiaire, " +
	 "b.dateOctroiChange as dateOctroiChange, " +
	 "b.code_org_real as code_org_real " +
	 "from Beneficiaire b " +
	 "where b.ninBeneficiaire in :nins " +
	 "and b.dateOctroiChange >= :start " +
	 "and b.dateOctroiChange < :end " +
	 "and b.code_org_real = :codeOrg"
	)
	List<BeneficiaireProjection> findProjectionForRemboursementByNin(
	 @Param("nins")    Collection<String> nins,
	 @Param("start")   LocalDate start,
	 @Param("end")     LocalDate end,
	 @Param("codeOrg") String codeOrg
	);
	
	//── Par passport + codeOrg + plage dates ─────────────────────────────────────
	@Query(
	 "select " +
	 "b.idBenef as idBenef, " +
	 "b.ninBeneficiaire as ninBeneficiaire, " +
	 "b.numeroPassport as numeroPassport, " +
	 "b.nomBeneficiaire as nomBeneficiaire, " +
	 "b.prenomBeneficiaire as prenomBeneficiaire, " +
	 "b.dateNaissanceBeneficiaire as dateNaissanceBeneficiaire, " +
	 "b.dateOctroiChange as dateOctroiChange, " +
	 "b.code_org_real as code_org_real " +
	 "from Beneficiaire b " +
	 "where b.numeroPassport in :passports " +
	 "and b.dateOctroiChange >= :start " +
	 "and b.dateOctroiChange < :end " +
	 "and b.code_org_real = :codeOrg"
	)
	List<BeneficiaireProjection> findProjectionForRemboursementByPassport(
	 @Param("passports") Collection<String> passports,
	 @Param("start")     LocalDate start,
	 @Param("end")       LocalDate end,
	 @Param("codeOrg")   String codeOrg
	);
				
			

  
   
}
