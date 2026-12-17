package dz.ba.portail.service;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
//import java.util.Set;
import java.util.Set;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

//import dz.ba.portail.model.Files;
import dz.ba.portail.model.Organisme;
//import dz.ba.portail.repo.OrganismeDownload;
import dz.ba.portail.repo.OrganismeRepo;

//@Component
//@Transactional
//@SessionScope
@Service
@Transactional(readOnly = true)
public class OrganismeService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6533813278324736388L;
	
	@Autowired
	OrganismeRepo oRepo;
	
	@Autowired
	private  JdbcTemplate jdbcTemplate;
	
	@Value("${spring.datasource.hikari.schema:}")
	private String dbSchema;
	
	
	@Transactional(readOnly = true)
	public List<Organisme> getAuthorizedOrganismes(String username, boolean isMetier) {
	    String prefix = (dbSchema != null && !dbSchema.isEmpty()) ? dbSchema + "." : "";
	   // System.err.println("get auth service prefix: "+prefix);
	    //System.err.println("get auth service metier: "+isMetier);
	    // Si l'utilisateur n'a pas le rôle métier, on retourne tout (logique actuelle)
	    if (!isMetier) {
	       // System.err.println("not metier");
	    	return findAllLight(prefix);
	    }

	    /* Requête optimisée : 
	       On sélectionne les organismes dont le code est dans user_org_manage pour l'utilisateur,
	       OU on sélectionne TOUT si l'utilisateur n'a aucune entrée dans user_org_manage.
	    */
	    
	    
	 // ROLE_METIER only → restricted to user_org_manage entries
	    // If no entries exist for this user → return ALL (fallback/admin case)
	    String sql =
	        "SELECT o.idorganisme, o.organismename, o.code_num, " +
	        "       o.image_large, o.image_small, o.organisme_abreviation " +
	        "FROM " + prefix + "organisme o " +
	        "WHERE o.CODE_NUM IN " +
	        "      (SELECT code_banque FROM " + prefix + "user_org_manage WHERE username = ?) " +
	        "OR NOT EXISTS " +
	        "      (SELECT 1 FROM " + prefix + "user_org_manage WHERE username = ?)";

	    return jdbcTemplate.query(sql, new Object[]{username, username}, (rs, rowNum) ->
	        mapOrganisme(rs)
	    );
	    
		/*
		 * String sql = "SELECT * FROM " + prefix + "organisme o " +
		 * "WHERE o.CODE_NUM IN (SELECT code_banque FROM " + prefix +
		 * "user_org_manage WHERE username = ?) " + "OR NOT EXISTS (SELECT 1 FROM " +
		 * prefix + "user_org_manage WHERE username = ?)";
		 * 
		 * return jdbcTemplate.query(sql, new Object[]{username, username}, (rs, rowNum)
		 * -> { Organisme o = new Organisme();
		 * o.setIdorganisme(rs.getString("idorganisme"));
		 * o.setOrganismename(rs.getString("organismename")); // removed 24/05/26
		 * o.setCodeNum(rs.getString("codeNum"));
		 * o.setCodeNum(rs.getString("code_num")); // ✅ matches DB and findAllLight
		 * o.setDirectionCollection(Collections.emptyList()); // ← prevent NPE
		 * o.setTransactionCollection(Collections.emptyList()); // ← prevent NPE // On
		 * ne remplit pas les collections (directionCollection, etc.) -> Gain de
		 * performance énorme return o; });
		 */
	}

	private List<Organisme> findAllLight(String prefix) {
	    
		return jdbcTemplate.query(
		        "SELECT idorganisme, organismename, code_num, " +
		        "       image_large, image_small, organisme_abreviation " +
		        "FROM " + prefix + "organisme",
		        (rs, rowNum) -> mapOrganisme(rs)
		    );
		
			/*
			 * return jdbcTemplate.query("SELECT * FROM " + prefix + "organisme", (rs,
			 * rowNum) -> { Organisme o = new Organisme();
			 * o.setIdorganisme(rs.getString("idorganisme"));
			 * o.setOrganismename(rs.getString("organismename"));
			 * o.setCodeNum(rs.getString("code_num"));
			 * o.setImage_large(rs.getString("image_large"));
			 * o.setImage_small(rs.getString("image_small"));
			 * o.setOrganismeAbreviation(rs.getString("ORGANISME_ABREVIATION"));
			 * //o.setOrganismename(rs.getString("ORGANISMENAME")); return o; });
			 */
	    
	}
	
	// ✅ Single mapper reused in both branches — no duplication, no inconsistency
	private Organisme mapOrganisme(ResultSet rs) throws SQLException {
	    Organisme o = new Organisme();
	    o.setIdorganisme(rs.getString("idorganisme"));
	    o.setOrganismename(rs.getString("organismename"));
	    o.setCodeNum(rs.getString("code_num"));           // ✅ consistent DB column name
	    o.setImage_large(rs.getString("image_large"));
	    o.setImage_small(rs.getString("image_small"));
	    o.setOrganismeAbreviation(rs.getString("organisme_abreviation"));
	    
	    o.setDirectionCollection(Collections.emptyList());      // ✅ prevent NPE in view
	    o.setTransactionCollection(Collections.emptyList());    // ✅ prevent NPE in view
	    o.setDownloadFile(Collections.emptyList());     // ✅ ADD — was null, causes NPE
	    o.setSetFilesOrg(new HashSet<>());              // ✅ already initialized in entity, but be explicit
	    o.setSetEmailBA(new HashSet<>());               // ✅ same
	    return o;
	}
	
	public Organisme getOrganismeByUsernameNew(String username) {
		return oRepo.findBySetUsers_UsernameWithEmail(username);    //  removed 02/03/26 findBySetUsers_Username(username);
	}
	
	
	public Organisme getOrganismeByUsername(String username) {
		// removed 30/03/26 return oRepo.findByDirectionCollection_UserCollection_Username(username);
		return oRepo.findOrganismeByUsername(username);
	}
	
	public Organisme getDirectionByOrganismeId(String IdOrganisme) {
		return oRepo.findDirectionCollectionByCodeNum(IdOrganisme); //findDirectionCollectionByIdorganisme(IdOrganisme);
	}
	
	public Organisme getFilesByOrganismeCode(String codeOrganisme) {
		return oRepo.findSetFilesOrgByCodeNum(codeOrganisme);
	}
	
	public List<Organisme> getAllOrganisme(){
		return oRepo.findAll();
	}

	
    public Page<Organisme> getPageableListOrganisme(Pageable pageable){
		
		return oRepo.findAll(pageable);
	}
    
    public boolean verifierExiste(Example<Organisme> example) {
		return oRepo.exists(example);
	}
    
    @Transactional
    public Organisme saveOrg(Organisme o) {
    	return oRepo.save(o);
    }
    
    public Organisme getOrgByCode(String code) {
    	return oRepo.findByOrganismename(code);
    }

	public Collection<Organisme> getOrganismesByUsernames(Set<String> usernames) {
		// TODO Auto-generated method stub
		return oRepo.findByUsernamesWithEmail(usernames);
	}


	public String getDbSchema() {
		return dbSchema;
	}


	public void setDbSchema(String dbSchema) {
		this.dbSchema = dbSchema;
	}
	
}
