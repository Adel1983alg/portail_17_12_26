package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.AgenceBanque;

@Repository
public interface AgenceBanqueRepository extends JpaRepository<AgenceBanque, String> {
    boolean existsByCodeAgence(String codeAgence);
    
    
}

