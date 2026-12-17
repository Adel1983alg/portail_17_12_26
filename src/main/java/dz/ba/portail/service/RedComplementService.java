package dz.ba.portail.service;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

//import javax.enterprise.context.SessionScoped;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//import dz.ba.portail.model.BordereauComplement;
//import dz.ba.portail.model.BordereauInfo;
import dz.ba.portail.model.RedComplement;
import dz.ba.portail.repo.RedComplementRepo;

/*@Component  removed 15/02/26 
//@Transactional
@SessionScoped*/

@Service
@Transactional(readOnly = true)
public class RedComplementService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 2432139693830071184L;
	
	@Autowired
	RedComplementRepo redRepo;
	
	public List<RedComplement> getAllRedByBanque(String banque){
		return redRepo.findAllByBanqueOrderByDatevaleurAsc(banque);
	}
	
	public RedComplement getFirstDateByOrganisme(String idOrganisme) {
		return redRepo.findFirstDatevaleurByBanqueOrderByDatevaleurAsc(idOrganisme);
	}
	
	public LocalDate getMinRedByYearAndBanque(int year,String idOrganisme){
		  return redRepo.getMinRedByYearAndBanque(year, idOrganisme); 
		  }
	
	public List<RedComplement> getAllRedByYearAndBanque(int year,String banque){
		return redRepo.getListRedByYearAndBanque(year, banque);
	}
	
	public List<RedComplement> getRedByDateAndBanque(LocalDate datevaleur,String idOrganisme){
		  return redRepo.findAllByDatevaleurAndBanque(datevaleur, idOrganisme); 
		  }

}
