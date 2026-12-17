package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Bank;

@Repository
public interface BankRepo extends JpaRepository<Bank, String>{

}
