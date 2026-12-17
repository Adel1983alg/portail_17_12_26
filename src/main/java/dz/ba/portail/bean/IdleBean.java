package dz.ba.portail.bean;

import java.io.IOException;
import java.io.Serializable;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;

import javax.inject.Named;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;


@Named
//@ViewScoped
@SessionScoped
public class IdleBean implements Serializable {
     
	private static final Logger LOGGER = LoggerFactory.getLogger(IdleBean.class); // added 22/02/26
     
   
	/**
	 * 
	 */
	private static final long serialVersionUID = 8954611845469129956L;
	
	//@postconst
	
	@PostConstruct
	public void init() {
	    //System.err.println("postecontruct idle bean");
		FacesContext fc = FacesContext.getCurrentInstance();
	    HttpSession session = (HttpSession) fc.getExternalContext().getSession(false);
	    if (session != null) {
	        int maxInactive = session.getMaxInactiveInterval();
	       // System.err.println("max inactive: "+maxInactive);
	        LOGGER.info(">>> IDLE BEAN INITIALIZED - Session Timeout: {} seconds", maxInactive);
	    }
	}

	@PreDestroy
	public void destroy() {
	    //System.err.println("destroyed idle bean");
		LOGGER.info(">>> IDLE BEAN DESTROYED");
	}

	public void processTimeOut() throws IOException {
        //System.err.println("process");
		//System.err.println("idele bean");
		LOGGER.info("Idle timeout detected — invalidating session");
		
        FacesContext fc = FacesContext.getCurrentInstance();  // added 22/02/26
     //  Stocker le path AVANT d'invalider
        String contextPath = fc.getExternalContext().getApplicationContextPath(); // added 26/02/26
        try {
            // 1. Nettoyer Spring Security en premier
            SecurityContextHolder.clearContext();  // added 22/02/26
            
            // 2. Invalider la session HTTP
            // C'est l'étape critique qui déclenche la destruction des beans
            // @SessionScope (dont UserSercvice) et rend leurs connexions au pool
            HttpSession session = (HttpSession)       fc.getExternalContext().getSession(false);     // added 22/02/26
            if (session != null) {
                session.invalidate();   // ← c'est ça qui déclenche @PreDestroy sur UserSercvice  // added 22/02/26
            }
            
        } catch (IllegalStateException e) {
            LOGGER.info("IDLE BEAN Session already invalidated during timeout");
        }
		
        // Utiliser la variable stockée, pas getCurrentInstance() après invalidate  added 26/02/26
        
     //  Guard — ne pas rediriger si réponse déjà committée   // added 08/03/26 
        if (!fc.getResponseComplete()) {
          // removed 30/03/26   fc.getExternalContext().redirect(contextPath + "/expired.ba");
            
         // REDIRECTION COHÉRENTE AVEC VOTRE STRATÉGIE DE SÉCURITÉ
        	LOGGER.info("IDLE BEAN getResponse not complete");
        	//System.err.println("IDLE BEAN getresponse not complete : "+contextPath);
           // removed 19/05/26  fc.getExternalContext().redirect(contextPath + "/?expired=true");
        }else {
        	//System.err.println("IDLE BEAN getresponse complete true");
        	LOGGER.info("IDLE BEAN getResponse complete");
        }
		// removed 26/02/26 FacesContext.getCurrentInstance().getExternalContext().redirect(FacesContext.getCurrentInstance().getExternalContext().getApplicationContextPath() + "/expired.ba");
    }

	
    
}    
