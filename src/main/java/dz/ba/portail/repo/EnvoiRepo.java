package dz.ba.portail.repo;

import java.io.FileInputStream;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Envoi;
import dz.ba.portail.model.Files;

//@Repository
public interface EnvoiRepo extends JpaRepository<Envoi, Integer>{

	/*
	 * public List<Envoi> findAllByIdDirectionSource_IddirectionAndStatus(String
	 * IdDirection,String status);
	 * 
	 * public Set<Direction>
	 * findIdDirectionDestByIdDirectionSource_Iddirection(String IdDirection);
	 * 
	 * public List<Envoi>
	 * findAllByIdDirectionSource_IddirectionAndIdDirectionDest_Iddirection(String
	 * IdDirectionSource,String IdDirectionDest);
	 * 
	 * public Files findByIdFiles(Files idFile);
	 * 
	 * //public Set<Direction>
	 * findIdDirectionSourceByIdDirectionDest_Iddirection(String IdDirection);
	 * 
	 * public Set<Envoi> findIdDirectionSourceByIdDirectionDest_Iddirection(String
	 * IdDirection);
	 */
}
