package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.DTD_SCHEMA;

@Repository
public interface DTD_SCHEMARepo extends JpaRepository<DTD_SCHEMA, String>{

}
