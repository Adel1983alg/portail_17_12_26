package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Bordereau;
import dz.ba.portail.model.TableUpload;
@Repository
public interface BordereauRepo extends JpaRepository<Bordereau, Long>{

	public List<Bordereau> findBytableUpload(TableUpload t);
	/* public List<Bordereau> findBytableUploadId(int tabUpId); */
	
	public List<Bordereau> findDistinctDatevaleurByOrderByDatevaleurAsc();
	
}
