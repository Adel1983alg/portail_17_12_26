package dz.ba.portail.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.dto.BeneficiaireProjection;
import dz.ba.portail.model.Beneficiaire;

@Repository
public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, Long> {

	
	@Query("SELECT b FROM Beneficiaire b WHERE b.ninBeneficiaire IN :nins AND b.dateOctroiChange >= :start AND b.dateOctroiChange < :end")
	List<Beneficiaire> findByNinBeneficiaireInAndYearRange(@Param("nins") Collection<String> nins,
	                                                       @Param("start") LocalDate start,
	                                                       @Param("end") LocalDate end);
	
	@Query("SELECT b FROM Beneficiaire b WHERE b.numeroPassport IN :passports AND b.dateOctroiChange >= :start AND b.dateOctroiChange < :end")
	List<Beneficiaire> findByNumeroPassportInAndYearRange(@Param("passports") Collection<String> passports,
	                                                      @Param("start") LocalDate start,
	                                                      @Param("end") LocalDate end);


	@Query("SELECT b FROM Beneficiaire b WHERE b.ninBeneficiaire IN :nins")
	List<Beneficiaire> findByNinBeneficiaireIn(@Param("nins") Collection<String> nins);

	
	@Query("SELECT b FROM Beneficiaire b WHERE YEAR(b.dateOctroiChange) = :year")
	List<Beneficiaire> findAllBeneficiairesForYear(@Param("year") int year);
	
	/*
	 * @Query("SELECT b FROM Beneficiaire b WHERE b.statusBenef IN ('DBPARTIAL', 'DBMATCH', 'XML', 'N') AND b.dateAllez <= CURRENT_DATE"
	 * ) List<Beneficiaire> findInvalidStatusWithPastOrTodayAllezDate();
	 */
	
	@Query("SELECT b FROM Beneficiaire b WHERE b.statusBenef IN ('DBPARTIAL', 'DBMATCH', 'XML', 'N') AND b.dateAllez BETWEEN :start AND :end")
	List<Beneficiaire> findExpiringBeneficiaires(@Param("start") LocalDate start, @Param("end") LocalDate end);


	
	@Query("SELECT b FROM Beneficiaire b WHERE b.dateOctroiChange BETWEEN :startDate AND :endDate")
	List<Beneficiaire> findAllBeneficiairesForYearBetw(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	
	List<Beneficiaire> findByDateOctroiChangeBetween(LocalDate startDate, LocalDate endDate);

    
	//@Query("SELECT b.idBenef FROM Beneficiaire b " +
			//"WHERE REGEXP_LIKE(b.dateOctroiChange, '^[0-3][0-9]/[0-1][0-9]/[0-9]{4}$') " +  // Ensures format is dd/MM/yyyy  , added 10/03/25
	          // "WHERE "
	          // " AND EXTRACT(YEAR FROM TO_DATE(b.dateOctroiChange, 'dd/MM/yyyy')) = :currentYear")
	@Query("SELECT b.idBenef FROM Beneficiaire b ")
	    List<Long> findBeneficiaireIdsForYear(@Param("currentYear") int currentYear);

	
	@Query("SELECT b FROM Beneficiaire b " +
           "WHERE b.ninBeneficiaire = :ninBeneficiaire " +
           "AND EXTRACT(YEAR FROM TO_DATE(b.dateOctroiChange, 'dd/MM/yyyy')) = :currentYear")
    List<Beneficiaire> findBeneficiairesForYear(@Param("ninBeneficiaire") String ninBeneficiaire,
                                                @Param("currentYear") int currentYear);

    
    @Query("SELECT b.idBenef FROM Beneficiaire b " +
            "WHERE b.ninBeneficiaire = :ninBeneficiaire " +
            "AND EXTRACT(YEAR FROM TO_DATE(b.dateOctroiChange, 'dd/MM/yyyy')) = :currentYear")
     List<Long> findBeneficiaireIdsForYearByNin(@Param("ninBeneficiaire") String ninBeneficiaire,
                                           @Param("currentYear") int currentYear);
    
    @Query("SELECT b FROM Beneficiaire b " +
    	       "JOIN b.agence a " +
    	       "JOIN a.detail d " +
    	       "JOIN d.declaration dec " +
    	       "WHERE dec.id = :declarationId")
    	List<Beneficiaire> findByDeclarationId(@Param("declarationId") Long declarationId);
    
    @Query("SELECT SUM(b.contreValeur) FROM Beneficiaire b " +
    	       "JOIN b.agence a " +
    	       "JOIN a.detail d " +
    	       "JOIN d.declaration dec " +
    	       "WHERE dec.id IN :declarationIds")
    	BigDecimal sumContreValeurForDeclarations(@Param("declarationIds") List<Long> declarationIds);


    
		/*
		 * @Query("SELECT b FROM Beneficiaire b WHERE b.codeOrgReal = :codeBank")
		 * List<Beneficiaire> findByCodeBank(@Param("codeBank") String codeBank);
		 */
    @Query("SELECT b FROM Beneficiaire b " +
    	       "WHERE b.code_org_real = :codeOrg " +
    	       "AND ( " +
    	       "     (:nin IS NOT NULL AND b.ninBeneficiaire = :nin) " +
    	       "  OR (:passport IS NOT NULL AND b.numeroPassport = :passport) " +
    	       "  OR ( " +
    	       "        :nom IS NOT NULL AND :prenom IS NOT NULL " +
    	       "    AND LOWER(b.nomBeneficiaire) = LOWER(:nom) " +
    	       "    AND LOWER(b.prenomBeneficiaire) = LOWER(:prenom) " +
    	       "    AND b.dateNaissanceBeneficiaire = :dateNaissance " +
    	       "     ) " +
    	       ")")
    	List<Beneficiaire> searchByCodeOrgAndAttributes(
    	    @Param("codeOrg") String codeOrg,
    	    @Param("nin") String nin,
    	    @Param("passport") String passport,
    	    @Param("nom") String nom,
    	    @Param("prenom") String prenom,
    	    @Param("dateNaissance") LocalDate dateNaissance
    	);

    
    /* added for new benef projection on 11/06/26 */
    
    @Query(
    		"select " +
    		"b.idBenef as idBenef, " +

    		"b.ninBeneficiaire as ninBeneficiaire, " +
    		"b.numeroPassport as numeroPassport, " +

    		"b.nomBeneficiaire as nomBeneficiaire, " +
    		"b.prenomBeneficiaire as prenomBeneficiaire, " +

    		"b.dateNaissanceBeneficiaire as dateNaissanceBeneficiaire, " +
    		"b.dateOctroiChange as dateOctroiChange, " +

    		"b.codeMoyenTransport as codeMoyenTransport, " +
    		"b.moyenTransport as moyenTransport, " +

    		"b.codePostFrontalier as codePostFrontalier, " +
    		"b.DesignationPosteFrontalier as designationPosteFrontalier, " +

    		"b.dateAllez as dateAllez, " +
    		"b.dateRetour as dateRetour, " +

    		"b.codePaysVisiter as codePaysVisiter, " +
    		"b.designationPays as designationPays, " +

    		"b.monnaie as monnaie, " +

    		"b.montant as montant, " +
    		"b.contreValeur as contreValeur, " +
    		"b.cours as cours, " +
    		"b.code_org_real as code_org_real, " +
    		

    		"t.ninTuteur as ninTuteur, " +
    		"t.nomTuteur as nomTuteur, " +
    		"t.prenomTuteur as prenomTuteur " +

    		"from Beneficiaire b " +
    		"left join b.tuteur t " +

    		"where b.ninBeneficiaire in :nins " +
    		"and b.dateOctroiChange >= :start " +
    		"and b.dateOctroiChange < :end"
    		)
    		List<BeneficiaireProjection>
    		findProjectionByNinBeneficiaireInAndYearRange(
    		        @Param("nins") Collection<String> nins,
    		        @Param("start") LocalDate start,
    		        @Param("end") LocalDate end);
    
    
    @Query(
    		"select " +
    		"b.idBenef as idBenef, " +

    		"b.ninBeneficiaire as ninBeneficiaire, " +
    		"b.numeroPassport as numeroPassport, " +

    		"b.nomBeneficiaire as nomBeneficiaire, " +
    		"b.prenomBeneficiaire as prenomBeneficiaire, " +

    		"b.dateNaissanceBeneficiaire as dateNaissanceBeneficiaire, " +
    		"b.dateOctroiChange as dateOctroiChange, " +

    		"b.codeMoyenTransport as codeMoyenTransport, " +
    		"b.moyenTransport as moyenTransport, " +

    		"b.codePostFrontalier as codePostFrontalier, " +
    		"b.DesignationPosteFrontalier as designationPosteFrontalier, " +

    		"b.dateAllez as dateAllez, " +
    		"b.dateRetour as dateRetour, " +

    		"b.codePaysVisiter as codePaysVisiter, " +
    		"b.designationPays as designationPays, " +

    		"b.monnaie as monnaie, " +

    		"b.montant as montant, " +
    		"b.contreValeur as contreValeur, " +
    		"b.cours as cours, " +
    		
"b.code_org_real as code_org_real, " +

    		"t.ninTuteur as ninTuteur, " +
    		"t.nomTuteur as nomTuteur, " +
    		"t.prenomTuteur as prenomTuteur " +

    		"from Beneficiaire b " +
    		"left join b.tuteur t " +

    		"where b.numeroPassport in :passports " +
    		"and b.dateOctroiChange >= :start " +
    		"and b.dateOctroiChange < :end"
    		)
    		List<BeneficiaireProjection>
    		findProjectionByNumeroPassportInAndYearRange(
    		        @Param("passports") Collection<String> passports,
    		        @Param("start") LocalDate start,
    		        @Param("end") LocalDate end);
    
    
 // ── Par NIN, filtré par banque uniquement ────────────────────────────────────
    @Query(
        "select b.idBenef as idBenef, " +
        "b.ninBeneficiaire as ninBeneficiaire, " +
        "b.numeroPassport as numeroPassport, " +
        "b.nomBeneficiaire as nomBeneficiaire, " +
        "b.prenomBeneficiaire as prenomBeneficiaire, " +
        "b.dateNaissanceBeneficiaire as dateNaissanceBeneficiaire, " +
        "b.dateOctroiChange as dateOctroiChange, " +
        "b.code_org_real as code_org_real " +
        "from Beneficiaire b " +
        "where b.ninBeneficiaire in :nins " +
        "and b.code_org_real = :codeOrg"
    )
    List<BeneficiaireProjection> findForRemboursementByNin(
        @Param("nins")    Collection<String> nins,
        @Param("codeOrg") String codeOrg
    );

    // ── Par passport, filtré par banque uniquement ───────────────────────────────
    @Query(
        "select b.idBenef as idBenef, " +
        "b.ninBeneficiaire as ninBeneficiaire, " +
        "b.numeroPassport as numeroPassport, " +
        "b.nomBeneficiaire as nomBeneficiaire, " +
        "b.prenomBeneficiaire as prenomBeneficiaire, " +
        "b.dateNaissanceBeneficiaire as dateNaissanceBeneficiaire, " +
        "b.dateOctroiChange as dateOctroiChange, " +
        "b.code_org_real as code_org_real " +
        "from Beneficiaire b " +
        "where b.numeroPassport in :passports " +
        "and b.code_org_real = :codeOrg"
    )
    List<BeneficiaireProjection> findForRemboursementByPassport(
        @Param("passports") Collection<String> passports,
        @Param("codeOrg")   String codeOrg
    );

}
