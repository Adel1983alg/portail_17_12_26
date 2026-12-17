package dz.ba.portail.service;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Status;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.TypeTransaction;
import dz.ba.portail.repo.TransactionBanqueRepo;

/*@Component  // removed 24/02/26
@Transactional
@SessionScoped*/

@Service
@Transactional(readOnly = true)
public class TransactionBanqueService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -8022325638198844332L;
	
	@Autowired
	TransactionBanqueRepo tBanqueRepo;
	
	@Transactional
	public TransactionBanque saveTransaction(TransactionBanque t) {
		return tBanqueRepo.save(t);
	}
	
	public List<TransactionBanque> getAll(){
		return tBanqueRepo.findAll();
	}
	
	public List<TransactionBanque> getAllByUsername(String username){
		return tBanqueRepo.findAllByCreatedBy(username);
	}
	
	public List<TransactionBanque> getAllByOrganismeId(String idorganisme){
		return tBanqueRepo.findAllByOrganismeSource_idorganisme(idorganisme);
	}

	public List<TransactionBanque> getAllByOrganismeIdAndDateAndStatus(String idorganisme,LocalDate ld,Status status){
		return tBanqueRepo.findAllByOrganismeSource_idorganismeAndDateSysBeforeAndStatus(idorganisme, ld, status);
	}

	public boolean verifierExistance(String idorganisme,String idorganisme1,String mon,TypeTransaction t,LocalDate ld,LocalDate sys,Status status) {
		return tBanqueRepo.existsByOrganisme_idorganismeAndOrganismeSource_idorganismeAndMonnaie_codeAndTypeTransactionAndDateValeurAndDateSysAndStatus(idorganisme, idorganisme1, mon, t, ld, sys, status);
	}
	
public boolean verifierExiste(Example<TransactionBanque> example) {
	return tBanqueRepo.exists(example);
}
	
    @Transactional
	public void saveAll(List<TransactionBanque> liT) {
		 tBanqueRepo.saveAll(liT);
	}
	public Page<TransactionBanque> getAllPage(Pageable pageable){
		return tBanqueRepo.findAll(pageable);
	}
	
	public Page<TransactionBanque> getAllPageExample(Example<TransactionBanque> example,Pageable pageable){
		return tBanqueRepo.findAll(example, pageable);
	}
	
	public TransactionBanque getByID(Long id) {
		return tBanqueRepo.getOne(id);
	}
	
	@Transactional
	public void remove(TransactionBanque t) {
		tBanqueRepo.delete(t);
	}
	
	@Transactional
	public void removeById(Long t) {
		tBanqueRepo.deleteById(t);
	}
}
