package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//import dz.ba.portail.model.Files;
import dz.ba.portail.model.Nature_Document;
import dz.ba.portail.repo.NatureDocRepo;

@Service
@Transactional(readOnly = true)
public class NatureDocService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1135131603328684510L;
	
	@Autowired
	NatureDocRepo nRepo;
	
	public List<Nature_Document> getAllNatureDoc(){
		return nRepo.findAll();
	}

	public boolean verifierExiste(Example<Nature_Document> example) {
		return nRepo.exists(example);
	}

	 @Transactional
	public Nature_Document saveFile(Nature_Document tr) {
		// TODO Auto-generated method stub
		return nRepo.save(tr);
	}
	
	public Nature_Document findByCode(String codeNature) {
		return nRepo.getOne(codeNature);
	}
}
