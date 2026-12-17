package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.StatutTransaction;

@Repository
public interface StatutTransactionRepo extends JpaRepository<StatutTransaction, String>{

}
