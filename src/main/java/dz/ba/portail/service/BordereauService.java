package dz.ba.portail.service;

import java.io.Serializable;
//import java.time.LocalDate;
import java.util.List;
//import java.util.Set;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.repo.BordereauRepo;

// removed 15/02/26 @Component
//@Transactional
// removed 15/02/26 @SessionScoped
@Service
@Transactional(readOnly = true)
public class BordereauService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -3793158566571387235L;
	@Autowired
	BordereauRepo bRepo;
	
	public List<Bordereau> getBordereauBytableUpload(TableUpload t){
		return bRepo.findBytableUpload(t);
	}
	
	public List<Bordereau> getAllDateBordereau(){
		return bRepo.findDistinctDatevaleurByOrderByDatevaleurAsc();
	}
	
	/*
	 * public List<Bordereau> getBordereauBytableUploadId(int t){ return
	 * bRepo.findBytableUploadId(t); }
	 */
}
