package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Declaration;

@Repository
public interface DeclarationRepository extends JpaRepository<Declaration, Long>{

	boolean existsByHashCode(String hashCode);  // added 25/03/26
	
	@Query("SELECT d FROM Declaration d WHERE d.hashCode = :hashCode")
	List<Declaration> findAllByHashCode(@Param("hashCode") String hashCode);
	//Optional<Declaration> findByHashCode(@Param("hashCode") String hashCode);

	List<Declaration> findByCodeBankAndDateDeclaration(String bankCode, LocalDate dateDeclaration);
	
	/*
	 * @Query("SELECT d FROM Declaration d " + "LEFT JOIN FETCH d.detail det " +
	 * "LEFT JOIN FETCH det.agences ag " + "LEFT JOIN FETCH ag.beneficiaires " +
	 * "WHERE d.id = :id") Declaration findByIdWithDetails(@Param("id") Long id);
	 */
	
	//@Query("SELECT d FROM Declaration d WHERE d.codebank = :codeBank AND d.dateDeclaration = :date")
	//List<Declaration> findByCodeBankAndDateDeclaration_op(@Param("codeBank") String codeBank, @Param("date") LocalDate date);
}
