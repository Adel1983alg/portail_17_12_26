package dz.ba.portail.util;


import org.omnifaces.util.Messages;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

import javax.faces.application.FacesMessage;
import java.io.Serializable;
import java.util.*;

import javax.inject.Named;


/**
 * Created by Azzouz Belattar.
 */
@Named
@ApplicationScoped
public class Utils implements Serializable {

  


    @PostConstruct
    public void init() {
		
    }

	

    public static void addDetailMessage(String message) {
        addDetailMessage(message, null);
    }

    public static void addDetailMessage(String message, FacesMessage.Severity severity) {

        FacesMessage facesMessage = Messages.create("").detail(message).get();
        if (severity != null && severity != FacesMessage.SEVERITY_INFO) {
            facesMessage.setSeverity(severity);
        }
        Messages.add(null, facesMessage);
    }

	
    public static boolean isUserInRole(String role) {
            // get security context from thread local
            SecurityContext context = SecurityContextHolder.getContext();
            if (context == null)
                return false;

            Authentication authentication = context.getAuthentication();
            if (authentication == null)
                return false;

            for (GrantedAuthority auth : authentication.getAuthorities()) {
                if (role.equals(auth.getAuthority()))
                    return true;
            }

            return false;
    }
    
    public static boolean isUserInListOfRole(List<String> role) {
        // get security context from thread local
    	boolean n=true;
        SecurityContext context = SecurityContextHolder.getContext();
        if (context == null)
            return false;

        Authentication authentication = context.getAuthentication();
        if (authentication == null)
            return false;

        for (GrantedAuthority auth : authentication.getAuthorities()) {
            for(String s:role) {
            	if (s.equals(auth.getAuthority())) {
            		
            	}
                    
            }
        	//if (role.equals(auth.getAuthority()))
                return true;
        }

        return false;
}


}
