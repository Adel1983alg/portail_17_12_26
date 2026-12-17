package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
//import java.util.HashSet;
import java.util.List;
//import java.util.Set;
//import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
//import javax.faces.view.ViewScoped;
//import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.SessionScope;

import dz.ba.portail.chat.ChatMessage;
import dz.ba.portail.chat.ChatMessage.MessageType;
import dz.ba.portail.model.ChatEvent;
import dz.ba.portail.model.Status;
//import dz.ba.portail.model.User;
import dz.ba.portail.model.UsersEvents;
import dz.ba.portail.service.AddEventService;
import dz.ba.portail.service.UserSercvice;

@Component
//@ViewScoped  // JSF
@SessionScope  // Spring 
// @ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class EventSchedules implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1100978294084841509L;
	
	@Autowired(required = false)
	SessionMB sessionMB;
	@Autowired(required = false)
	SimpUserRegistry simp;
	
	@Autowired(required = false)
	AddEventService addEventS;
	
	@Autowired(required = false)
	UserSercvice uService;
	
	@Autowired(required = false)
	SimpMessagingTemplate simpMessagingT;
	
	private ChatEvent chatEvent;
	private String nameEvent;
	private LocalDateTime dateEventStart;
	private String description;
	ChatEvent chEvent;
	
	private List<String> userList=new ArrayList<String>();
	private String [] selectedUsers;
	
	@PostConstruct
	public void init() {
		//System.err.println("ds init events");
		
		// added 25/02/26  APRÈS — une seule requête, uniquement les usernames
		if("o".equalsIgnoreCase(sessionMB.getChat())) {
	    System.err.println("EventSchedules init chat equal  a  - o -");
			// removed 30/03/26 userList = uService.getUsernamesByStatus(Status.ACTIVER);
		}
		
	// removed 25/02/26 	List<User> liU=uService.getAllByStatus(Status.ACTIVER);
		//System.err.println("li user: "+liU.size());

	   // removed 25/02/26  userList=liU.stream().map(u->u.getUsername()).collect(Collectors.toList());
	    
		//System.err.println("user list: "+userList.size());
	}
	
	 //@MessageMapping("/Invite")
	//@javax.transaction.Transactional  removed 22/02/26 
	//@Transactional  removed 22/02/26 
	public ChatMessage save() {
		//System.err.println("ds save event");
		ChatMessage chatMessage=new ChatMessage();
		
		chEvent=new ChatEvent();
		chEvent.setActive("o");
		chEvent.setNameEvent(nameEvent);
		chEvent.setDateEventStart(dateEventStart);
		chEvent.setDateEventEnd(null);
		chEvent.setNbrUserConnected(0);
		chEvent.setNbrUserInvitation(selectedUsers.length);
		chEvent.setUserCreator(sessionMB.getCurrentUser());
		
		chEvent.setDescription(description);
		//chEvent.setUserList(new HashSet<String>(Arrays.asList(selectedUsers)));  //           Set.asList(selectedUsers));
		
		// ChatEvent chEventSave= addEventS.save(chEvent);
		
		//System.err.println("before save");
		
		List<String> liUser=new ArrayList<String>(Arrays.asList(selectedUsers));
		
		
		for(String st:liUser) {
			//System.err.println("ds save user: "+st);
			UsersEvents usE=new UsersEvents(); //(st, "n", "n");
			usE.setUserEventName(st); usE.setUserConnectedToEvent("n"); usE.setUserReceivedEvent("n");
			
			chEvent.addUserEvents(usE);
		}
		//System.err.println("after save");
		
	ChatEvent	chEventSave1= addEventS.save(chEvent);		
		
		if(chEventSave1!=null) {
			//System.err.println("after save not null");
			
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
	        String formattedDateTime = LocalDateTime.now().format(formatter);
	        
	        String dateEvent=dateEventStart.format(formatter);
	        
	        
	    	chatMessage.setTime(formattedDateTime);
	    	chatMessage.setLiUser(Arrays.asList(selectedUsers));
	    	chatMessage.setSender(sessionMB.getCurrentUser());
	    	chatMessage.setType(MessageType.EVENT);
	    	chatMessage.setContent(description+" le : "+dateEvent);
	    	chatMessage.setOrg(sessionMB.getOrg_abreviation());
	        
	    	
	    	
	        for(String s:chatMessage.getLiUser()) {
	        	//System.err.println("s send invitat event: "+s);
	        	simpMessagingT.convertAndSendToUser(s, "/queue/public", chatMessage);
	        }
	        
	        simpMessagingT.convertAndSendToUser(sessionMB.getCurrentUser(), "/queue/public", chatMessage);
	        
	     // Reset form pour la prochaine utilisation du dialog  added 26/02/26
            nameEvent = null;
            description = null;
            dateEventStart = null;
            selectedUsers = new String[0];
	        
	    	
		}else {
			//System.err.println("not saved");
			simpMessagingT.convertAndSendToUser(sessionMB.getCurrentUser(), "/queue/public", "Error: Event not added");
		}
		
		return chatMessage;
		
	}


	public ChatEvent getChatEvent() {
		return chatEvent;
	}


	public void setChatEvent(ChatEvent chatEvent) {
		this.chatEvent = chatEvent;
	}


	public String getNameEvent() {
		return nameEvent;
	}


	public void setNameEvent(String nameEvent) {
		this.nameEvent = nameEvent;
	}


	public LocalDateTime getDateEventStart() {
		return dateEventStart;
	}


	public void setDateEventStart(LocalDateTime dateEventStart) {
		this.dateEventStart = dateEventStart;
	}


	public String getDescription() {
		return description;
	}


	public void setDescription(String description) {
		this.description = description;
	}


	public List<String> getUserList() {
		if (userList == null) {

            if (!"o".equalsIgnoreCase(sessionMB.getChat())) {
                return new ArrayList<>();
            }

            if (uService != null) {
                userList = uService.getUsernamesByStatus(Status.ACTIVER);
            }
        }
		
		return userList;
	}


	public void setUserList(List<String> userList) {
		this.userList = userList;
	}


	public String[] getSelectedUsers() {
		return selectedUsers;
	}


	public void setSelectedUsers(String[] selectedUsers) {
		this.selectedUsers = selectedUsers;
	}

}
