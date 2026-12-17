package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Monnaie;
import dz.ba.portail.repo.MonRepo;

/*@Component
@Transactional
@SessionScope*/
@Service
@Transactional(readOnly = true)
public class MonService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1989720926771339154L;

	@Autowired
	MonRepo monRepo;
	
	public List<Monnaie> getAllMonnaie(){
		return monRepo.findAll();
	}
	
	public Monnaie findByDesignation(String mon) {
		return monRepo.findBydesignation(mon);
	}
	
	public Monnaie findByCode(String mon) {
		return monRepo.findByCode(mon);
	}
}
