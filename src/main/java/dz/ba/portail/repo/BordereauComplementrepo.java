package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.FormulesComplement;

@Repository
public interface BordereauComplementrepo extends JpaRepository<BordereauComplement, Long> {

	//public Set<BordereauComplement> findAllDatevaleurByImageOrderByDatevaleurAsc(String image);
	public List<BordereauComplement> findAllDatevaleurByImageOrderByDatevaleurAsc(String image);
	
	
	//public Set<BordereauComplement> findAllByDatevaleurAndImage(LocalDate datevaleur,String image);
	public List<BordereauComplement> findAllByDatevaleurAndImage(LocalDate datevaleur,String image);
	
	//public Set<BordereauComplement> findAllByDatevaleurAndImageAndTableUploadC_orgOrdonnateur(LocalDate datevaleur,String image,String orgOrdonnateur);
	public List<BordereauComplement> findAllByDatevaleurAndImageAndTableUploadC_orgOrdonnateur(LocalDate datevaleur,String image,String orgOrdonnateur);
	public List<BordereauComplement> findAllByDatevaleurAndImageAndBanque(LocalDate datevaleur,String image,String idOrganisme);
	//public Set<BordereauComplement> findAllByImageAndTableUploadC_orgOrdonnateur(String image,String orgOrdonnateur);
	public List<BordereauComplement> findAllByImageAndTableUploadC_orgOrdonnateur(String image,String orgOrdonnateur);
	
	/*new bordereau complement*/
	  @Query("select e from BordereauComplement e where year(e.datevaleur) = ?1 and month(e.datevaleur) = ?2 and e.image = ?3 and e.banque= ?4 order by datevaleur")
	public  List<BordereauComplement> getComplementByYearAndMonth(int year, int month, String image, String banque);  
	public List<BordereauComplement> findAllByImageAndBanque(String image,String idOrganisme);
	public List<BordereauComplement> findDistinctDateValeurByImageAndBanqueOrderByDatevaleurAsc(String image,String idOrganisme);  // added 23/11/21 for new calendar
	
	
	@Query("select e from BordereauComplement e where year(e.datevaleur) = ?1 and e.image = ?2 and e.banque= ?3 order by datevaleur")
	public  List<BordereauComplement> getComplementByYearAndImageAndBanque(int year,String image, String banque);  
	
	@Query("select min(datevaleur) from BordereauComplement e where year(e.datevaleur) = ?1 and e.image = ?2 and e.banque= ?3 ")
	public LocalDate getMinComplementByYearAndImageAndBanque(int year,String image, String banque);  
	
	public BordereauComplement findFirstDatevaleurByImage(String image);
	public BordereauComplement findFirstDatevaleurByImageAndTableUploadC_orgOrdonnateur(String image,String orgOrdonnateur);
	public BordereauComplement findFirstDatevaleurByImageAndBanqueOrderByDatevaleurAsc(String image,String idOrganisme);
	
	public BordereauComplement findFirstDatevaleurByImageOrImage(String image,String image1);
	
	public BordereauComplement findFirstByDatevaleurAndImage(LocalDate datevaleur,String image);
	
	public Set<BordereauComplement> findAllByOrderByDatevaleurAsc();
	
	public List<BordereauComplement> findByOrderByDatevaleurAsc();
	
    public Set<BordereauComplement> findAllByImageOrImageOrderByDatevaleurAsc(String image,String image1);
	
	public List<BordereauComplement> findByImageOrImageOrderByDatevaleurAsc(String image,String image1);
	
	public Set<BordereauComplement> findAllByOrderByBordereauIdAsc();
	public Set<BordereauComplement> findAllByBanqueOrderByBordereauIdAsc(String idOrganisme);
	
	public List<BordereauComplement> findAlldatevaleurByOrderByBordereauIdAsc();
	public List<BordereauComplement> findAlldatevaleurByBanqueOrderByBordereauIdAsc(String idOrganisme);
	
	public FormulesComplement findFormulescByFormulesc_FormulesId(Long id);
	
	@Query("SELECT c.banque AS idBanque,count(c.banque) AS nbrBc FROM BordereauComplement c where c.image='o' group by c.banque")
	List<IBordereauComplementCount> liBC();
	
	public BordereauComplement findByBordereauId(Long id);
	
}
