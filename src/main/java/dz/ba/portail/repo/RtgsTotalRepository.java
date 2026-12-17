package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dz.ba.portail.model.RtgsTotal;

public interface RtgsTotalRepository extends JpaRepository<RtgsTotal, Long> {
	
	List<RtgsTotal> findTop100ByProcessedOrderByDateDeclarationAsc(String processed);
	
	List<RtgsTotal> findByBankCodeAndDateDeclarationAndProcessed(String bankCode, LocalDate dateDeclaration, String processed);
	
	@Query("SELECT r FROM RtgsTotal r WHERE " +
		       "(r.dateDeclarationReal IN :dates OR r.dateDeclaration IN :dates) " +
		       "AND r.bankCode IN :banks")
		List<RtgsTotal> findAllByBankCodeInAndDateDeclarationIn(
		        @Param("banks") Set<String> banks,
		        @Param("dates") Set<LocalDate> dates);

	
	@Query(value =
		    "SELECT * FROM RTGS_TOTAL " +
		    "WHERE (:processed IS NULL OR PROCESSED = :processed) " +
		    "AND (:bankCode IS NULL OR BANK_CODE = :bankCode) " +
		    "AND (:startDate IS NULL OR DATE_DECLARATION >= :startDate) " +
		    "AND (:endDate IS NULL OR DATE_DECLARATION <= :endDate) " +
		    "ORDER BY DATE_DECLARATION ASC",
		    nativeQuery = true)
		List<RtgsTotal> findRtgsTotalsFlexible(
		    @Param("processed") String processed,
		    @Param("bankCode") String bankCode,
		    @Param("startDate") LocalDate startDate,
		    @Param("endDate") LocalDate endDate
		);



	
}
