package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Monnaie;

@Repository
public interface MonRepo extends JpaRepository<Monnaie, String>{

	public Monnaie findBydesignation(String mon);
	public Monnaie findByCode(String mon);
}
