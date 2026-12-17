package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Echeancier;

@Repository
public interface EcheanacierRepo extends JpaRepository<Echeancier, String>{

}
