package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.repo.TableUploadComplementRepo;

//@Component
// removed @Transactional(rollbackOn = Exception.class)/
// removed @SessionScoped/
@Service
@Transactional(readOnly = true)  // added and all transaction in this service 24/02/26 
public class TableUploadComplementService implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Autowired
	TableUploadComplementRepo tUpComplementrepo;
	
	@Transactional
	public void saveTableComplement(TableUploadComplement t) {
		tUpComplementrepo.save(t);
	}
	
	@Transactional
	public void saveListTableComplement(List<TableUploadComplement> liT) {
		tUpComplementrepo.saveAll(liT);
	}
	
	@Transactional
	public void saveSettTableComplement(Set<TableUploadComplement> liT) {
		tUpComplementrepo.saveAll(liT);
	}
	
	
	  public List<TableUploadComplement> getAll(){ return
	  tUpComplementrepo.findAll();
	  }
	  
	  public List<TableUploadComplement> getAllByIdorganisme(String idOrganisme){ return
			  tUpComplementrepo.findAllByOrgOrdonnateur(idOrganisme);
			  }
	 
	
	public Set<TableUploadComplement> getAllTabUpByImage(String img){
		return tUpComplementrepo.findByImageOrderByDateUploadAsc(img);
	}
	
	public Set<TableUploadComplement> getAllTabUpByFormuleImage( String image,String image1){
		return tUpComplementrepo.findByBordereau_formulesc_ImageOrBordereau_formulesc_Image(image, image1);
	}
	
	public Set<BordereauComplement> getAllBordereau(String image){
		return tUpComplementrepo.findByBordereauImage(image);
	}
	
	public Set<BordereauComplement> getAllBordereauByOrangeAndPurple(String image,String image1){
		return tUpComplementrepo.findByBordereau_ImageOrBordereau_Image(image, image1);
	}
	
	public TableUploadComplement getTabUpComplement(Long bordereauId,String image) {
		return tUpComplementrepo.findByBordereau_bordereauIdAndImage(bordereauId, image);
	}
	
	@Transactional
	public void savelistUpComplement(List<TableUploadComplement > listT) {
		tUpComplementrepo.saveAll(listT);
	}
	
}
