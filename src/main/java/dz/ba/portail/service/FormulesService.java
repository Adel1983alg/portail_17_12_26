package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.Formules;
import dz.ba.portail.repo.FormulesRepo;

/*@Component  removed 23/02/26 
//@Transactional
@SessionScoped*/

@Transactional(readOnly = true)
@Service
public class FormulesService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8227390003325924354L;
	@Autowired
	FormulesRepo fRepo;
	
	public List<Formules> getFormule(Bordereau b) {
		return fRepo.findByBordereau(b);
	}
	
	/*
	 * public List<Formules> getFormuleByBordereauId(Long bordId) { return
	 * fRepo.findByBordereauId(bordId); }
	 */
	
	public Optional<Formules> getFormuleById(Long l) {
		return fRepo.findById(l);
	}
	
	 @Transactional
	public void saveFormules(Formules f) {
		fRepo.save(f);
	}
}
