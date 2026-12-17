package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.MediaType;
import dz.ba.portail.model.Status;

@Repository
public interface MediaTypeRepo extends JpaRepository<MediaType, String>{

	
	public List<MediaType> findAllByStatus(Status status);
	
	@Query("select m.mediaType from MediaType m where m.status = :status")
	List<String> findMediaTypesByStatus(Status status);
		
	
}
