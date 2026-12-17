package dz.ba.portail;

import java.security.Principal;
//import java.util.ArrayList;
import java.util.LinkedList;
//import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
//import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.simp.user.DefaultUserDestinationResolver;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.messaging.simp.user.UserDestinationResolver;
import org.springframework.messaging.support.ChannelInterceptor;
//import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.support.MessageHeaderAccessor;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.messaging.DefaultSimpUserRegistry;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import dz.ba.portail.chat.HttpHandshakeInterceptor;
import dz.ba.portail.chat.MyHandler;
import dz.ba.portail.chat.MyHandshakeInterceptor;
import dz.ba.portail.model.Principalchat;

/**
 * Created by azzouz belattar on 24/07/20.
 */
@Configuration
@EnableWebSocketMessageBroker
@Controller
@Order(Ordered.HIGHEST_PRECEDENCE + 50)
@ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer{

	@Autowired
	HttpHandshakeInterceptor httpHandShackeInterceptor;
	
	private DefaultSimpUserRegistry userRegistry =new DefaultSimpUserRegistry();
	private DefaultUserDestinationResolver resolver =new DefaultUserDestinationResolver(userRegistry); 
	
    @Override
    public void registerStompEndpoints(StompEndpointRegistry  registry) {
		
    	//   add chanel interceptor *************************************---------
    	
    	registry.addEndpoint("/chat")//.addInterceptors(httpHandShackeInterceptor)//.setHandshakeHandler(new MyHandshakeHandler())
    	.setAllowedOrigins("*")
    	.withSockJS();
		 
		/*
		 * registry.addEndpoint("/chat").setHandshakeHandler(new
		 * MyHandshakeHandler()).addInterceptors(new
		 * HttpSessionHandshakeInterceptor()).setAllowedOrigins("*") .withSockJS();
		 */ 
		  
		  //.setClientLibraryUrl("/webjars/sockjs-client/1.5.1/sockjs.min.js");
		 
     // Allow the origin http://localhost:63343 to send messages to us. (Base URL of the client)
       // .setAllowedOrigins("http://localhost:63343")
        
		/*
		 * registry.addHandler(myHandler(),
		 * "/chat").addInterceptors(myHandshake()).setAllowedOrigins("*"); // السماح
		 * للعملاء باستخدام SockJS registry.addHandler(myHandler(),
		 * "/sockjs/chat").addInterceptors(myHandshake()).withSockJS();
		 */
    }
    
	@Bean
	public MyHandler myHandler(){
		return new MyHandler();
	}
 
	@Bean
	public MyHandshakeInterceptor myHandshake(){
		return new MyHandshakeInterceptor();
	}

    public class MyHandshakeHandler extends DefaultHandshakeHandler {

    	 @Override
    	    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler,
    	            Map<String, Object> attributes) {
    	        // TODO Auto-generated method stub
    		// removed 01/03/26  System.err.println("in determine principale: ");
    		     		 
    		 ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
             
             
             HttpServletRequest httpServletRequest = servletRequest.getServletRequest();
             
             //HttpSession session = servletRequest.getServletRequest().getSession();
             HttpSession session = servletRequest.getServletRequest().getSession(false);
            // System.err.println("session id: "+session.getId()+"   user: "+servletRequest.getServletRequest().getRemoteUser());
              String userSession=  httpServletRequest.getRemoteUser();
            // System.err.println("before  user: "+userSession);
             
           
             
            if(userSession!=null) {
             return new Principalchat(userSession);
            }else {
            	return new Principalchat(session.getId());
            	//return super.determineUser(request, wsHandler, attributes);
            }
    	        
    	    }
        
    }
    
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
        registry.enableSimpleBroker("/topic","/queue","/users");   // Enables a simple in-memory broker
        registry.setUserDestinationPrefix("/users");


        //   Use this for enabling a Full featured broker like RabbitMQ

        /*
        registry.enableStompBrokerRelay("/topic")
                .setRelayHost("localhost")
                .setRelayPort(61613)
                .setClientLogin("guest")
                .setClientPasscode("guest");
        */
    }

	@Override
	
	public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
           
        	@SuppressWarnings("unchecked")
			public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor =  MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                //String authorization = accessor.getFirstNativeHeader("Authorization:");
                //System.err.println("authorizatio: "+authorization);
             // removed 01/03/26   System.err.println("inbound count all connected: "+userRegistry.getUserCount());
             //removed 01/03/26   System.err.println("inbound user bna : "+userRegistry.getUser("bna"));
                //System.err.println("inbound user bna name: "+userRegistry.getUser("bna").getName());
                //System.err.println("inbound user bna has session: "+userRegistry.getUser("bna").hasSessions());
               Principalchat p = null;
                Set<SimpUser> li=userRegistry.getUsers();
                System.err.println("li size: "+li.size());
                if(li.size()!=0) {
                	userRegistry.getUsers().stream()
                    .map(u -> u.getName())
                    .forEach(System.out::println);
                }
                if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                    // removed 01/03/26 System.err.println("stomp command connect");
                	//Authentication user = ... ; // access authentication header(s)
                    //accessor.setUser(user);
                   //Object o= accessor.getHeader("sender");                   System.err.println("o: "+o.toString());
                   
                 
                	// removed 01/03/26   System.err.println(" session id interceptor: "+accessor.getSessionId());  // ok
                   
                	// removed 01/03/26 System.err.println(" id interceptor: "+accessor.getId());
                	// removed 01/03/26 System.err.println(" mess type : "+accessor.getMessageType());   // mess type = CONNECT
                   //System.err.println(" mess id: "+accessor.getNativeHeader(SimpMessageHeaderAccessor.NATIVE_HEADERS).toString());
                 
                   Object raw=message.getHeaders().get(SimpMessageHeaderAccessor.NATIVE_HEADERS);
                   
                   if(raw instanceof Map<?, ?>) {
                	   Object name= ((Map<?, ?>) raw).get("sender");
                	// removed 01/03/26 System.err.println("intercept channel name: "+name.toString());
                	   
                	   Object org= ((Map<?, ?>) raw).get("org");
                	// removed 01/03/26 System.err.println("intercept channel org: "+org.toString());
                	   
                	   if(name instanceof LinkedList<?> && org instanceof LinkedList<?>) {
                		   p=new Principalchat( ((LinkedList<String>) name).get(0).toString(),((LinkedList<String>) org).get(0).toString());
                		// removed 01/03/26 System.err.println("p: "+p.getName()+" org: "+p.getOrg());
                		   accessor.setUser(p);
                		 
          // **********UsernamePasswordAuthenticationToken user = service.getAuthenticatedOrFail(username, password);
                		   // accessor.setUser(new Principalchat(((ArrayList<String>) name).get(0).toString()));
                		  //accessor.setHeaderIfAbsent("simpUser", ((ArrayList<String>) name).get(0).toString())  ;
                	   }else {
                		// removed 01/03/26 System.err.println("not linked");
                	   }
                   }
                }
                
                if (accessor.getMessageType() == SimpMessageType.CONNECT) {
                    userRegistry.onApplicationEvent(new SessionConnectedEvent(this, (Message<byte[]>) message, p));
                  }else if (accessor.getMessageType() == SimpMessageType.SUBSCRIBE) {
                      userRegistry.onApplicationEvent(new SessionSubscribeEvent(this, (Message<byte[]>) message, p));
                  } else if (accessor.getMessageType() == SimpMessageType.MESSAGE) {
                      userRegistry.onApplicationEvent(new SessionSubscribeEvent(this, (Message<byte[]>) message, p));
                  } 
                
               
                
                //accessor.setLeaveMutable(true);
                //return MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders());
                
               return message;
            }
        });
    }
	
    
	  @Bean
	  @Primary
	  public SimpUserRegistry userRegistry() {
	    return userRegistry;
	  }

	  @Bean
	  @Primary
	  public UserDestinationResolver userDestinationResolver() {
	    return resolver;
	  }
    
}
