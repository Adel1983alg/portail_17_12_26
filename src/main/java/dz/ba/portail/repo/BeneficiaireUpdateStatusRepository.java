package dz.ba.portail.repo;

//import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.BeneficiaireUpdateStatus;

@Repository
public interface BeneficiaireUpdateStatusRepository extends JpaRepository<BeneficiaireUpdateStatus, Long>{

	
	@Query("SELECT u FROM BeneficiaireUpdateStatus u  WHERE u.id IN :ids    AND u.dateSynchro >= :start   AND u.dateSynchro < :end ")
		List<BeneficiaireUpdateStatus> findByIdInAndDateSynchroYear(
		    @Param("ids") Collection<Long> ids,
		    @Param("start") LocalDateTime start,
		    @Param("end") LocalDateTime end
		);

}
