package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Nature_Document;

@Repository
public interface NatureDocRepo extends JpaRepository<Nature_Document, String>{

	
}
