package dz.ba.portail.service;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Service;

//@Service
public class LoadRef {

	public <T> T loadRef(String code, JpaRepository<T, String> repo, String refName, List<String> errors) {
	    return repo.findById(code).orElseThrow(() -> 
	        new RuntimeException("Unknown " + refName + " code: " + code)
	    );
	}
	
	public <T> T getByCode(String code, JpaRepository<T, String> repo) {
        return repo.findById(code).orElse(null);
    }

}
