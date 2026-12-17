package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.Formules;
@Repository
public interface FormulesRepo extends JpaRepository<Formules, Long>{

	public List<Formules> findByBordereau(Bordereau b);
	/* public List<Formules> findByBordereauId(Long bordereauId); */
}
