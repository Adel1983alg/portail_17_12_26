package dz.ba.portail.repo;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;


import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.dto.DateUploadOnly;
import dz.ba.portail.dto.UploadSearchRow;
//import dz.ba.portail.model.BordereauInfo;
import dz.ba.portail.model.TableUpload;

@Repository
public interface FileUploadRepo extends JpaRepository<TableUpload, Long>, JpaSpecificationExecutor<TableUpload>{
 
	
	// 16/03/26 
	@Modifying(clearAutomatically = true)
	@Query("UPDATE TableUpload t SET " +
	       "t.etatUpload = :etat, " +
	       "t.color = :color, " +
	       "t.image = :image, " +
	       "t.description = :desc, " +
	       "t.editedBy = :editedBy, " +
	       "t.validatedBy = :validatedBy, " +
	       "t.dateValidate = :dateValidate, " +
	       "t.dateReject = :dateReject, " +
	       "t.serviceErrorDescription = :serviceDesc " +
	       "WHERE t.numUpload = :id")
	int updateEtatUpload(
	    @Param("id") Long id,
	    @Param("etat") String etat,
	    @Param("color") String color,
	    @Param("image") String image,
	    @Param("desc") String description,
	    @Param("editedBy") String editedBy,
	    @Param("validatedBy") String validatedBy,
	    @Param("dateValidate") LocalDate dateValidate,
	    @Param("dateReject") LocalDate dateReject,
	    @Param("serviceDesc") String serviceDesc
	);
	/* added 23/02/26 */
	
	// 1. Pour ROLE_CONSULTFILES
	@Query("SELECT p FROM TableUpload p " +
	       "WHERE p.envoi IN :ids AND p.bank = :bank " +
	       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
	       "ORDER BY p.dateUpload")
	List<TableUpload> findByEnvoiInAndBankAndDateRangeWithoutBordereauInfo(
	    @Param("ids") Set<Integer> ids, 
	    @Param("bank") String bank, 
	    @Param("start") LocalDate start, 
	    @Param("end") LocalDate end);

	// 2. Pour les cas avec cachedDest
	@Query("SELECT p FROM TableUpload p " +
	       "WHERE p.bank = :bank AND p.orgDestinataire = :dest " +
	       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
	       "ORDER BY p.dateUpload")
	List<TableUpload> findByBankAndDestAndDateRangeWithoutBordereauInfo(
	    @Param("bank") String bank, 
	    @Param("dest") String dest, 
	    @Param("start") LocalDate start, 
	    @Param("end") LocalDate end);

	// 3. Pour le cas par défaut (par UserName)
	@Query("SELECT p FROM TableUpload p " +
	       "WHERE p.username = :user " +
	       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
	       "ORDER BY p.dateUpload")
	List<TableUpload> findByUserNameAndDateRangeWithoutBordereauInfo(
	    @Param("user") String user, 
	    @Param("start") LocalDate start, 
	    @Param("end") LocalDate end);
	
	// 4. Pour le cas par défaut (par Bank)
		@Query("SELECT p FROM TableUpload p " +
		       "WHERE p.bank = :bank " +
		       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
		       "ORDER BY p.dateUpload")
		List<TableUpload> findByBankAndDateRangeWithoutBordereauInfo(
		    @Param("bank") String bank, 
		    @Param("start") LocalDate start, 
		    @Param("end") LocalDate end);
	
	@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.bank = :bank AND year(p.dateUpload) = :year ORDER BY p.dateUpload")
		List<TableUpload> findAllByBankAndYear(@Param("bank") String bank, @Param("year") int year);

		@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.bank = :bank AND p.orgDestinataire = :dest AND year(p.dateUpload) = :year ORDER BY p.dateUpload")
		List<TableUpload> findAllByBankAndDestAndYear(@Param("bank") String bank, @Param("dest") String dest, @Param("year") int year);
	
		
		
		// FileUploadRepo.java

		// Pour ROLE_CONSULTFILES
		@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.envoi IN :ids AND p.bank = :bank " +
		       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
		       "ORDER BY p.dateUpload")
		List<TableUpload> findByEnvoiInAndBankAndDateRange(
		    @Param("ids")   Set<Integer> ids,
		    @Param("bank")  String bank,
		    @Param("start") LocalDate start,
		    @Param("end")   LocalDate end);

		// Pour rôle avec direction
		@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.bank = :bank AND p.orgDestinataire = :dest " +
		       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
		       "ORDER BY p.dateUpload")
		List<TableUpload> findByBankAndDestAndDateRange(
		    @Param("bank")  String bank,
		    @Param("dest")  String dest,
		    @Param("start") LocalDate start,
		    @Param("end")   LocalDate end);

		// Pour rôle sans direction
		@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.bank = :bank " +
		       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
		       "ORDER BY p.dateUpload")
		List<TableUpload> findByBankAndDateRange(
		    @Param("bank")  String bank,
		    @Param("start") LocalDate start,
		    @Param("end")   LocalDate end);
		
		@Query("select max(dateUpload) from TableUpload e " +
			       "where year(e.dateUpload) = ?1 and e.username = ?2")
			LocalDate getMaxUploadByYearAndUsername(int year, String username);
		
		Optional<DateUploadOnly> findFirstByUsernameOrderByDateUploadDesc(String username);
		Optional<DateUploadOnly> findFirstByBankOrderByDateUploadDesc(String bank);
		
		// FileUploadRepo.java

		// Pour bankManager — avec bordInfo déjà chargé
		@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.bank = :bank " +
		       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
		       "ORDER BY p.dateUpload")
		List<TableUpload> findByBankAndDateRangeWithBordInfo(
		    @Param("bank")  String bank,
		    @Param("start") LocalDate start,
		    @Param("end")   LocalDate end);

		// Pour username — avec bordInfo déjà chargé
		@Query("SELECT p FROM TableUpload p LEFT JOIN FETCH p.bordInfo " +
		       "WHERE p.username = :username " +
		       "AND p.dateUpload >= :start AND p.dateUpload <= :end " +
		       "ORDER BY p.dateUpload")
		List<TableUpload> findByUsernameAndDateRangeWithBordInfo(
		    @Param("username") String username,
		    @Param("start")    LocalDate start,
		    @Param("end")      LocalDate end);
		
		
		// Remplace getMaxUploadByYearAndBank
		@Query("SELECT MAX(t.dateUpload) FROM TableUpload t " +
		       "WHERE t.bank = :bank " +
		       "AND t.dateUpload >= :start AND t.dateUpload <= :end")
		LocalDate getMaxUploadByBankAndDateRange(
		    @Param("bank") String bank,
		    @Param("start") LocalDate start,
		    @Param("end") LocalDate end);

		// Remplace getMaxUploadByYearAnddestAndBank
		@Query("SELECT MAX(t.dateUpload) FROM TableUpload t " +
		       "WHERE t.bank = :bank " +
		       "AND t.orgDestinataire = :dest " +
		       "AND t.dateUpload >= :start AND t.dateUpload <= :end")
		LocalDate getMaxUploadByBankAndDestAndDateRange(
		    @Param("bank") String bank,
		    @Param("dest") String dest,
		    @Param("start") LocalDate start,
		    @Param("end") LocalDate end);

		// Remplace getMaxUploadByYearAndFileAndBank
		@Query("SELECT MAX(t.dateUpload) FROM TableUpload t " +
		       "WHERE t.bank = :bank " +
		       "AND t.envoi IN :ids " +
		       "AND t.dateUpload >= :start AND t.dateUpload <= :end")
		LocalDate getMaxUploadByBankAndFileAndDateRange(
		    @Param("bank") String bank,
		    @Param("ids") Set<Integer> ids,
		    @Param("start") LocalDate start,
		    @Param("end") LocalDate end);
		
		/* all 23/02/26 added    */
		
		
		/*               new 21 10 26 pour l'Agenda                             */
		
		/* ═══ ajout pour la recherche agenda (21/10/26) — projections, zéro entité hydratée ═══ */

		// Recherche pour un utilisateur interne : banque sélectionnée
		@Query("SELECT new dz.ba.portail.dto.UploadSearchRow(" +
		       "t.numUpload, t.dateUpload, t.filename, t.newFilename, t.envoi, t.orgDestinataire, f.filesname, f.codeFile) " +
		       "FROM TableUpload t LEFT JOIN Files f ON f.idfiles = t.envoi " +
		       "WHERE t.bank = :bank AND t.dateUpload >= :since " +
		       "ORDER BY t.dateUpload DESC")
		List<UploadSearchRow> searchRowsByBank_openCode(@Param("bank") String bank, @Param("since") LocalDate since);

		// Recherche pour un utilisateur "upload" (voit ses propres téléversements)
		@Query("SELECT new dz.ba.portail.dto.UploadSearchRow(" +
		       "t.numUpload, t.dateUpload, t.filename, t.newFilename, t.envoi, t.orgDestinataire, f.filesname, f.codeFile) " +
		       "FROM TableUpload t LEFT JOIN Files f ON f.idfiles = t.envoi " +
		       "WHERE t.username = :user AND t.dateUpload >= :since " +
		       "ORDER BY t.dateUpload DESC")
		List<UploadSearchRow> searchRowsByUsername_openCode(@Param("user") String user, @Param("since") LocalDate since);
		
		/* ═══ recherche agenda v5 : projections scalaires Claude ═══ */

		// ← findByBankAndDateRangeWithoutBordereauInfo  (rôles internes sans direction ; bankManager)
		@Query("SELECT t.numUpload, t.dateUpload, t.filename, t.newFilename, t.envoi FROM TableUpload t "
		     + "WHERE t.bank = :bank AND t.dateUpload >= :since")
		List<Object[]> searchRowsByBank(@Param("bank") String bank, @Param("since") LocalDate since);

		// ← findByBankAndDestAndDateRangeWithoutBordereauInfo  (rôles internes avec direction)
		@Query("SELECT t.numUpload, t.dateUpload, t.filename, t.newFilename, t.envoi FROM TableUpload t "
		     + "WHERE t.bank = :bank AND t.orgDestinataire = :dest AND t.dateUpload >= :since")
		List<Object[]> searchRowsByBankAndDest(@Param("bank") String bank, @Param("dest") String dest, @Param("since") LocalDate since);

		// ← findByEnvoiInAndBankAndDateRangeWithoutBordereauInfo  (ConsultFiles, ConsultBP)
		@Query("SELECT t.numUpload, t.dateUpload, t.filename, t.newFilename, t.envoi FROM TableUpload t "
		     + "WHERE t.bank = :bank AND t.envoi IN (:ids) AND t.dateUpload >= :since")
		List<Object[]> searchRowsByEnvoiInAndBank(@Param("ids") Collection<Integer> ids, @Param("bank") String bank, @Param("since") LocalDate since);

		// ← findByUsernameAndDateRange…  (rôle upload non bankManager)
		@Query("SELECT t.numUpload, t.dateUpload, t.filename, t.newFilename, t.envoi FROM TableUpload t "
		     + "WHERE t.username = :user AND t.dateUpload >= :since")
		List<Object[]> searchRowsByUsername(@Param("user") String user, @Param("since") LocalDate since);

		// petite table des rapports : id, code, nom
		@Query("SELECT f.idfiles, f.codeFile, f.filesname FROM Files f")
		List<Object[]> filesLite();
		
	     /*                   END Agenda Search                                        */
		
	@Query("SELECT p FROM TableUpload p JOIN FETCH p.bordereau WHERE p.id = (:id)")
	public List<TableUpload> getAllUp(@Param("id") int id);

	@Query("SELECT distinct filename FROM TableUpload p where p.orgOrdonnateur=(:ord) or p.orgDestinataire= (:dest)")
	public List<String> getAllDistinctByOrdOrDest(@Param("ord") String ord ,@Param ("dest") String dest);
	
	@Query("select e from TableUpload e where year(e.dateUpload) = ?1 and e.username= ?2 order by dateUpload")
	public  List<TableUpload> getUploadsByYearAndUsername(int year,String username);
	@Query("select e from TableUpload e where year(e.dateUpload) = ?1 and e.username= ?2 and e.newFilename LIKE ?3% order by dateUpload")
	public  List<TableUpload> getUploadsByYearAndUsernameAndCodeFile(int year,String username,String newFilename);
	
	@Query("select min(dateUpload) from TableUpload e where year(e.dateUpload) = ?1 and e.username= ?2 ")
	public  LocalDate getMinUploadByYearAndUsername(int year,String username); 
	
	@Query("select min(dateUpload) from TableUpload e where year(e.dateUpload) = ?1 and e.username= ?2 and e.newFilename LIKE ?3% ")
	public  LocalDate getMinUploadByYearAndUsernameAndCodeFile(int year,String username, String newFilename); 
	
	@Query("select max(dateUpload) from TableUpload e where year(e.dateUpload) = ?1 and e.orgDestinataire= ?2 and e.bank= ?3 ")
	public  LocalDate getMaxUploadByYearAnddestAndBank(int year,String dest, String bank); 
	
	@Query("select max(dateUpload) from TableUpload e where year(e.dateUpload) = ?1 and e.bank= ?2 ")
	public  LocalDate getMaxUploadByYearAndBank(int year,String bank); 	
	
	@Query("SELECT p FROM TableUpload p left JOIN FETCH p.bordInfo WHERE p.bank = :bank and p.orgDestinataire = :dest order by p.dateUpload")  //  added 6/9/22 if probleme remove
	public List<TableUpload> findAllByBankAndOrgDestinataireOrderByDateUploadDesc(String bank,String dest);
	
	@Query("SELECT p FROM TableUpload p left JOIN FETCH p.bordInfo WHERE p.username = :username order by p.dateUpload")  // added 9/8/22  --> left added 6/9/22 if probleme remove
	public List<TableUpload> findAllByUsernameOrderByDateUploadDesc(String username);  // added 30/6/21
	
	@Query("SELECT p FROM TableUpload p left JOIN FETCH p.bordInfo WHERE p.bank = :bank ")  // added 9/8/22  --> left added 6/9/22 if probleme remove
	public List<TableUpload> findAllByBankOrderByDateUploadDesc(String bank);
	
	public TableUpload findFirstDateUploadByBankOrderByDateUploadDesc(String codeBank);  // added 30/6/21 ---> OrderByDateUpload added 5/12/21

	
	public List<TableUpload> findAllByOrgOrdonnateurAndOrgDestinataireOrderByDateUploadAsc(String orgOrd,String orgDest);

    public List<TableUpload> findAllByOrgOrdonnateurAndOrgDestinataireAndDateUpload(String orgOrd,String orgDest, LocalDate dat);
    public List<TableUpload> findAllByOrgOrdonnateurAndOrgDestinataireAndDateUploadAndUsername(String orgOrd,String orgDest, LocalDate dat,String username);

    public List<TableUpload> findAllByOrgOrdonnateurOrOrgDestinataire(String orgOrd,String orgDest);
    
    public List<TableUpload> findAllByOrgOrdonnateurAndOrgDestinataire(String orgOrd,String orgDest); // added 25/7/21
    
    
    public TableUpload findFirstDateUploadByUsernameOrderByDateUploadDesc(String userName);  // added 30/6/21 ---> OrderByDateUpload added 5/12/21

    public TableUpload findFirstDateUploadByUsernameAndNewFilenameStartingWithOrderByDateUploadDesc(String userName,String newFilename);  // added 30/6/21 ---> OrderByDateUpload added 5/12/21

    
    //public List<TableUpload> findDistinctByTableUpload_FilenameAndOrgOrdonnateurOrOrgDestinataire(String orgOrd,String orgDest);
    
    public TableUpload findFirstDateUploadByOrgOrdonnateurAndOrgDestinataire(String orgOrd,String orgDest);
    
    public TableUpload findByFilenameAndDateUploadAndEtatUploadOrEtatUpload(String filename,LocalDate dateUp,String etaUp,String etaUp1);
    
    public TableUpload findByFilenameAndDateUploadAndEtatUploadNot(String filename,LocalDate dateUp,String etaUp);
    
    public TableUpload findByNewFilenameAndDateUploadAndEtatUploadNot(String filename,LocalDate dateUp,String etaUp);
    
    public TableUpload findTopByNewFilenameStartsWithOrderByNumUploadDesc(String star);

    public List<TableUpload> findAllByOrgOrdonnateurIn(List<String> li);
    
    public List<TableUpload> findAllByOrgOrdonnateurInAndOrgDestinataire(List<String> li,String orgDest);  // added 25/7/21 
    
   
    @Query("select max(dateUpload) from TableUpload e where year(e.dateUpload) = ?1 and e.bank= ?2 and e.envoi in (?3)")
	public  LocalDate getMaxUploadByYearAndFileAndBank(int year,String bank,Set<Integer> li); 	
    
    //@Query("select * from TableUpload t where SUBSTRING(t.newFilename, 1, 3) IN ?1 and t.bank =?2")
    public List<TableUpload> findAllByEnvoiInAndBank(Set<Integer> li,String org );
    
    //@Query("select * from TableUpload t where substr(t.newFilename, 1, 3) IN (?1) and t.bank = ?2")
    //public List<TableUpload> findAllByEnvoiInAndBank1(Set<String> li,String org );
}
