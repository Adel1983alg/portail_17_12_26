package dz.ba.portail.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.dto.DateUploadOnly;
import dz.ba.portail.dto.UploadSearchRow;
import dz.ba.portail.model.TableUpload;
import dz.ba.portail.repo.FileUploadRepo;
//import dz.ba.portail.repo.Specification;

// removed 11/02/26 @Component
//@Transactional(rollbackFor = Exception.class)
//  removed 11/02/26  @SessionScope
@Service
@Transactional(readOnly = true)  // added 23/02/26
public class FileUploadService {

	
	
	  @Autowired 
	  FileUploadRepo fileUpRepo;
	 
	
	
	
  /*  added 23/02/26       */
						 
	  
	  public List<TableUpload> findByEnvoiInAndBankAndDateRangeWithoutBordereauInfo(Set<Integer> ids, String bank, LocalDate start, LocalDate end) {
		    return fileUpRepo.findByEnvoiInAndBankAndDateRangeWithoutBordereauInfo(ids, bank, start, end);
		}

		public List<TableUpload> findByBankAndDestAndDateRangeWithoutBordereauInfo(String bank, String dest, LocalDate start, LocalDate end) {
		    return fileUpRepo.findByBankAndDestAndDateRangeWithoutBordereauInfo(bank, dest, start, end);
		}

		public List<TableUpload> findByUserNameAndDateRangeWithoutBordereauInfo(String user, LocalDate start, LocalDate end) {
		    return fileUpRepo.findByUserNameAndDateRangeWithoutBordereauInfo(user, start, end);
		}
		
		public List<TableUpload> findByBankAndDateRangeWithoutBordereauInfo(String bank, LocalDate start, LocalDate end) {
		    return fileUpRepo.findByBankAndDateRangeWithoutBordereauInfo(bank, start, end);
		}
	  
	  public List<TableUpload> findByEnvoiInAndBankAndDateRange( Set<Integer> ids, String bank, LocalDate start, LocalDate end) {
						                               return fileUpRepo.findByEnvoiInAndBankAndDateRange(ids, bank, start, end);
						  }
					
						  public List<TableUpload> findByBankAndDestAndDateRange(  String bank, String dest, LocalDate start, LocalDate end) {
						                               return fileUpRepo.findByBankAndDestAndDateRange(bank, dest, start, end);
						  }
					
						  public List<TableUpload> findByBankAndDateRange(  String bank, LocalDate start, LocalDate end) {
						                               return fileUpRepo.findByBankAndDateRange(bank, start, end);
						  }
						  
						  public LocalDate getMaxUploadByUsername(String username) {  // added 03/05/26
							    return fileUpRepo
							        .findFirstByUsernameOrderByDateUploadDesc(username)
							        .map(DateUploadOnly::getDateUpload)
							        .orElse(null);
							}
						  //@Transactional(readOnly = true)
						  public LocalDate getMaxUploadByYearAndUsername(int year, String username) {
						      return fileUpRepo.getMaxUploadByYearAndUsername(year, username);
						  }
						  
						// FileUploadService.java

						  @Transactional(readOnly = true)
						  public List<TableUpload> findByBankAndDateRangeWithBordInfo(
						          String bank, LocalDate start, LocalDate end) {
						      return fileUpRepo.findByBankAndDateRangeWithBordInfo(bank, start, end);
						  }

						  @Transactional(readOnly = true)
						  public List<TableUpload> findByUsernameAndDateRangeWithBordInfo(
						          String username, LocalDate start, LocalDate end) {
						      return fileUpRepo.findByUsernameAndDateRangeWithBordInfo(username, start, end);
						  }
						  
						  

							public LocalDate getMaxUploadByBank(String bank) {  // added 03/05/26 
							    return fileUpRepo
							        .findFirstByBankOrderByDateUploadDesc(bank)
							        .map(DateUploadOnly::getDateUpload)
							        .orElse(null);
							}
						  public LocalDate getMaxUploadByYearAndBank(int year,String codeBank){
							     // removed 16/03/26 return fileUpRepo.getMaxUploadByYearAndBank(year, codeBank);
									    LocalDate start = LocalDate.of(year, 1, 1);
									    LocalDate end = LocalDate.of(year, 12, 31);
							    return fileUpRepo.getMaxUploadByBankAndDateRange(codeBank, start, end);
							  }
						  
						  public LocalDate getMaxUploadByYearAndDestAndBank(int year,String dest, String codeBank){
							        // removed 16/03/26 return fileUpRepo.getMaxUploadByYearAnddestAndBank(year, dest,codeBank);
							     LocalDate start = LocalDate.of(year, 1, 1);
							     LocalDate end = LocalDate.of(year, 12, 31);
							    return fileUpRepo.getMaxUploadByBankAndDestAndDateRange(codeBank, dest, start, end);
							  }
						  
						  public LocalDate getMaxUploadByYearAndBankAndFile(int year, String codeBank, Set<Integer> ids) {
							  // removed 16/03/26 return fileUpRepo.getMaxUploadByYearAndFileAndBank(year, codeBank,li); 
							    LocalDate start = LocalDate.of(year, 1, 1);
							    LocalDate end = LocalDate.of(year, 12, 31);
							    return fileUpRepo.getMaxUploadByBankAndFileAndDateRange(codeBank, ids, start, end);
							}
	  
	/*   added 23/02/26  */
						  
						  /*                         NEW 21 10 26 Agenda                     */
						  
						  /* ═══ ajout recherche agenda (21/10/26) ═══ */
							@Transactional(readOnly = true)
							public List<UploadSearchRow> searchRowsByBank_1(String bank, LocalDate since) {
								return fileUpRepo.searchRowsByBank_openCode(bank, since);
							}

							@Transactional(readOnly = true)
							public List<UploadSearchRow> searchRowsByUsername_1(String user, LocalDate since) {
								return fileUpRepo.searchRowsByUsername_openCode(user, since);
							}
							/* ═══ recherche agenda v5 ═══ */
							@Transactional(readOnly = true)
							public List<Object[]> searchRowsByBank(String bank, LocalDate since) { return fileUpRepo.searchRowsByBank(bank, since); }

							@Transactional(readOnly = true)
							public List<Object[]> searchRowsByBankAndDest(String bank, String dest, LocalDate since) { return fileUpRepo.searchRowsByBankAndDest(bank, dest, since); }

							@Transactional(readOnly = true)
							public List<Object[]> searchRowsByEnvoiInAndBank(Collection<Integer> ids, String bank, LocalDate since) { return fileUpRepo.searchRowsByEnvoiInAndBank(ids, bank, since); }

							@Transactional(readOnly = true)
							public List<Object[]> searchRowsByUsername(String user, LocalDate since) { return fileUpRepo.searchRowsByUsername(user, since); }

							@Transactional(readOnly = true)
							public List<Object[]> filesLite() { return fileUpRepo.filesLite(); }
	  
							
							/*         END AGenda 21 10 26*/
	@Transactional
	public TableUpload saveUp(TableUpload t) {
		return fileUpRepo.save(t);
	}
	
	  public TableUpload getFileUp(Long id) {
	  
		//  findById() retourne Optional — plus sûr que getOne()
		    return fileUpRepo.findById(id).orElse(null);
		    
	  //  removed 15/03/26 return fileUpRepo.getOne(id); 
	  }
	  
	  @Transactional  //  pas readOnly
	  public int updateEtatUpload(Long id, String etat, String color, String image,
	          String description, String editedBy, String validatedBy,
	          LocalDate dateValidate, LocalDate dateReject, String serviceDesc) {
	      return fileUpRepo.updateEtatUpload(id, etat, color, image,
	          description, editedBy, validatedBy, dateValidate, dateReject, serviceDesc);
	  }
	  
	  
	  public List<TableUpload> getAllFileUp(){
	  System.err.println("ds service: "+fileUpRepo.findAll().size());
	      return fileUpRepo.findAll(); 
	  }
	 
	  public List<TableUpload> getAllUpByBankAndYear(String codeBank, int year){   // added 23/02/26 
		  return fileUpRepo.findAllByBankAndYear(codeBank, year);
	  }
	  
	  public List<TableUpload> getAllUpByBank(String codeBank){
		  return fileUpRepo.findAllByBankOrderByDateUploadDesc(codeBank);
	  }
	  
	  public List<TableUpload> getAllUpByBankAndDestAndYear(String codeBank,String dest,int year){  // added 23/02/26 
		  return fileUpRepo.findAllByBankAndDestAndYear(codeBank, dest, year);
	  }
	  
	  public List<TableUpload> getAllUpByBankAndDest(String codeBank,String dest){
		  return fileUpRepo.findAllByBankAndOrgDestinataireOrderByDateUploadDesc(codeBank, dest);
	  }
	  
	  public List<TableUpload> getUploadsByYearAndUserName(int year,String username){
		  return fileUpRepo.getUploadsByYearAndUsername(year, username);
	  }
	  public List<TableUpload> getUploadsByYearAndUserNameAndCodeFile(int year,String username,String codeFile){
		  return fileUpRepo.getUploadsByYearAndUsernameAndCodeFile(year, username,codeFile);
	  }
	  
	  
	  public List<TableUpload> findAllByOrdAndDestAsc(String orgOrd,String orgDest){
		  return fileUpRepo.findAllByOrgOrdonnateurAndOrgDestinataireOrderByDateUploadAsc(orgOrd, orgDest);
	  }
	  
	  public List<TableUpload> findAllByOrdAndDestAndDate(String orgOrd,String orgDest,LocalDate dat){
		  return fileUpRepo.findAllByOrgOrdonnateurAndOrgDestinataireAndDateUpload(orgOrd, orgDest,dat);
	  }
	  
	  public List<TableUpload> findAllByOrdAndDestAndDateAndUsername(String orgOrd,String orgDest,LocalDate dat, String username){
		  return fileUpRepo.findAllByOrgOrdonnateurAndOrgDestinataireAndDateUploadAndUsername(orgOrd, orgDest,dat,username);
	  }
	  
	  public List<TableUpload> findAllByOrdOrDest(String orgOrd,String orgDest){
		  return fileUpRepo.findAllByOrgOrdonnateurOrOrgDestinataire(orgOrd, orgDest);
	  }
	  
	  // added 25/7/21
	  public List<TableUpload> findAllByOrdAndDest(String orgOrd,String orgDest){
		  return fileUpRepo.findAllByOrgOrdonnateurAndOrgDestinataire(orgOrd, orgDest);
	  }
	  
	  
	  public List<TableUpload> findAllByUsername(String username){
		  return fileUpRepo.findAllByUsernameOrderByDateUploadDesc(username);
	  }
	  
	  public TableUpload findFirstByUsername(String username){
		  return fileUpRepo.findFirstDateUploadByUsernameOrderByDateUploadDesc(username);
	  }
	  public TableUpload findFirstByUsernameAndCodeFile(String username,String codeFile){
		  return fileUpRepo.findFirstDateUploadByUsernameAndNewFilenameStartingWithOrderByDateUploadDesc(username,codeFile);
	  }
	  
	  public TableUpload findFirstByBank(String codeBank){
		  return fileUpRepo.findFirstDateUploadByBankOrderByDateUploadDesc(codeBank);
	  }
	  
	  
	  public LocalDate getMinUploadByYearAndUsername(int year,String username){
		  return fileUpRepo.getMinUploadByYearAndUsername(year, username); 
		  }
	  
	
	  
	 
	  
	  public LocalDate getMinUploadByYearAndUsernameAndCodeFile(int year,String username, String codeFile){
		  return fileUpRepo.getMinUploadByYearAndUsernameAndCodeFile(year, username,codeFile); 
		  }
	  
	  public List<TableUpload> findAllByOrdInListAndOrgDest(List<String> li,String orgDest){
		  return fileUpRepo.findAllByOrgOrdonnateurInAndOrgDestinataire(li,orgDest);
	  }
	 
	 
	 public List<String> findListFileNAmesByOrdOrDest(String orgOrd,String orgDest){
		 return fileUpRepo.getAllDistinctByOrdOrDest(orgOrd, orgDest);
	 }
	  
	  public TableUpload findFirstDateByOrdAndDest(String orgOrd,String orgDest) {
		  return fileUpRepo.findFirstDateUploadByOrgOrdonnateurAndOrgDestinataire(orgOrd, orgDest);
	  }
	  
	  public TableUpload findByfileNameAndDateAndNotEtatUp(String filename,LocalDate dateUp, String etaUp) {
		  return fileUpRepo.findByFilenameAndDateUploadAndEtatUploadNot(filename, dateUp, etaUp);
	  }
	  public TableUpload findByNewfileNameAndDateAndNotEtatUp(String filename,LocalDate dateUp, String etaUp) {
		  return fileUpRepo.findByNewFilenameAndDateUploadAndEtatUploadNot(filename, dateUp, etaUp);
	  }
	  
	  public TableUpload findTopByNewFileNameStartWith(String start) {
		  return fileUpRepo.findTopByNewFilenameStartsWithOrderByNumUploadDesc(start);
		  
	  }
	  
	  public List<TableUpload> findAllByUserFilesInListAndOrganisme(Set<Integer> li,String organisme){
		  
		  
		  
		  return fileUpRepo.findAllByEnvoiInAndBank(li,organisme);
	  }
	  
		/*
		 * public LocalDate getMaxUploadByYearAndBankAndFile(int year,String
		 * codeBank,Set<Integer>li){ return
		 * fileUpRepo.getMaxUploadByYearAndFileAndBank(year, codeBank,li); }
		 */
	 
}
