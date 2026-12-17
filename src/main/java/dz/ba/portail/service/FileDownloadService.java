package dz.ba.portail.service;

import java.util.List;

//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.DownloadFile;
import dz.ba.portail.model.Status;
import dz.ba.portail.repo.FileDownloadRepo;

/*@Component  removed 20/10/25
@Transactional
@SessionScope*/
@Service
@Transactional(readOnly = true)
public class FileDownloadService {

	@Autowired
	FileDownloadRepo fdownRepo;
	
	public int countDownloadFiles(String codeOrg, Status stat) {
	    return fdownRepo.countActiveDownloadFiles(codeOrg, stat);
	    }

	
	public List<DownloadFile> getDownloadFiles(String idOrg,Status stat) {
		// removed 21/04/26 return fdownRepo.getAllByorganisme(idOrg, stat);
		return fdownRepo.getAllByorganisme_new(idOrg, stat);
	}
	
	public List<DownloadFile> findAll() {
        return fdownRepo.findAll();
    }

	 @Transactional
    public DownloadFile save(DownloadFile df) {
        return fdownRepo.save(df);
    }

	 @Transactional
    public void delete(DownloadFile df) {
    	fdownRepo.delete(df);
    }

    public DownloadFile findById(Long id) {
        return fdownRepo.findById(id).orElse(null);
    }
}
