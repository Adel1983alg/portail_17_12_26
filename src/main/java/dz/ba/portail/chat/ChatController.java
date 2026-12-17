package dz.ba.portail.chat;


import java.io.Serializable;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
//import java.util.Arrays;
import java.util.Collection;
//import java.util.HashSet;
import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.UUID;
import java.util.stream.Collectors;

//import javax.annotation.PostConstruct;
//import javax.enterprise.context.SessionScoped;

//import org.apache.commons.collections4.map.HashedMap;
//import org.ocpsoft.rewrite.annotation.RequestAction;
//import org.ocpsoft.rewrite.faces.annotation.Deferred;
//import org.ocpsoft.rewrite.faces.annotation.IgnorePostback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Primary;
//import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
//import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
//import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
//import org.springframework.messaging.simp.user.DefaultUserDestinationResolver;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
//import org.springframework.messaging.simp.user.UserDestinationResolver;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
//import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.socket.messaging.DefaultSimpUserRegistry;

import dz.ba.portail.chat.ChatMessage.MessageType;
import dz.ba.portail.model.ChatEvent;
//import dz.ba.portail.model.Principalchat;
import dz.ba.portail.model.UsersEvents;
import dz.ba.portail.service.AddEventService;
import dz.ba.portail.service.OrganismeService;

/**
 * Created by azzouz belattar on 24/07/20.
 */
@Controller
@ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class ChatController implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 5187006281199040965L;
	private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
	private boolean canSee=false;
	private String canS="n";
	
	@Autowired
	SimpMessagingTemplate simpMessagingT;
	
	@Autowired
	SimpUserRegistry simp;
	
	@Autowired
	AddEventService evService;
	
	@Autowired
	OrganismeService oService;
	
	
    @MessageMapping("/sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) throws Exception{
        //System.err.println("chat . send message: "+LocalDateTime.now().toString());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String formattedDateTime = LocalDateTime.now().format(formatter);
    	chatMessage.setTime(formattedDateTime);
        return chatMessage;
    }

    @MessageMapping("/addUser")
    //@SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor, Principal p) throws Exception{
        // Add username in web socket session
    	//System.err.println("on add can see: "+canSee +" can S: "+canS);
    	//System.err.println("chat . add user org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender()+" principal: "+p.getName());
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("org", chatMessage.getOrg());
       
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String formattedDateTime = LocalDateTime.now().format(formatter);
    	chatMessage.setTime(formattedDateTime); 
    	
    	//simpMessagingT.convertAndSend("/topic/public", chatMessage);
    	
    	List<ChatEvent> liChatEvent=new ArrayList<ChatEvent>();
    	 
    	liChatEvent=evService.getAllChatByIdAndActive("o");//  getAllByStatus("o");
    	
    	
    	//System.err.println("li chat : "+liChatEvent.size());
    	
    	// **** Collection<String> setChat=new HashSet<String>();
    	Collection<UsersEvents> setChat=new ArrayList<UsersEvents>();
    	 int i=0;
    	
    	 if(liChatEvent.size()==0) {
    		System.err.println("add user chat list vide");
    		
    		// simpMessagingT.convertAndSend("/topic/public", chatMessage); remove 5/12/21
    		simpMessagingT.convertAndSendToUser(p.getName(), "/queue/public", chatMessage); // added 5/12/21
    	}else {
    		System.err.println("add user chat list multiple");
    		
    		// simpMessagingT.convertAndSend("/topic/public", chatMessage); remove 5/12/21 
    		simpMessagingT.convertAndSendToUser(p.getName(), "/queue/public", chatMessage);
    		
    		Long id=null;
    		String senderFromList=null;
    		for(ChatEvent ch: liChatEvent) {
    			//System.err.println("list chat name event : "+ch.getNameEvent());
    			//  ********   setChat=(evService.getChatById(ch.getId(), "o")).getUserList();
    			if(id==null || (Long.valueOf(id).compareTo(Long.valueOf(ch.getId())) !=0 )) {
    				id=ch.getId();
    				//senderFromList=ch.getUserCreator();
    				setChat=ch.getUsersEventsList();
        			//System.err.println("li chat list users:  "+setChat.size());
        			  System.err.println("set chat: "+setChat.size());  			   	        
    			  ChatMessage chatMessage1=new ChatMessage();
    	    		//*******chatMessage1.setTime(formattedDateTime);
    		    	chatMessage1.setLiUser(null);//new ArrayList<String>(setChat));
    		    	chatMessage1.setType(MessageType.EVENT);
        	    	
        	    	chatMessage1.setSender(ch.getUserCreator());
        	    	
        	    	
        	        String formattedDateTimeNow = LocalDateTime.now().format(formatter);
        	        LocalDate localDate=LocalDate.now();
        	       // System.err.println("from db and date: "+ch.getDateEventStart().toLocalDate());
//System.err.println("local now: "+localDate+" from db: "+ch.getDateEventStart().toLocalDate());
if(localDate.equals(ch.getDateEventStart().toLocalDate())) {
	//System.err.println("meme date et heure : "+localDate.toString());
	chatMessage1.setTime(localDate.toString());
	chatMessage1.setContent(ch.getDescription()+" le : "+localDate+" time: "+LocalTime.now());
}else {
	chatMessage1.setTime(formattedDateTime);
	chatMessage1.setContent(ch.getDescription()+" le : "+ch.getDateEventStart());
}
        	    	
        	    	chatMessage1.setOrg(oService.getOrganismeByUsername(ch.getUserCreator()).getOrganismeAbreviation() );
        	        
        	        for(UsersEvents s:setChat) {
        	        	//System.err.println("s user event name: "+s.getUserEventName()+ " sender: "+chatMessage.getSender());
        	        	if(s.getUserEventName().equals(chatMessage.getSender())) {
        	        		simpMessagingT.convertAndSendToUser(s.getUserEventName(), "/queue/public", chatMessage1);
        	        	canSee=true; canS="o";
        	        	}
        	        	
        	        	
        	        }
    	        if(ch.getUserCreator().equals(chatMessage.getSender())) {
   	        	 //System.err.println("creator and sender equal");
   	        	 simpMessagingT.convertAndSendToUser(ch.getUserCreator(), "/queue/public", chatMessage1);
       	         }
    			
    			}
    			
    	         
    	        	
    	        
    			
    		}
    		
    	}
        
        //simpMessagingT.convertAndSend("/topic/public", chatMessage);
        //simpMessagingT.convertAndSend("/queue/public", chatMessage);
    	System.err.println("before ret: "+chatMessage.getType()+" can see: "+canSee+ " can S: "+canS);
        return chatMessage;
    }
    
    
    @MessageMapping("/addUserPrivate4")
    @SendToUser("/queue/public")
    public ChatMessage addUserPrivate4(@Payload ChatMessage chatMessage
                               ) throws Exception{
        // Add username in web socket session
    	//System.err.println("chat . add user private 4 org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender());
    	//String u=SecurityContextHolder.getContext().getAuthentication().getName();
      // System.err.println("add user privat registery: "+simp.getUserCount());
       
       //
       
        return chatMessage;
    }
    
    
    @MessageMapping("/sendMessageI2")
    //@SendTo("/topic/public")
    public ChatMessage sendMessageInvitation2(@Payload ChatMessage chatMessage, Principal p) throws Exception{
        //System.err.println("chat . send message I2");
        //System.err.println("principa: "+p.getName());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String formattedDateTime = LocalDateTime.now().format(formatter);
    	chatMessage.setTime(formattedDateTime);
        
        for(String s:chatMessage.getLiUser()) {
        	//System.err.println("s send invitat: "+s);
        	simpMessagingT.convertAndSendToUser(s, "/queue/public", chatMessage);
        }
        
        simpMessagingT.convertAndSendToUser(p.getName(), "/queue/public", chatMessage);
        
    	return chatMessage;
    }
    
    
    
    
    
    
    
    
    @MessageMapping("/sendMessageI")
    //@SendTo("/topic/public")
    public ChatMessage sendMessageInvitation(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor sm) throws Exception{
        System.err.println("chat . send message I");
        //sm.wrap((Message<?>) chatMessage).getSessionAttributes().
      
        SimpMessageHeaderAccessor headerAccessor = SimpMessageHeaderAccessor.create();
        headerAccessor.setContentType(MimeTypeUtils.APPLICATION_JSON);
        headerAccessor.setLeaveMutable(true);
        for( String s:chatMessage.getLiUser()) {
        	System.err.println("s send invitat: "+s);
        //UUID ui= 	(UUID) sm.getSessionAttributes().get(s);
       // System.err.println("uid: "+ui);
        String dest=	(String) sm.getSessionAttributes().get(s);
        System.err.println("dest session id: "+dest);
      
        
        //headerAccessor.setNativeHeader("foo", "bar");
        
        MessageHeaders headers = headerAccessor.getMessageHeaders();
        
        //headerAccessor.setSessionId(dest);
        

        simpMessagingT.convertAndSendToUser(s,"/queue/public", chatMessage, headers);
    
        
        	// simpMessagingT.convertAndSendToUser(dest, "/queue/public", chatMessage);
        	//simpMessagingT.conver
        }
        headerAccessor.setImmutable();
        
    	return chatMessage;
    }
    
    
    @MessageMapping("/sendMessageI5")
    //@SendTo("/topic/public")
    public ChatMessage sendMessageInvitation5(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor sm, @Payload String sender ) throws Exception{
        System.err.println("chat . send message I 5");
        //sm.wrap((Message<?>) chatMessage).getSessionAttributes().
       
        for(String s:chatMessage.getLiUser()) {
        	System.err.println("s send invitat: "+s);
        	System.err.println("username: "+sender);
        	//sender=s;
        	simpMessagingT.convertAndSendToUser(s, "/queue/public", chatMessage);
        	//simpMessagingT.conver
        }
        
    	return chatMessage;
    }
    
    @MessageMapping("/sendMessageI6")
    //@SendTo("/topic/public")
    public ChatMessage sendMessageInvitation6(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor sm, Principal p) throws Exception{
        System.err.println("chat . send message I 6");
        //sm.wrap((Message<?>) chatMessage).getSessionAttributes().
       System.err.println("principa: "+p.getName());
        for(String s:chatMessage.getLiUser()) {
        	System.err.println("s send invitat: "+s);
        	//sm.setUser(principal);
        	simpMessagingT.convertAndSendToUser(s, "/queue/public", chatMessage);
        	//simpMessagingT.conver
        }
        
    	return chatMessage;
    }
    
    
    @MessageMapping("/sendMessageI3")
    //@SendTo("/topic/public")
    public ChatMessage sendMessageInvitation3(@Payload ChatMessage chatMessage, @Header("simpSessionId") String sessionId) throws Exception{
        System.err.println("chat . send message I3");
        
       // SimpMessageHeaderAccessor headerAccessor =                SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        
       // headerAccessor.setLeaveMutable(true);
        for(String s:chatMessage.getLiUser()) {
        	System.err.println("s send invitat: "+s+"  session id: "+sessionId);
        	//headerAccessor.setUser(s);
        	//headerAccessor.setSessionId(username);
        	simpMessagingT.convertAndSendToUser(sessionId, "/queue/public", chatMessage);
        	//simpMessagingT.conver
        }
        
    	return chatMessage;
    }
    
    
    
    @MessageMapping("/sendMessageI1")
    @SendToUser("/queue/public")
    public ChatMessage sendMessageInvitation1(@Payload ChatMessage chatMessage,SimpMessageHeaderAccessor sm) throws Exception{
        System.err.println("chat . send message I1 will send ");
        // with @sendtouser bna will only send to bna
        for(String s:chatMessage.getLiUser()) {
        	System.err.println("s send invitat: "+s);
        	//simpMessagingT.convertAndSendToUser(s, "/user/queue/public", chatMessage);
        }
        
    	return chatMessage;
    }
    
    @MessageMapping("/sendMessagePubPriv")
    //@SendTo("/topic/public")
    public ChatMessage sendMessagePubPriv(@Payload ChatMessage chatMessage) throws Exception{
        System.err.println("chat . send pub prive");
        for(String s:chatMessage.getLiUser()) {
        	System.err.println("s send : "+s);
        	simpMessagingT.convertAndSendToUser(s, "/topic/public", chatMessage);
        }
        
    	return chatMessage;
    }
    
    @MessageMapping("/sendMessagePrivate")
    //@SendToUser("/queue/public")
    public ChatMessage sendMessagePrivate(@Payload ChatMessage chatMessage, Principal p,SimpMessageHeaderAccessor headerAccessor) throws Exception{
        System.err.println("chat . send message private");
    	   //simpMessagingT.convertAndSendToUser("nacef", "/queue/public", chatMessage);
        simpMessagingT.convertAndSend("/users/nacef/queue/public", chatMessage);
        return chatMessage;
    }
    
    @MessageMapping("/sendMessagePrivate1")   // ***********    send to all users in the queue if user subscrib to /queue/public but if subscrib to /users/...  not working
    @SendTo("/queue/public")
    public ChatMessage sendMessagePrivate1(@Payload ChatMessage chatMessage) throws Exception{
        System.err.println("chat . send message private");
    	   //simpMessagingT.convertAndSendToUser("ad", "/queue/public", chatMessage);
        return chatMessage;
    }
    
    @MessageMapping("/sendMessagePrivate2")  // send ok if subscrib on js /user/username/queue/public ***  bna is username --> to X
    //@SendTo("/queue/public")
    public ChatMessage sendMessagePrivate2(@Payload ChatMessage chatMessage) throws Exception{
        System.err.println("chat . send message private");
    	   //simpMessagingT.convertAndSendToUser("ad", "/queue/public", chatMessage);
    	   simpMessagingT.convertAndSendToUser("nacef", "/queue/public", chatMessage);
        return chatMessage;
    }

    @MessageMapping("/addUserPrivate")
    @SendToUser("/public")
    public ChatMessage addUserPrivate(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) throws Exception{
        // Add username in web socket session
    	System.err.println("chat . add user private org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("org", chatMessage.getOrg());
        
        
		/*
		 * StompHeaderAccessor headerAccessorS = StompHeaderAccessor.getAccessor(Mess,
		 * StompHeaderAccessor.class);
		 * 
		 * UUID uui=headerAccessor.getId(); System.err.println("uuid add pri: "+uui);
		 * headerAccessor.getSessionAttributes().put(chatMessage.getSender(), uui);
		 */        
        //Principalchat pa1=new Principalchat(chatMessage.getSender());
        
        //headerAccessor.setUser(pa1);
        
       
		
        return chatMessage;
    }
    
    @MessageMapping("/addUserPrivate1")
    @SendTo("/queue/public")
    public ChatMessage addUserPrivate1(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) throws Exception{
        // Add username in web socket session
    	System.err.println("chat . add user private 1 org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        headerAccessor.getSessionAttributes().put("org", chatMessage.getOrg());
        
        
		/*
		 * StompHeaderAccessor headerAccessorS = StompHeaderAccessor.getAccessor(Mess,
		 * StompHeaderAccessor.class);
		 * 
		 * UUID uui=headerAccessor.getId(); System.err.println("uuid add pri: "+uui);
		 * headerAccessor.getSessionAttributes().put(chatMessage.getSender(), uui);
		 */        
        //Principalchat pa1=new Principalchat(chatMessage.getSender());
        
        //headerAccessor.setUser(pa1);
        
       
		
        return chatMessage;
    }
    
    
    @MessageMapping("/addUserPrivate2")
    @SendTo("/users/queue/public")
    public ChatMessage addUserPrivate2(@Payload ChatMessage chatMessage,
                               Principal p) throws Exception{
        // Add username in web socket session
    	System.err.println("chat . add user private 2 org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender());
        
        
		/*
		 * StompHeaderAccessor headerAccessorS = StompHeaderAccessor.getAccessor(Mess,
		 * StompHeaderAccessor.class);
		 * 
		 * UUID uui=headerAccessor.getId(); System.err.println("uuid add pri: "+uui);
		 * headerAccessor.getSessionAttributes().put(chatMessage.getSender(), uui);
		 */        
        //Principalchat pa1=new Principalchat(chatMessage.getSender());
        
        //headerAccessor.setUser(pa1);
        
       
		
        return chatMessage;
    }
    
    @MessageMapping("/addUserPrivate3")
    //@SendTo("/queue/public")
    public ChatMessage addUserPrivate3(@Payload ChatMessage chatMessage,
                               Principal p) throws Exception{
        // Add username in web socket session
    	System.err.println("chat . add user private 3 org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender());
       
        
		
		  SimpMessageHeaderAccessor headerAccessor =SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
		  headerAccessor.setSessionId(p.getName());
		  headerAccessor.setContentType(MimeTypeUtils.APPLICATION_JSON);
		  headerAccessor.setLeaveMutable(true);
		 
System.err.println("p: "+p.getName());
       
        simpMessagingT.convertAndSendToUser(p.getName(), "/rely", chatMessage); //,headerAccessor.getMessageHeaders());
       
		
        return chatMessage;
    }
    
    
    
    
    @MessageMapping("/addUserPrivate5")
    @SendToUser("/queue/public")
    public ChatMessage addUserPrivate5(@Payload ChatMessage chatMessage ,Principal p
                               ) throws Exception{
        // Add username in web socket session
    	System.err.println("chat . add user private 5 org: "+chatMessage.getOrg()+" user: "+chatMessage.getSender());
    	String u=SecurityContextHolder.getContext().getAuthentication().getName();
        System.err.println("u: "+u);
        simpMessagingT.convertAndSendToUser(p.getName(), "/rely", chatMessage);
        return chatMessage;
    }
    
    
    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public String handleException(Throwable exception) {
    	System.out.println(exception);
    	return exception.getMessage();
    }
    
   
    
  //@GetMapping("/connected")
    
    public List<String>  getAllConnected1() {
    	//Map<String,String> mapLi=new HashedMap<String, String>();
    	System.err.println("get all connected users: "+simp.getUserCount());
    	
    	return simp
                .getUsers()
                .stream()
                .map(SimpUser::getName)
                .collect(Collectors.toList());
    }

	public boolean isCanSee() {
		return canSee;
	}

	public void setCanSee(boolean canSee) {
		this.canSee = canSee;
	}

	public String getCanS() {
		return canS;
	}

	public void setCanS(String canS) {
		this.canS = canS;
	}

	
    
	  
	  
	



	}
