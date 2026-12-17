package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.CategorieClient;

@Repository
public interface CategorieClientRepo extends JpaRepository<CategorieClient, String> {

}
