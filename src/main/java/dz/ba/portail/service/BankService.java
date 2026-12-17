package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

//import javax.transaction.Transactional;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Bank;
import dz.ba.portail.repo.BankRepo;

/*@Component   removed 22/02/26
@Transactional
@SessionScope*/  

@Service
@Transactional(readOnly = true)
public class BankService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 24689695322211898L;

	@Autowired
	BankRepo bankRepo;
	public List<Bank> getAllBank(){
		return bankRepo.findAll();
	}
}
