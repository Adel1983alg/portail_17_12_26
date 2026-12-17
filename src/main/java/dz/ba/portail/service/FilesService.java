package dz.ba.portail.service;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.Files;
import dz.ba.portail.model.Status;
import dz.ba.portail.repo.FilesRepo;

/*@Component
@Transactional(rollbackOn = Exception.class)
@SessionScoped*/

@Service
@Transactional(readOnly = true)
public class FilesService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8847626206237596965L;
	//@Autowired
	private final FilesRepo fRepo;	 
	
	//@Autowired
	private  JdbcTemplate jdbcTemplate;
	
	@Value("${spring.datasource.hikari.schema:}")
	private String dbSchema;
	
	public FilesService(FilesRepo fRepo, JdbcTemplate jdbcTemplate) {  // added 11/02/26
		//super();
		this.fRepo = fRepo;
		this.jdbcTemplate = jdbcTemplate;
		
	}
	
	 // ✅ Defined here — accessible everywhere as FilesService.FileRouteInfo
    public static class FileRouteInfo {
        public final String pathEnvoi;
        public final String idDirection;

        public FileRouteInfo(String pathEnvoi, String idDirection) {
            this.pathEnvoi    = pathEnvoi;
            this.idDirection  = idDirection;
        }
    }
	
	// In FilesService
    // ✅ new lightweight method — no JPA graph, no EAGER chain
    public FileRouteInfo getFileRouteInfo(String codeFile) {
        String prefix = (dbSchema != null && !dbSchema.isEmpty()) ? dbSchema + "." : "";
        String sql =
            "SELECT f.path_envoi, f.id_direction " +
            "FROM " + prefix + "files f " +
            "WHERE f.code_file = ?";

        List<FileRouteInfo> results = jdbcTemplate.query(
            sql,
            new Object[]{codeFile},
            (rs, rowNum) -> new FileRouteInfo(
                rs.getString("path_envoi"),
                rs.getString("id_direction")
            )
        );
        return results.isEmpty() ? new FileRouteInfo(null, null) : results.get(0);
    }
	
	
	public Files getFilesByName(String fileName) {
		return fRepo.findByFilesname(fileName);
	}
	public Files getFilesByCode(String code) {
		return fRepo.findByCodeFile(code);
	}
	
	public Files getFilesByNameAndExtentionAndStatus(String fileName,String fileType,Status status) {
		return fRepo.findByFilesnameAndFilestypeAndStatus(fileName, fileType,status);
	}
	
     public Files existsFileByName(String filename) {
    	 return fRepo.findByFilesname(filename);
     }
	
     public boolean verifierExiste(Example<Files> example) {
    		return fRepo.exists(example);
    	}
     @Transactional
     public Files saveFile(Files file) {
    	 return fRepo.save(file);
     }

     
	public List<Files> getListFiles(){
		
		return fRepo.findAllFiles();
	}
	
public Page<Files> getPageableListFiles(Pageable pageable){
		
		return fRepo.findAll(pageable);
	}
public Collection<Files> getFilesByCodesWithEmail(Set<String> fileCodes) {  // added 02/03/26  arts
	// TODO Auto-generated method stub
	return fRepo.findByCodesWithEmail(fileCodes);
}


public String getDbSchema() {
	return dbSchema;
}


public void setDbSchema(String dbSchema) {
	this.dbSchema = dbSchema;
}
	
	
}
