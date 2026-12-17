package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.DTD_SCHEMA;
import dz.ba.portail.repo.DTD_SCHEMARepo;

@Service
@Transactional(readOnly = true)
public class DTD_SCHEMA_SERVICE implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 2134731980248974979L;
@Autowired
DTD_SCHEMARepo DSRepo;

public List<DTD_SCHEMA> getAllDTD_SCHEMA(){
	return DSRepo.findAll();
}

}
