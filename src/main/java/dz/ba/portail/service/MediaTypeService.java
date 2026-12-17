package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.MediaType;
import dz.ba.portail.model.Status;
import dz.ba.portail.repo.MediaTypeRepo;

@Service
@Transactional(readOnly = true)
public class MediaTypeService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6259832862634284908L;

	@Autowired
	MediaTypeRepo mediaRepo;
	public List<MediaType> getAllMediaType(){
		return mediaRepo.findAll();
	}
	
	public List<MediaType> getAllMediaTypeByStatus(Status status){
		return mediaRepo.findAllByStatus(status);
	}
	
	public List<String> getMediaTypes(Status status){
	    return mediaRepo.findMediaTypesByStatus(status);
	}
}
