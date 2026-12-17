package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Pay;

@Repository
public interface PaysRepo extends JpaRepository<Pay,String > {

}
