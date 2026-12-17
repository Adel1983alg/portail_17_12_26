package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.ErreurFile;
@Repository
public interface ErrorFileRepo extends JpaRepository<ErreurFile, Integer>{

}
