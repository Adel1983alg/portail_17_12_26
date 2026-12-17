package dz.ba.portail.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.ALC_XSD_Errors;
//import dz.ba.portail.model.Declaration;

@Repository
public interface ALCXSDRepo extends JpaRepository<ALC_XSD_Errors, Long>{
	
	// Dans ALCXsdErrorsRepo
	@Query("SELECT DISTINCT a FROM ALC_XSD_Errors a " +
	       "LEFT JOIN FETCH a.errors " +
	       "WHERE a.id = :id")
	Optional<ALC_XSD_Errors> findByIdWithErrors(@Param("id") Long id);
	
}
