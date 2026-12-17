package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.ModePaiement;

//import dz.ba.portail.model.ModePaiement;

@Repository
public interface ModePaiementRepository extends JpaRepository<ModePaiement, String>{

}
