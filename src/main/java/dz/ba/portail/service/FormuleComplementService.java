package dz.ba.portail.service;

import java.io.Serializable;
import java.util.Optional;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

//import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.FormulesComplement;
import dz.ba.portail.repo.FormuleComplementRepo;

/*@Component removed 15/02/26 
@Transactional(rollbackOn = Exception.class)
@SessionScoped*/

@Service
public class FormuleComplementService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6402113449308141068L;
	
	@Autowired
	FormuleComplementRepo fComplmentRepo;
	
	
	
	public Optional<FormulesComplement> getFormuleByID(Long id){
		return fComplmentRepo.findById(id);
	}
	
	public FormulesComplement saveFormuleComplement(FormulesComplement fc) {
		return fComplmentRepo.save(fc);
	}
	
	

}
