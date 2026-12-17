package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.TypeTransactionBank;

@Repository
public interface TypeTransactionBankRepo extends JpaRepository<TypeTransactionBank, String>{

}
