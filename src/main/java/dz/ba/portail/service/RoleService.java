package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;
//import java.util.Set;

//import javax.transaction.Transactional;

//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Example;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Roles;
import dz.ba.portail.repo.RoleRepo;

/*@Component removed 15/02/26 
@Transactional // Optionnel ici car findAll est souvent en lecture seule, mais utile si vous ajoutez des méthodes d'écriture
@SessionScope*/

@Service
@Transactional // added 26/03/26
public class RoleService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -767991486471101510L;

	/*  removed 15/02/26 
	 * @Autowired RoleRepo rRepo;
	 */
	private final RoleRepo rRepo;

    // Injection par constructeur (recommandé plutôt que @Autowired sur le champ)
    public RoleService(RoleRepo rRepo) {
        this.rRepo = rRepo;
    }
	
    @Transactional(readOnly = true) // added 26/03/26
	public List<Roles> getAllRoles(){
		return rRepo.findAll();
		
	}
    @Transactional(readOnly = true) // added 26/03/26
	public List<Roles> getAllRolesByIDs(Iterable<String> li){
		return rRepo.findAllById(li);
		
	}
	
    @Transactional(readOnly = true) // added 26/03/26
	public Optional<Roles> getRoleById(String id) {
		return rRepo.findById(id);
	}
	
    @Transactional(readOnly = true) // added 26/03/26
	public Roles getRoleByName(String name) {
		return rRepo.findByRoleName(name);
	}
	
}
