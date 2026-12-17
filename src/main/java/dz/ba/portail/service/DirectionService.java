package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Direction;
import dz.ba.portail.repo.DirectionRepo;

/*@Component  removed 15/02/26
@Transactional
@SessionScoped*/

@Service
@Transactional(readOnly = true)
public class DirectionService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 4658532864363631171L;
	@Autowired
	DirectionRepo dRepo;
	
	 @Transactional
	public Direction saveDirection(Direction d) {
		return dRepo.save(d);
	}
	
	public boolean existeDirection(String id) {
		return dRepo.existsById(id);
	}
	
	public Direction findOne(String id) {
		return dRepo.getOne(id);
	}
	
	public List<Direction> getAllDirection(){
		return dRepo.findAll();
	}
	
public Page<Direction> getPageableListDirection(Pageable pageable){
		
		return dRepo.findAll(pageable);
	}

public boolean verifierExiste(Example<Direction> example) {
	return dRepo.exists(example);
}
}
