package dz.ba.portail.service;

import java.io.Serializable;
import java.util.List;


//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.springframework.web.context.annotation.SessionScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dz.ba.portail.model.ChatEvent;
import dz.ba.portail.repo.AddEventRepo;

// removed 22/02/26 @Component
//@Transactional
//@SessionScope

@Service
@Transactional(readOnly = true)
public class AddEventService implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 380338833863043203L;
	
	@Autowired
	AddEventRepo addEvRepo;
	
	 @Transactional
	public ChatEvent save(ChatEvent e) {
		return addEvRepo.save(e);
	}
	
	public List<ChatEvent> getAllByStatus(String s){
		return addEvRepo.findAllByActive(s);
	}
	
	public ChatEvent getChatByIdAndActive(Long id,String statu) {
		return addEvRepo.findByIdAndActive(id, statu);
	}
	
	public List<ChatEvent> getAllChatByIdAndActive(String statu) {
		return addEvRepo.findAllByIdAndActive(statu);
	}

}
