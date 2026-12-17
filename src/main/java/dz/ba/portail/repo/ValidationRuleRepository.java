package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.ValidationRuleEntity;

@Repository
public interface ValidationRuleRepository extends JpaRepository<ValidationRuleEntity, String> {
    List<ValidationRuleEntity> findAll();

	List<ValidationRuleEntity> findByStatus(String string);
}
