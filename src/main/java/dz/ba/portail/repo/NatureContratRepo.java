package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Nature_contrat;
@Repository
public interface NatureContratRepo extends JpaRepository<Nature_contrat, String>{

}
