package dz.ba.portail.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.ReferentielFormule;
import dz.ba.portail.repo.ReferentielFormuleRepo;

/*@Component  removed 15/02/26 
//@Transactional
@SessionScope*/

@Service
@Transactional(readOnly = true)
public class ReferentielformuleService {

	@Autowired
	ReferentielFormuleRepo refFormule;
	
	public List<ReferentielFormule> getRefFormule() {
		return refFormule.findAll();
	}
}
