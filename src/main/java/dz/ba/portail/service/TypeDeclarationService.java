package dz.ba.portail.service;

import java.util.List;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Typedeclaration;
import dz.ba.portail.repo.TypeDeclarationRepo;

/*@Component  removed 15/02/26 
@Transactional
@SessionScope*/

@Service
@Transactional(readOnly = true)
public class TypeDeclarationService {

	@Autowired
	TypeDeclarationRepo typDeclaration;
	
	public List<Typedeclaration> getTypeDeclaration(){
		return typDeclaration.findAll();
	}
	
	
}
