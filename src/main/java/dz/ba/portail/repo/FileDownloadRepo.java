package dz.ba.portail.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.DownloadFile;
import dz.ba.portail.model.Status;

@Repository
public interface FileDownloadRepo extends JpaRepository<DownloadFile, Long>{

	@Query("select d from DownloadFile d left JOIN FETCH d.setOrganisme i where i.codeNum= :org and d.statusFileDownload= :statu   order By d.natureDocument.codeNatureDocument,d.labelFileDownload")
	//@Query("select d from DownloadFile d left JOIN FETCH d.setOrganisme i where i.codeNum= :org and d.statusFileDownload= :statu  GROUP BY d.natureDocument ")
	public List<DownloadFile> getAllByorganisme(String org,Status statu);
	
	
	@Query("select d from DownloadFile d " +
		       "join d.setOrganisme i " +
		       "where i.codeNum = :org " +
		       "and d.statusFileDownload = :statu " +
		       "order by d.natureDocument.codeNatureDocument, d.labelFileDownload")
		public List<DownloadFile> getAllByorganisme_new(@Param("org") String org,
		                                            @Param("statu") Status statu);

	
	@Query("SELECT COUNT(df) " +
		       "FROM Organisme o JOIN o.downloadFile df " +
		       "WHERE o.codeNum = :org " +
		       "AND df.statusFileDownload = :status")
		int countActiveDownloadFiles(@Param("org") String org,
		                             @Param("status") Status status);

	
	
	
	
}
