package dz.ba.portail.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.FormulesComplement;

@Repository
public interface FormuleComplementRepo extends JpaRepository<FormulesComplement, Long>{

	
}
