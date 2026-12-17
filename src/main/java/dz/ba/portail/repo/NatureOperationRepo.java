package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.NatureOperation;

@Repository
public interface NatureOperationRepo extends JpaRepository<NatureOperation, String>{

}
