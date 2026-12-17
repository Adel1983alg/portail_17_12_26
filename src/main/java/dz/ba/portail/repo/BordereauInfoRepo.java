package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

//import dz.ba.portail.model.Bordereau;
//import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.BordereauInfo;

@Repository
public interface BordereauInfoRepo extends JpaRepository<BordereauInfo, Long>{

	
	@Query("SELECT b FROM BordereauInfo b WHERE b.tableUpload.numUpload IN :ids")  // added 23/02/26
	List<BordereauInfo> findAllByTableUploadIdIn(@Param("ids") List<Long> ids);
	
	
	// AVANT — non indexable
	@Query("select e from BordereauInfo e where year(e.dateValeur) = ?1 and e.idOrganisme = ?2 order by dateValeur")
	public List<BordereauInfo> getInfoByYearAndBanque(int year, String banque);

	// APRÈS — indexable  02/03/26
	@Query("select e from BordereauInfo e " +
	       "where e.dateValeur >= :start and e.dateValeur < :end " +
	       "and e.idOrganisme = :idOrganisme " +
	       "order by e.dateValeur")
	List<BordereauInfo> getInfoByYearAndBanque(
	    @Param("start")       LocalDate start,
	    @Param("end")         LocalDate end,
	    @Param("idOrganisme") String idOrganisme);
	
	
	
	
	public List<BordereauInfo> findDistinctDateValeurByOrderByDateValeurAsc();
	
	public List<BordereauInfo> findDistinctDateValeurByIdOrganismeOrderByDateValeurAsc(String idOrganisme);
	
	//public List<BordereauInfo> findDistinctDateValeurByIdOrganismeOrderByDateValeurAsc(String idOrganisme);
	
	public BordereauInfo findFirstDateValeurByIdOrganismeOrderByDateValeurAsc(String idOrganisme);
	
	
	@Query("select min(dateValeur) from BordereauInfo e where year(e.dateValeur) = ?1 and e.idOrganisme= ?2 ")
	public  LocalDate getMinInfoByYearAndBanque(int year,String banque);  
	
	public List<BordereauInfo> findAllByDateValeurAndIdOrganisme(LocalDate l,String idOrg);
	
	public List<BordereauInfo> findAllByDateReceptionAndTableUpload_NumUpload(LocalDate l,Long t);
}
