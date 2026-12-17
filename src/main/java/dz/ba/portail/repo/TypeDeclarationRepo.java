package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Typedeclaration;

@Repository
public interface TypeDeclarationRepo extends JpaRepository<Typedeclaration, String>{

}
