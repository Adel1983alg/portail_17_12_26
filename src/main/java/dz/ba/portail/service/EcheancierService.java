package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Echeancier;
import dz.ba.portail.repo.EcheanacierRepo;

@Service
@Transactional(readOnly = true)
public class EcheancierService implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 3433093010456872549L;
	@Autowired
	EcheanacierRepo eRepo;

	public List<Echeancier> getAllEcheancier(){
		return eRepo.findAll();
	}
}
