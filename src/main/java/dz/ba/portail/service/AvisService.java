package dz.ba.portail.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.context.annotation.SessionScope;

import dz.ba.portail.model.Avis;
import dz.ba.portail.model.Status;
import dz.ba.portail.repo.AvisRepo;

/*@Component  removed 23/02/26
//@Transactional(rollbackFor = Exception.class)
@SessionScope*/

@Transactional(readOnly = true)
@Service
public class AvisService {

	@Autowired
	AvisRepo aRepo;
	
	public List<Avis> getAllByUsernameAndOrganisme(String username,String organisme){
		return aRepo.findByUsernameAndOrganisme(username, organisme);
	}
	
	public List<Avis> getAllByUsernameAndOrganismeAndStatus(String username,String organisme,Status status){
		return aRepo.findByUsernameAndOrganismeAndStatus(username, organisme,status);
	}
	
	 @Transactional
	public Avis save(Avis a) {
		return aRepo.save(a);
	}
}
