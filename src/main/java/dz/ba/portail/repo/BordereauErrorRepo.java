package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.BordereauError;

@Repository
public interface BordereauErrorRepo extends JpaRepository<BordereauError, Long>{

}
