package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.ReferentielFormule;
@Repository
public interface ReferentielFormuleRepo extends JpaRepository<ReferentielFormule,Integer>{

	
}
