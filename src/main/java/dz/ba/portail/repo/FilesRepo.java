package dz.ba.portail.repo;

import java.util.List;
//import java.util.Set;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import dz.ba.portail.model.Files;
import dz.ba.portail.model.Status;
//import dz.ba.portail.model.User;

@Repository
public interface FilesRepo extends JpaRepository<Files, Integer>{

	
		public Files findByFilesname(String fileName);
		
	// removed 02/03/26 	public Files findByCodeFile(String codeFile);
		// ❌ INNER JOIN — si le code fichier  n'a AUCUN mail dans setEmail → retourne null ,JOIN FETCH est un INNER JOIN — si f.setEmail est vide pour ce fichier, Hibernate ne retourne rien
		//  removed 05/03/25 @Query("SELECT f FROM Files f JOIN FETCH f.setEmail WHERE f.codeFile = :codeFile")
		// LEFT JOIN FETCH — retourne le fichier même si setEmail est vide
		@Query("SELECT f FROM Files f LEFT JOIN FETCH f.setEmail  WHERE f.codeFile = :codeFile")
		                    Files findByCodeFile(@Param("codeFile") String codeFile);
		
		@Query("SELECT f FROM Files f JOIN FETCH f.setEmail WHERE f.codeFile IN :codes")  // added for 02/03/26 for ARTS
		List<Files> findByCodesWithEmail(@Param("codes") Set<String> codes);
		
		public Files findByFilesnameAndFilestypeAndStatus(String fileName,String fileType,Status status);
		
		@Query("select f from Files f JOIN FETCH f.setOrganisme ") 
	      public List<Files> findAllFiles();
	
}
