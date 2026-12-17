package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Pay;
import dz.ba.portail.repo.PaysRepo;

//@Component
//@Transactional
//@SessionScope
@Service
@Transactional(readOnly = true)
public class PayService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8840035992151173384L;

	@Autowired
	PaysRepo paysRepo;
	
	public List<Pay> getAllPays(){
		return paysRepo.findAll();
	}
}
