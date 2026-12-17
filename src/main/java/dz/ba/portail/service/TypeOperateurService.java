package dz.ba.portail.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Typeoperateur;
import dz.ba.portail.repo.TypeOperateurRepo;


/*@Component removed 15/02/26 
@SessionScope*/

@Service
@Transactional(readOnly = true) 
public class TypeOperateurService {

	@Autowired
	TypeOperateurRepo typeOperateur;
	
	public List<Typeoperateur> getTypeOperateur(){
		return typeOperateur.findAll();
	}
}
