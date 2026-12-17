package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Tuteur;

@Repository
public interface TuteurRepo extends JpaRepository<Tuteur, String> {

	Tuteur findByNinTuteur(String ninTuteur);

}
