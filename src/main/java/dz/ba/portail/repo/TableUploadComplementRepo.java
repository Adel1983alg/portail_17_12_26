package dz.ba.portail.repo;


import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.TableUploadComplement;

@Repository
public interface TableUploadComplementRepo extends JpaRepository<TableUploadComplement, Long>{

	public Set<TableUploadComplement> findByImageOrderByDateUploadAsc(String image);
	
	public Set<TableUploadComplement> findByBordereau_formulesc_ImageOrBordereau_formulesc_Image( String image,String image1);
	
	public Set<BordereauComplement>  findByBordereauImage(String image);
	
	public TableUploadComplement findByBordereau_bordereauIdAndImage(Long bordereauId,String image);

	public Set<BordereauComplement> findByBordereau_ImageOrBordereau_Image( String image,String image1);

	public List<TableUploadComplement> findAllByOrgOrdonnateur(String idOrganisme);
	
	/*
	 * @Lock(LockModeType.READ) List<User> findByLastname(String lastname);
	 */
}
