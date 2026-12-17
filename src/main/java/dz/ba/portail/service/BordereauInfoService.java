package dz.ba.portail.service;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//import javax.enterprise.context.SessionScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.BordereauInfo;
//import dz.ba.portail.model.TableUpload;
import dz.ba.portail.repo.BordereauInfoRepo;

// removed 15/02/26 @Component
//@Transactional
// removed 15/02/26 @SessionScoped
@Service
@Transactional(readOnly = true)  // added 23/02/26 
public class BordereauInfoService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 2389757645246509674L;
	
	@Autowired
	BordereauInfoRepo bInfoRepo;
	
	public Map<Long, List<BordereauInfo>> getBordereauInfoMapByUploadIds(List<Long> ids) {
	    return bInfoRepo.findAllByTableUploadIdIn(ids)
	        .stream()
	        .collect(Collectors.groupingBy(b -> b.getTableUpload().getNumUpload()));
	}
	
	//  Override pour l'écriture
    @Transactional
	public void saveBordereauInfoList(List<BordereauInfo> liBordereauInfo) {
		bInfoRepo.saveAll(liBordereauInfo);
	}
	
	public List<BordereauInfo> getAllBordereauInfoByIdOrganisme(String idOrganisme) {
		return bInfoRepo.findDistinctDateValeurByIdOrganismeOrderByDateValeurAsc(idOrganisme);
	}
	public List<BordereauInfo> getAllBordereauInfoByBanqueAndYear_old(int year,String idOrganisme) {
		return bInfoRepo.getInfoByYearAndBanque(year,idOrganisme);
	}
	
	// APRÈS
	public List<BordereauInfo> getAllBordereauInfoByBanqueAndYear(int year, String idOrganisme) {
	    LocalDate[] range = yearRange(year);
	    return bInfoRepo.getInfoByYearAndBanque(range[0], range[1], idOrganisme);
	}
	

	public BordereauInfo getFirstDateByOrganisme(String idOrganisme) {
		return bInfoRepo.findFirstDateValeurByIdOrganismeOrderByDateValeurAsc(idOrganisme);
	}
	
	public LocalDate getMinInfoByYearAndImageAndOrgOrdonnateur(int year,String idOrganisme){
		  return bInfoRepo.getMinInfoByYearAndBanque(year,idOrganisme); 
		  }
	
	public List<BordereauInfo> getAllByDateValAndIdOrg(LocalDate l, String idOrg){
		return bInfoRepo.findAllByDateValeurAndIdOrganisme(l, idOrg);
	}
	
	public List<BordereauInfo> getAllByDateReceptionAndTableUpId(LocalDate l, Long t){
		return bInfoRepo.findAllByDateReceptionAndTableUpload_NumUpload(l,t);
	}
	
	public List<BordereauInfo> getAllByExample(Example<BordereauInfo> example){
		return bInfoRepo.findAll(example);
	}
	
	private static LocalDate[] yearRange(int year) {
	    return new LocalDate[]{
	        LocalDate.of(year, 1, 1),
	        LocalDate.of(year + 1, 1, 1)
	    };
	}
}
