package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.RemboursementBenefPartial;

@Repository
public interface RemboursementBenefPartialRepository extends JpaRepository<RemboursementBenefPartial, Long> {

List<RemboursementBenefPartial> findByNumUpload(Long numUpload);

List<RemboursementBenefPartial> findByNumUploadAndSuspicionFlag(Long numUpload, String suspicionFlag);
}
