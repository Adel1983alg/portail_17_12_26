package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Avis;
import dz.ba.portail.model.Status;

@Repository
public interface AvisRepo extends JpaRepository<Avis, Long>{

	public List<Avis> findByUsernameAndOrganisme(String username,String organisme);
	public List<Avis> findByUsernameAndOrganismeAndStatus(String username,String organisme,Status status);
}
