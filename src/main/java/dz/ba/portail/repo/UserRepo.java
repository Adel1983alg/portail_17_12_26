package dz.ba.portail.repo;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.dto.FileLightDTO;
import dz.ba.portail.dto.UserAuthProjection;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Roles;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;



//@Eager
@Repository
public interface UserRepo extends JpaRepository<User, Long>{

	// removed 11/02/26 public static final EntityManager em = null;
	
        //public User findByUsername(String username);
/* all new added 
 * 
 * */
	
	
	
	// Requête 1 : Projection pure pour les infos d'authentification
	@Query("SELECT u.idUser as idUser, u.username as username, u.password as password, u.email as email, u.status as status FROM User u WHERE u.username = :username AND u.status = :statu")
	UserAuthProjection findAuthProjection(@Param("username") String username, @Param("statu") Status statu);

	// Requête 2 : Récupération des rôles uniquement
	@Query("SELECT r FROM Roles r JOIN r.user u WHERE u.username = :username AND u.status = :statu")
	Set<Roles> findRolesByUsername(@Param("username") String username, @Param("statu") Status statu);
	
	
	@Query("SELECT u FROM User u " +
	           "JOIN FETCH u.organisme o " +
	           "LEFT JOIN FETCH u.idDirection d " +
	           "WHERE u.username = :username " +
	           "AND u.status = :status")
	    User findUserForSession(@Param("username") String username,
	                            @Param("status") Status status);	
	
	@Query("SELECT u FROM User u " +
	           "JOIN FETCH u.organisme o " +
	           "WHERE u.username = :username " +
	           "AND u.status = :status")
	    User findActiveUserWithOrganisme(@Param("username") String username,
	                                     @Param("status") Status status);
	
	
	// UserRepo — remplacer la requête existante
	@Query("SELECT  DISTINCT  u FROM User u " +   //added  23/04/26  ---- > DISTINCT  Sinon :duplication User incohérence JSF bugs silencieux ?
	       "JOIN FETCH u.setFiles f " +
	       "LEFT JOIN FETCH f.natureDocument " +   // élimine le N+1
	       "LEFT JOIN FETCH f.idDirection fd " +   // NOUVEAU : fetch direction des fichiers
	       "LEFT JOIN FETCH f.idEcheancier fe " + // added 23/04/26  pour le badge et eviter aussi le n+1 sur echeancier et le left joint et surtout le fetch pour open in view
	       "WHERE u.username = :username " +
	       "ORDER BY f.filesname")
	User findFilesByUsernameOnly(@Param("username") String username);
	
	// pour remplacer findFilesByUsernameOnly dans index.xhtml
	@Query("SELECT new dz.ba.portail.dto.FileLightDTO(" +
		       "f.codeFile, f.filesname, f.calendarType, n.libNatureDocument, n.codeNatureDocument, n.descriptionNatureDocument) " +
		       "FROM User u " +
		       "JOIN u.setFiles f " +
		       "JOIN f.natureDocument n " +
		       "WHERE u.username = :username " +
		       "ORDER BY n.codeNatureDocument, f.filesname")
		List<FileLightDTO> findUserFilesLight(@Param("username") String username);
	   
	
	@Query("SELECT u FROM User u JOIN FETCH u.setEmail WHERE u.username IN :usernames")
	List<User> findEmailsByUsernames(@Param("usernames") Set<String> usernames);
	
	
	
	
       @Query("select u from User u JOIN FETCH u.roleUser i where u.username= :username and u.status= :statu") 
       public User findByUsername(String username,Status statu);
       
       @Query("select u from User u JOIN FETCH u.roleUser i where u.username= :username") 
       public User findByUsernameOnly(String username);
       
       @Query("select u from User u JOIN FETCH u.setFiles i where u.username= :username order by i.filesname") // removed fetch problem
       public User findFilesByUsernameOnly_old(String username);
       
       // remplaced by this one to get directly the user direction id without fetch  // 26/02/26
    // Retourne uniquement l'id de direction — pas de User complet, pas de roleUser
       @Query("SELECT u.idDirection.iddirection FROM User u " + "WHERE u.username = :username AND u.status = :status")
       String findDirectionByUsernameAndStatus(   @Param("username") String username, @Param("status") Status status);
       
    // Projection 1 — uniquement les idfiles  added 26/02/26 
       @Query("SELECT f.idfiles FROM User u JOIN u.setFiles f " +   "WHERE u.username = :username ORDER BY f.filesname")
       Set<Integer> findFileIdsByUsername(@Param("username") String username);

       // Projection 2 — idfiles ET idDirection en une seule requête  added 26/02/26
       @Query("SELECT u.idDirection.iddirection FROM User u " + "WHERE u.username = :username")
       String findDirectionByUsername(@Param("username") String username);
       
       //boolean existeByUsername(String username) ;
       
       public Organisme findIdDirection_IdOrganismeByUsername(String username);
      
       @Query("select u from User u JOIN FETCH u.roleUser i where u.organisme.codeNum= :codeNum")  
      public List<User> findAllByOrganisme_CodeNum(String codeNum);
      
       @Query("select u from User u where u.status= :status")     //          9/8/22
       public List<User> findAllByStatus(Status status);
       
       @Query("SELECT u.username FROM User u WHERE u.status = :status ORDER BY u.username")
       List<String> findUsernamesByStatus(@Param("status") Status status);
      
      @Query("select u from User u JOIN FETCH u.roleUser ") 
      public List<User> findAllUsers();
      
      @Query("select u from User u JOIN FETCH u.setEmail i where u.username= :username") 
      public User findEmailByUsername(String username);
      
	
   // ══════════════════════════════════════════════════════════════════════
   // RÉSUMÉ DES REQÛETES JPQL "new" — BONNES PRATIQUES
   // ══════════════════════════════════════════════════════════════════════
    
   /*
    * Quand utiliser "new" (Constructor Expression) ?
    *   → Lecture seule, pas de mise à jour des données lues
    *   → Seulement quelques champs scalaires nécessaires
    *   → La liste résultante ne sera pas persistée
    *   ✅ FileUpTabView init() → FileLightDTO : PARFAIT
    *
    * Quand utiliser l'entité complète avec JOIN FETCH ?
    *   → Les champs de l'entité sont utilisés pour construire des chemins,
    *     valider, ou persister ultérieurement
    *   → Des relations entre entités sont nécessaires (f.getIdDirection())
    *   ✅ FileUploadController init() → User avec Files et idDirection : CORRECT
    *
    * Les deux approches coexistent dans votre code — c'est la bonne architecture.
    */
}
