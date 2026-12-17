package dz.ba.portail.repo;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Organisme;


@Repository
public interface OrganismeRepo extends JpaRepository<Organisme, String>{

	public Organisme findBySetUsers_Username(String username);
	
	@Query("SELECT o FROM Organisme o " +
		       "JOIN o.setUsers u " +
		       "JOIN FETCH o.setEmailBA " +
		       "WHERE u.username = :username")
		Organisme findBySetUsers_UsernameWithEmail(@Param("username") String username);  // added 02/03/26
	
	@Query("SELECT DISTINCT o FROM Organisme o " +
		       "JOIN FETCH o.setEmailBA " +
		       "JOIN FETCH o.setUsers u " +    // ← FETCH ici aussi
		       "WHERE u.username IN :usernames")
		List<Organisme> findByUsernamesWithEmail(@Param("usernames") Set<String> usernames);
	
	@Query("SELECT o FROM Organisme o JOIN o.setUsers u JOIN FETCH o.setEmailBA WHERE u.username IN :usernames")  // added 02/03/26 for ARTS 
	List<Organisme> findByUsernamesWithEmail_old(@Param("usernames") Set<String> usernames);
	
	
	@Query("SELECT u.organisme FROM User u WHERE u.username = :username")
	Organisme findOrganismeByUsername(@Param("username") String username); // added 30/03/26 pour le chat webSocketConnection	
	public Organisme findByDirectionCollection_UserCollection_Username(String username); // *********************************************removed 30/03/26 from chat
	
	//@Query("select u from User u JOIN FETCH u.roleUser i where u.username= :username and u.status= :statu") 
    //public Organisme findDirectionCollectionByIdorganisme(String idOrganisme);
	public Organisme findDirectionCollectionByCodeNum(String idOrganisme);
    public Organisme findSetFilesOrgByCodeNum(String codeOrg);
    
    public Organisme findByOrganismename(String organismename);
    //@Query("select count(u) from Organisme u JOIN FETCH u.fileDownload i where u.codeNum = :codeOrg")
    
	/*
	 * @Query(value =
	 * "from Organisme a LEFT JOIN FETCH a.downloadFile c where a.codeNum = :id",
	 * countQuery =
	 * " select  count(*) from Organisme a left join a.downloadFile c where a.codeNum = :id"
	 * ) public List<Organisme> countDownloadFileByCodeNum(String id);
	 */    
    
	/*
	 * @Query("SELECT count(c) AS nbrBc FROM Organisme c left JOIN c.downloadFile a where c.codeNum = :codeNum"
	 * ) public OrganismeDownload countOrgFileDownload(@Param("codeNum") String
	 * codenum);
	 */
    
	/*
	 * @Query("SELECT c  FROM Organisme c JOIN FETCH c.downloadFile a where c.codeNum = :1 and a.codeNum= :2"
	 * ) public Organisme countOrgFileDownloadNew(String codeOrg,String org);
	 */
	/*
	 * @Query("select count(*) from org_downfile u  where u.codeNum= :codeOrg")
	 * public int findCountFileToDownload(String codeOrg);
	 */
	
}
