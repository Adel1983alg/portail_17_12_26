package dz.ba.portail.chat;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

@Component
@ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class HttpHandshakeInterceptor implements HandshakeInterceptor {
 
    private static final Logger logger = LoggerFactory.getLogger(HttpHandshakeInterceptor.class);
     
    
    
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
            Map<String, Object> attributes) throws Exception {
         
        logger.info("Call beforeHandshake");
         System.err.println("new interceptor before hand");
        
 		
        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            
            
            HttpServletRequest httpServletRequest = servletRequest.getServletRequest();
            
            HttpSession session = servletRequest.getServletRequest().getSession(false);
            System.err.println("session id: "+session.getId());
            String userSession=  httpServletRequest.getRemoteUser();
            System.err.println("before  user: "+userSession);
           // change 30/09/21 attributes.put("sessionId", session.getId());
            if(userSession!=null) {
            	attributes.put(session.getId(), userSession);
            }
            
        }
        return true;
    }
 
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
            Exception ex) {
        logger.info("Call afterHandshake");
        System.err.println("new interceptor after hand");
        
        
    }}
