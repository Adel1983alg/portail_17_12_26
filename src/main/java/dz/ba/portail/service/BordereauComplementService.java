package dz.ba.portail.service;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.FormulesComplement;
import dz.ba.portail.repo.BordereauComplementrepo;
import dz.ba.portail.repo.IBordereauComplementCount;

/*  @Component   removed 23/02/26 
 * 
@Transactional(rollbackOn = Exception.class)
@SessionScoped*/

@Transactional(readOnly = true)
@Service
public class BordereauComplementService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -8473257122545698441L;

	@Autowired
	BordereauComplementrepo borderauComplementRepo;
	
	 @Transactional
	public BordereauComplement saveBordereauComplement(BordereauComplement bc) {
		return borderauComplementRepo.save(bc);
	}
	
	 @Transactional
	public void saveALLBordereauComplement(List<BordereauComplement> bc) {
		borderauComplementRepo.saveAll(bc);
	}
	
	  public List<BordereauComplement> getSetBordereauDateByImage(String image){
		  return borderauComplementRepo.findAllDatevaleurByImageOrderByDatevaleurAsc(image); 
		  }
	  
			/*
			 * public Set<BordereauComplement> getSetBordereauByDateAndImage(LocalDate
			 * datevaleur,String image){ return
			 * borderauComplementRepo.findAllByDatevaleurAndImage(datevaleur, image); }
			 */
	  
	  public List<BordereauComplement> getSetBordereauByDateAndImage(LocalDate datevaleur,String image){
		  return borderauComplementRepo.findAllByDatevaleurAndImage(datevaleur, image); 
		  }
	 
			/*
			 * public Set<BordereauComplement>
			 * getSetBordereauByDateAndImageAndOrgOrdonnateur(LocalDate datevaleur,String
			 * image,String orgOrdonnateur){ return borderauComplementRepo.
			 * findAllByDatevaleurAndImageAndTableUploadC_orgOrdonnateur(datevaleur,
			 * image,orgOrdonnateur); }
			 */
	  
	  public List<BordereauComplement> getSetBordereauByDateAndImageAndOrgOrdonnateur(LocalDate datevaleur,String image,String idOrganisme){
		  return borderauComplementRepo.findAllByDatevaleurAndImageAndBanque(datevaleur, image, idOrganisme); 
		  }
	  
			/*
			 * public Set<BordereauComplement>
			 * getSetBordereauByImageAndOrgOrdonnateur(String image,String orgOrdonnateur){
			 * return
			 * borderauComplementRepo.findAllByImageAndTableUploadC_orgOrdonnateur(image,
			 * orgOrdonnateur); }
			 */
	  
	  public List<BordereauComplement> getSetBordereauByImageAndOrgOrdonnateur(String image,String idOrganisme){
		  return borderauComplementRepo.findAllByImageAndBanque(image,idOrganisme); 
		  }
	  /*new bordereau complement*/
	  public List<BordereauComplement> getBordereauComplementByYearAndMonthAndImageAndOrgOrdonnateur(int year,int month,String image,String idOrganisme){
		  return borderauComplementRepo.getComplementByYearAndMonth(year, month, image, idOrganisme); 
		  }
	  
	  public List<BordereauComplement> getBordereauComplementByYearAndImageAndOrgOrdonnateur(int year,String image,String idOrganisme){
		  return borderauComplementRepo.getComplementByYearAndImageAndBanque(year, image, idOrganisme); 
		  }
	  
	  public LocalDate getMinBcByYearAndImageAndOrgOrdonnateur(int year,String image,String idOrganisme){
		  return borderauComplementRepo.getMinComplementByYearAndImageAndBanque(year, image, idOrganisme); 
		  }
	  
	  public List<BordereauComplement> getRealSetBordereauByImageAndOrgOrdonnateur(String image,String idOrganisme){
		  return borderauComplementRepo.findDistinctDateValeurByImageAndBanqueOrderByDatevaleurAsc(image,idOrganisme); 
		  }
	
	public BordereauComplement getBordereauByMinDateAndImage1(String image){
		return borderauComplementRepo.findFirstDatevaleurByImage(image);
	}
	public BordereauComplement getBordereauMinDateByImageAndOrgOrdonnateur(String image,String idOrganisme){
		return borderauComplementRepo.findFirstDatevaleurByImageAndBanqueOrderByDatevaleurAsc(image, idOrganisme);
	}
	
	public BordereauComplement getBordereauMinDateByImage1OrImage(String image,String image1){
		return borderauComplementRepo.findFirstDatevaleurByImageOrImage(image,image1);
	}
	
	public BordereauComplement getBordereauByMinDateValeurAndImage1(LocalDate datevaleur,String image){
		return borderauComplementRepo.findFirstByDatevaleurAndImage(datevaleur,image);
	}
	
	public Set<BordereauComplement> getSetBordereauDateAsc(){
		  return borderauComplementRepo.findAllByOrderByDatevaleurAsc(); 
		  }
	public List<BordereauComplement> getListBordereauDateAsc(){
		  return borderauComplementRepo.findByOrderByDatevaleurAsc(); 
		  }
	
	public Set<BordereauComplement> getSetBordereauBy2ImageDateAsc(String image,String image1){
		  return borderauComplementRepo.findAllByImageOrImageOrderByDatevaleurAsc(image, image1); 
		  }
	public List<BordereauComplement> getListBordereauBy2ImageDateAsc(String image,String image1){
		  return borderauComplementRepo.findByImageOrImageOrderByDatevaleurAsc(image, image1); 
		  }
	
			/*
			 * public Set<BordereauComplement> getSetBordereauIdAsc(){ return
			 * borderauComplementRepo.findAllByOrderByBordereauIdAsc(); }
			 */
	public Set<BordereauComplement> getSetBordereauIdAsc(String idOrganisme){
		  return borderauComplementRepo.findAllByBanqueOrderByBordereauIdAsc(idOrganisme);
		  }
	
	
			/*
			 * public List<BordereauComplement> getListBordereauIdAsc(){ return
			 * borderauComplementRepo.findAlldatevaleurByOrderByBordereauIdAsc(); }
			 */
	public List<BordereauComplement> getListBordereauIdAsc(String idOrganisme){
		  return borderauComplementRepo.findAlldatevaleurByBanqueOrderByBordereauIdAsc(idOrganisme); 
		  }
	
	public FormulesComplement getFormuleById(Long id) {
		return borderauComplementRepo.findFormulescByFormulesc_FormulesId(id);
	}
	
	public BordereauComplement getBordereauComplementById(Long id) {
		return borderauComplementRepo.findByBordereauId(id);
	}
	
	public List<IBordereauComplementCount> getCountBCByOrganisme(){
		return borderauComplementRepo.liBC();
	}
	
	
	
}
