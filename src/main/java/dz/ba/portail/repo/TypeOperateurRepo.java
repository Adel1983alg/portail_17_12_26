package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Typeoperateur;

@Repository
public interface TypeOperateurRepo extends JpaRepository<Typeoperateur, Integer>{

}
