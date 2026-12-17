package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.TransactionDeclaration;

@Repository
public interface TransactionDeclarationRepo extends JpaRepository<TransactionDeclaration,Long>{

}
