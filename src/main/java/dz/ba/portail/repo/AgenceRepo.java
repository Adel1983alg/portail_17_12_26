package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Agence;

@Repository
public interface AgenceRepo extends JpaRepository<Agence, Long>{

	//Agence findByCodeAgence(String codeAgence);
}
