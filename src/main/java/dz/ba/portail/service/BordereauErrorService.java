package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;



import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.context.annotation.SessionScope;

import dz.ba.portail.model.BordereauError;
import dz.ba.portail.repo.BordereauErrorRepo;

/*@Component  removed 22/02/26
 * 
@SessionScope*/

@Service   // added 22/02/26
@Transactional(readOnly = true)
public class BordereauErrorService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8720508364361408569L;
	
	@Autowired
	BordereauErrorRepo bErrorRepo;
	
	 @Transactional
	public List<BordereauError> saveBordereauError(List<BordereauError> li) {
		
		return bErrorRepo.saveAll(li);
	}

}
