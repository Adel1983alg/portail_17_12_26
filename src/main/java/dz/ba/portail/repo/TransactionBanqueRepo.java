package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Status;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.TypeTransaction;

@Repository
public interface TransactionBanqueRepo extends JpaRepository<TransactionBanque, Long>{

	
	public List<TransactionBanque> findAllByCreatedByAndStatus(String username,Status status);
	
	public List<TransactionBanque> findAllByCreatedBy(String username);
	
	public List<TransactionBanque> findAllByOrganismeSource_idorganisme(String idorganisme);
	
	public List<TransactionBanque> findAllByOrganismeSource_idorganismeAndDateSysBeforeAndStatus(String idorganisme,LocalDate ld,Status status);
	/* because organisme have changed from id_organisme to code*/
	//public List<TransactionBanque> findAllByOrganismeSource_CodeNumAndDateSysBeforeAndStatus(String idorganisme,LocalDate ld,Status status);
	
	boolean existsByOrganisme_idorganismeAndOrganismeSource_idorganismeAndMonnaie_codeAndTypeTransactionAndDateValeurAndDateSysAndStatus(
			String idorganisme,String idorganisme1,String mon,TypeTransaction t,LocalDate ld,LocalDate sys,Status status);
	
	
}
