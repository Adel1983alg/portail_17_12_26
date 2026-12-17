package dz.ba.portail.repo;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Roles;

@Repository
public interface RoleRepo extends JpaRepository<Roles, String>{

	public Roles findByRoleName(String name) ;
		
	
	
}
