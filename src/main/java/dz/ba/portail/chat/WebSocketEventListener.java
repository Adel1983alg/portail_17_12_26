package dz.ba.portail.chat;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.map.HashedMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.broker.BrokerAvailabilityEvent;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import dz.ba.portail.bean.SessionMB;

/**
 * Created by azzouz belattar on 25/07/20.
 */
@Component
@ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class WebSocketEventListener {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;
    

    
    @EventListener
    public void handleBrokerAvailabListener(BrokerAvailabilityEvent event) {
        logger.info("indicates when the broker becomes available/unavailable");
        //StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        
    }
    
    
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        logger.info("new STOMP CONNECT is received indicating the start of a new client session");
        StompHeaderAccessor hA = StompHeaderAccessor.wrap(event.getMessage());
      
      //System.err.println("connect event id: "+hA.getSessionId());  // ok
      
     // System.err.println("connect event id: "+hA.getUser());  // ok
      //System.err.println("connect event id: "+hA.getMessageType());  // connect
              
    }
    
    @EventListener
    public void handleWebSocketConnectedListener(SessionConnectedEvent event) {
        logger.info("Received a new web socket connection after event connected");
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        
        String sessionId = accessor.getMessageHeaders().get(SimpMessageHeaderAccessor.SESSION_ID_HEADER, String.class);
        String userId = getUserId(accessor);
      //  System.err.println("ses id: "+sessionId+"  sender: "+userId);
        
        logger.info("User( user-id: {} ) established new WebSocket session( session-id: {} ).", userId, sessionId);
        //accessor.getSessionAttributes().put(userId, sessionId);
        //accessor.setLeaveMutable(true);
        Map<String,Object> map=new HashedMap<String, Object>();
        map.put(userId, sessionId);
         
        //accessor.setSessionAttributes(map);
        //accessor.setImmutable();
        
        SimpMessageHeaderAccessor sha = SimpMessageHeaderAccessor.create(SimpMessageType.CONNECT);
        
        //sha.setSessionAttributes(map);
        //sha.getSessionAttributes().put(userId, sessionId);
       // sha.setLeaveMutable(true);
    }
    
    private String getUserId(StompHeaderAccessor accessor) {
        GenericMessage<?> generic = (GenericMessage<?>) accessor.getHeader(SimpMessageHeaderAccessor.CONNECT_MESSAGE_HEADER);
        if (generic !=null) {
          //  System.err.println("generic non null");
        	SimpMessageHeaderAccessor nativeAccessor = SimpMessageHeaderAccessor.wrap(generic);
            List<String> userIdValue = nativeAccessor.getNativeHeader("sender");

            return (userIdValue==null) ? null : userIdValue.stream().findFirst().orElse(null);
        }

        return null;
    }
    
    
    @EventListener
    public void handleSessionSubscribeEventListener(SessionSubscribeEvent event) {
        logger.info("new STOMP SUBSCRIBE is received");
        StompHeaderAccessor hA = StompHeaderAccessor.wrap(event.getMessage());
		/*
		 * System.err.println("sessionId: {} "+ hA.getSessionId());
		 * System.err.println("sessionAttributes: {} "+ hA.getSessionAttributes());
		 * System.err.println("ack: {} "+ hA.getAck());
		 * System.err.println("command: {} "+ hA.getCommand());
		 * System.err.println("destination: {} "+ hA.getDestination());
		 * System.err.println("subscriptionId: {} "+ hA.getSubscriptionId());
		 * System.err.println("user: {} "+ hA.getUser());
		 */
       
        
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());

        String username = (String) headerAccessor.getSessionAttributes().get("username");
        
        String org = (String) headerAccessor.getSessionAttributes().get("org");
        if(username != null) {
            logger.info("User Disconnected : " + username+" belongs to : "+org);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            String formattedDateTime = LocalDateTime.now().format(formatter);

            ChatMessage chatMessage = new ChatMessage();
            chatMessage.setType(ChatMessage.MessageType.LEAVE);
            chatMessage.setSender(username);
            chatMessage.setOrg(org);
            chatMessage.setTime(formattedDateTime);

            messagingTemplate.convertAndSend("/topic/public", chatMessage);
        }
    }
}
