package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.BordereauInfo;
import dz.ba.portail.model.RedComplement;

@Repository
public interface RedComplementRepo extends JpaRepository<RedComplement, String>{

	public List<RedComplement> findAllByBanqueOrderByDatevaleurAsc(String banq);
	
	public RedComplement findFirstDatevaleurByBanqueOrderByDatevaleurAsc(String idOrganisme);
	
	@Query("select e from RedComplement e where year(e.datevaleur) = ?1 and e.banque= ?2 order by datevaleur")
	public List<RedComplement> getListRedByYearAndBanque(int year,String banque);  
	
	@Query("select min(datevaleur) from RedComplement e where year(e.datevaleur) = ?1 and e.banque= ?2 ")
	public LocalDate getMinRedByYearAndBanque(int year,String banque);  
	
	public List<RedComplement> findAllByDatevaleurAndBanque(LocalDate datevaleur,String idOrganisme);
}
