package dz.ba.portail.service;


import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//  ************  removed 22/02/26 import javax.transaction.Transactional;

 import org.springframework.transaction.annotation.Transactional; // Le bon import
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.stereotype.Component;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.context.annotation.SessionScope;
//import org.springframework.web.context.annotation.SessionScope;

import dz.ba.portail.dto.FileLightDTO;
import dz.ba.portail.dto.UserAuthDTO;
import dz.ba.portail.dto.UserAuthProjection;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Roles;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.repo.UserRepo;

//@Named
/*@Component // removed  17/6/25
@Transactional
@SessionScope*/
@Service
//@Transactional // si on utilise @transactional de spring  (readOnly = true) // Très important pour libérer la connexion au pool

public class UserSercvice {

	
	   //@Inject
	// removed 11/02/26 @Autowired 	UserRepo uRepo;
	private final UserRepo uRepo;
	
	private final JdbcTemplate jdbcTemplate;
	
	@Value("${spring.datasource.hikari.schema:}")
	  private String dbSchema;

    // Pas besoin de @Autowired ici si tu n'as qu'un seul constructeur (Spring 4.3+)
    public UserSercvice(UserRepo uRepo, JdbcTemplate jdbcTemplate) {
        this.uRepo = uRepo;
        this.jdbcTemplate=jdbcTemplate;
    } 
	
public UserAuthDTO findUserForAuth(String username) {
    	
    	try {
    	
    	String schemaPrefix = (dbSchema != null && !dbSchema.isEmpty())   ? dbSchema + "."      : "";
			String sql =
					"SELECT u.IDUSERS, " +
							"       u.USERNAME, " +
							"       u.USERPASS, " +
							"       u.EMAIL, " +
							"       u.STATUS, " +
							"       o.ORGANISME_ABREVIATION, " +
							"       r.ROLE_ID " +
							"FROM " + schemaPrefix + "USERS u " +
							"LEFT JOIN " + schemaPrefix + "ORGANISME o " +
							"       ON o.CODE_NUM = u.CODE_ORGANISME " +
							"LEFT JOIN " + schemaPrefix + "USER_ROLES ur " +
							"       ON ur.FK_USER = u.IDUSERS " +
							"LEFT JOIN " + schemaPrefix + "ROLES r " +
							"       ON r.ROLE_ID = ur.FK_ROLES " +
							"WHERE u.USERNAME = ? " +
							"AND u.STATUS = 'ACTIVER'";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, username);

        if (rows.isEmpty()) return null;

        UserAuthDTO dto = null;
        Set<String> roles = new HashSet<>();

        for (Map<String, Object> row : rows) {

            if (dto == null) {
            	 Object idObj = row.get("IDUSERS"); // certains drivers retournent en majuscule
                 long idUser = idObj != null ? ((Number) idObj).longValue() : 0L;
            	
            	dto = new UserAuthDTO(
                    //((Number) row.get("idusers")).longValue(),
                   idUser,
                    (String) row.get("username"),
                    (String) row.get("userpass"),
                    (String) row.get("email"),
                    (String) row.get("status"),
						(String) row.get("ORGANISME_ABREVIATION")
                );
            }

            String role = (String) row.get("ROLE_ID");
            if (role != null) {
                roles.add(role);
            }
        }

        dto.setRoles(roles);
        return dto;
        
    	} catch (DataAccessException ex) {
    	    //LOGGER.error("DB error during auth", ex);
    	    throw new BadCredentialsException("login.auth.failed");
    	}
    }
    
    public UserAuthDTO findUserForAuth_without_organisme(String username) {
    	
    	try {
    	
    	String schemaPrefix = (dbSchema != null && !dbSchema.isEmpty())   ? dbSchema + "."      : "";
    	String sql =
    		    "SELECT u.IDUSERS, u.USERNAME, u.USERPASS, u.EMAIL, u.STATUS, r.ROLE_ID " +
    		    "FROM " + schemaPrefix + "USERS u " +
    		    "LEFT JOIN " + schemaPrefix + "USER_ROLES ur ON ur.FK_USER = u.IDUSERS " +
    		    "LEFT JOIN " + schemaPrefix + "ROLES r ON r.ROLE_ID = ur.FK_ROLES " +
    		    "WHERE u.USERNAME = ? " +
    		    "AND u.STATUS = 'ACTIVER'";

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, username);

        if (rows.isEmpty()) return null;

        UserAuthDTO dto = null;
        Set<String> roles = new HashSet<>();

        for (Map<String, Object> row : rows) {

            if (dto == null) {
            	 Object idObj = row.get("IDUSERS"); // certains drivers retournent en majuscule
                 long idUser = idObj != null ? ((Number) idObj).longValue() : 0L;
            	
            	dto = new UserAuthDTO(
                    //((Number) row.get("idusers")).longValue(),
                   idUser,
                    (String) row.get("username"),
                    (String) row.get("userpass"),
                    (String) row.get("email"),
                    (String) row.get("status")
                );
            }

            String role = (String) row.get("ROLE_ID");
            if (role != null) {
                roles.add(role);
            }
        }

        dto.setRoles(roles);
        return dto;
        
    	} catch (DataAccessException ex) {
    	    //LOGGER.error("DB error during auth", ex);
    	    throw new BadCredentialsException("login.auth.failed");
    	}
    }
    
    
 // Récupère user + roles en 2 requêtes SQL propres
    public UserAuthDTO findUserForAuth_Two_Request(String username) {
    	
    	String schemaPrefix = (dbSchema != null && !dbSchema.isEmpty())   ? dbSchema + "."   : "";
        String sqlUser = "SELECT u.idusers, u.username, u.userpass,u.email, u.status  FROM   users u  WHERE  u.username = ? AND    u.status   = 'ACTIVER' ";

        List<UserAuthDTO> result = jdbcTemplate.query(sqlUser,
            new Object[]{username},
            (rs, rowNum) -> new UserAuthDTO(
                rs.getLong("idusers"),
                rs.getString("username"),
                rs.getString("userpass"),
                rs.getString("email"),
                rs.getString("status")
            )
        );

        if (result.isEmpty()) return null;

        UserAuthDTO userDTO = result.get(0);

        // Roles séparément — simple et propre
       /* String sqlRoles = "SELECT r.roleId FROM   roles r  JOIN   user_roles ur ON ur.fk_roles = r.roleId  WHERE  ur.fk_user = ?";*/
        
        String sqlRoles =     "SELECT DISTINCT r.ROLE_ID " +   //  IMPORTANT
        "FROM roles r " +
        "JOIN user_roles ur ON ur.fk_roles = r.ROLE_ID " +
        "WHERE ur.fk_user = ?";
       
        Set<String> roles = new HashSet<>(jdbcTemplate.query(sqlRoles,
        	    new Object[]{userDTO.getIdUser()},
        	    (rs, rowNum) -> rs.getString("ROLE_ID")
        	));

        userDTO.setRoles(roles);
        
        
        String sqlUser_Role="SELECT u.idusers,u.username,u.userpass,u.email,u.status,r.ROLE_ID FROM users u 	LEFT JOIN user_roles ur ON ur.fk_user = u.idusers  	LEFT JOIN roles r ON r.ROLE_ID = ur.fk_roles WHERE u.username = ? AND u.status = 'ACTIVER' ";
        
        
        
        return userDTO;
    }
    
    
    @Transactional(readOnly = true)  // added 14/04/26 
    public UserAuthProjection getAuthUser(String username, Status status) {
        return uRepo.findAuthProjection(username, status);
    }

    @Transactional(readOnly = true) // added 14/04/26 
    public Set<Roles> getUserRoles(String username, Status status) {
        return uRepo.findRolesByUsername(username, status);
    }
    
    
      @Transactional(readOnly = true)
	  public List<User> getUsers() { return uRepo.findAll(); }
	  
      @Transactional(readOnly = true)
	  public User getUser(Long id) { return uRepo.getOne(id); }
	  
	  @Transactional(readOnly = true)
	  public User getUser1(String username,Status status) {
		  return uRepo.findByUsername(username,status);
	  }
	  
	  @Transactional(readOnly = true)
	  public User getUserByUsername(String username) {
		  return uRepo.findByUsernameOnly(username);
	  }
	  
	  @Transactional(readOnly = true)
	  public User getUserFilesByUsername(String username) {
		  return uRepo.findFilesByUsernameOnly(username);	  
		  
	  }
	  
	  /* added 15/04/26 pour utiliser la projection DTO dans index.xhtml a la place de findFilesByUsernameOnly */
	  @Transactional(readOnly = true)
	  public List<FileLightDTO> findUserFilesLight(String username) {
		  return uRepo.findUserFilesLight(username);	  
		  
	  }
	  
	  
	  /* added 26/02/26 */
	  @Transactional(readOnly = true)
	  public String getDirectionByUsernameAndStatus(String username, Status status) {
	      return uRepo.findDirectionByUsernameAndStatus(username, status);
	  }
	  
	  @Transactional(readOnly = true)
	  public Set<Integer> getFileIdsByUsername(String username) {
	      return uRepo.findFileIdsByUsername(username);
	  }

	  @Transactional(readOnly = true)
	  public String getDirectionByUsername(String username) {
	      return uRepo.findDirectionByUsername(username);
	  }
	  
	  /*  all added 26/02/26 pour ameliorer le schedule */
	  
	  
	  @Transactional(readOnly = true)
	  public User getUserEmailsByUsername(String username) {
		  return uRepo.findEmailByUsername(username);
	  }

	  @Transactional(readOnly = true)
	  public Organisme getOrganismeByUsername(String username) {
		  return uRepo.findIdDirection_IdOrganismeByUsername(username);
	  }
	 
	  @Transactional(readOnly = true)
	  public boolean verifierExiste(Example<User> example) {
			return uRepo.exists(example);
		}

	  @Transactional(readOnly = true)
	  public List<User> getAllByIdOrg(String idOrg){
		  return uRepo.findAllByOrganisme_CodeNum(idOrg);
	  }
	  
	  @Transactional(readOnly = true)
	  public List<User> getAllByStatus(Status status){
		  return uRepo.findAllByStatus(status);
	  }
	  
	  @Transactional(readOnly = true)  // added 25/02/26
	  public List<String> getUsernamesByStatus(Status status) {
	      return uRepo.findUsernamesByStatus(status);
	  }
	  
	  @Transactional
	  public void remove(User u) {
   	   uRepo.delete(u);
   	   
      }
	  @Transactional
	  public User add(User u) {
		 return uRepo.save(u);
	  }
	  
	  @Transactional(readOnly = true)
	  public Page<User> getPageableAll(Pageable pageable){
		  return uRepo.findAll(pageable);
	  }
	  
	  
	  @Transactional(readOnly = true)
	  public Page<User> getAllPageableByExampleAndIdOrg(Example<User> e,Pageable p){
		  return uRepo.findAll(e, p);
	  }
	  @Transactional(readOnly = true)
	  public List<User> getAllUsers() { return uRepo.findAllUsers(); }

	  @Transactional(readOnly = true)
	  public Collection<User> getUsersEmailsByUsernames(Set<String> usernames) {
			// TODO Auto-generated method stub
			return uRepo.findEmailsByUsernames(usernames);
		} 
	  
	  @Transactional(readOnly = true)
	  public List<String> getBankCodesByUsername_old(String username) {
	      return jdbcTemplate.query(
	          "SELECT CODE_BANQUE FROM portail.user_org_manage WHERE USERNAME = ?",
	          new Object[]{username},
	          (rs, rowNum) -> rs.getString("CODE_BANQUE")
	      );
	  }
	  
	  

	  @Transactional(readOnly = true)
	  public List<String> getBankCodesByUsername(String username) {
	      // Construction sécurisée du préfixe
	      String prefix = (dbSchema != null && !dbSchema.isEmpty()) ? dbSchema + "." : "";
	      System.err.println("user service db schema prefix: "+prefix);
	      String sql = "SELECT CODE_BANQUE FROM " + prefix + "user_org_manage WHERE USERNAME = ?";

	      return jdbcTemplate.query(
	          sql,
	          new Object[]{username}, // Passage du paramètre pour éviter les injections SQL
	          (rs, rowNum) -> rs.getString("CODE_BANQUE")
	      );
	  }
	/*
	 * public User findByusername(String name) { //String
	 * //sql="select *from USERS where "; return uRepo.findByusername(name); }
	 */

	public String getDbSchema() {
		return dbSchema;
	}

	public void setDbSchema(String dbSchema) {
		this.dbSchema = dbSchema;
	}
	 
}
