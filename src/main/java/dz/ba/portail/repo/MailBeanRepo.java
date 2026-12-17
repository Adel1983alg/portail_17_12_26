package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Mail_Bean;

@Repository
public interface MailBeanRepo extends JpaRepository<Mail_Bean, String>{

	// In your MailBeanRepository
	@Query("SELECT m FROM Mail_Bean m WHERE m.uses = :uses")
	List<Mail_Bean> findByUses(@Param("uses") String uses);

}
