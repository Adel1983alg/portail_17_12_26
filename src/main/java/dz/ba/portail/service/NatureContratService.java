package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Nature_contrat;
import dz.ba.portail.repo.NatureContratRepo;

/*@Component  removed 15/02/26
@Transactional
@SessionScope*/

@Service
@Transactional(readOnly = true)
public class NatureContratService implements Serializable  {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2658077889102067778L;

	@Autowired
	NatureContratRepo natureContratRepo;
	
	public List<Nature_contrat> getAllContrat(){
		return natureContratRepo.findAll();
	}
}
