package dz.ba.portail.model;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.springframework.security.web.DefaultRedirectStrategy;
//import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.session.InvalidSessionStrategy;
//import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

//import com.fasterxml.jackson.databind.ObjectMapper;


public class MyInvalidSessionStrategy implements InvalidSessionStrategy{
	
	private static final Logger LOGGER =    LoggerFactory.getLogger(MyInvalidSessionStrategy.class);
	private static final String FACES_REQUEST_HEADER = "faces-request";

    private String invalidSessionUrl="/expired.ba";
	
	

	@Override
	public void onInvalidSessionDetected(HttpServletRequest request, HttpServletResponse response)
			throws IOException, ServletException {
		// TODO Auto-generated method stub
		 	
		// ✅ Guard 1 — response déjà committée
	    if (response.isCommitted()) {
	        System.err.println("MyInvalidSessionStrategy — response committed, skip");
	        
	        LOGGER.info("Invalid session isCommitted — ");
	        return;
	    }
		String requestURI = request.getRequestURI();
		 String contextPath = request.getContextPath();
		 String redirectUrl = contextPath + invalidSessionUrl;
		 LOGGER.info("Invalid session detected — URI: {}", requestURI);
		System.err.println("MyInvalidSessionStrategy URI: "+requestURI); System.err.println("MyInvalidSessionStrategy URL: "+redirectUrl);System.err.println("MyInvalidSessionStrategy context path: "+contextPath);
		
		// ✅ Guard minimal — uniquement ce qui cause une vraie boucle infinie  ***************************************************            A TESTER 
	    if (requestURI.contains("/expired") || 	requestURI.contains("/javax.faces.resource") || requestURI.contains("/mgmt/") || requestURI.contains("/login") ) {   // ← actuator aussi
	        System.err.println("MyInvalidSessionStrategy — skip: " + requestURI);
	        return;
	    }
	    
		// ✅ Guard 2 — pages publiques, ne pas rediriger (anti-boucle)
		/*
		 * if (requestURI.contains("/expired") || requestURI.contains("/login") ||
		 * requestURI.endsWith("/") || requestURI.contains("/javax.faces.resource")) {
		 * System.err.println("MyInvalidSessionStrategy — page publique, skip: " +
		 * requestURI); return; }
		 */
//  Guard complet — laisser passer toutes les pages publiques
/*
 * if (uri.endsWith("/expired.ba") || uri.endsWith("/login.ba") ||
 * uri.endsWith("/") || // ← remettre cette ligne uri.contains("/login") ||
 * uri.contains("/expired") || uri.contains("/javax.faces.resource")) {
 * System.err.
 * println("MyInvalidSessionStrategy — page publique, pas de redirect: " + uri);
 * return; }
 */
	    
	    // éviter boucle infinie
		/*
		 * if (uri.contains("/login") // || uri.endsWith("/") ||
		 * uri.contains("/expired") || uri.contains("/javax.faces.resource")) {
		 * System.err.println("MyInvalidSessionStrategy contain"); return; }
		 */
System.err.println("MyInvalidSessionStrategy on invalid ");
       boolean ajaxRedirect = "partial/ajax".equals(request.getHeader(FACES_REQUEST_HEADER));
      //  String xRequestedWith = request.getHeader("x-requested-with");
        if(ajaxRedirect) {
           System.err.println("MyInvalidSessionStrategy on invalid ajax");
           LOGGER.debug("Ajax invalid session → redirect to: {}", redirectUrl);
        	//String contextPath = request.getContextPath();
        	//System.err.println("on invalid ajax context: "+contextPath);
            //String redirectUrl = contextPath + invalidSessionUrl;
            //logger.debug("Session expired due to ajax request, redirecting to '{}'", redirectUrl);
            //System.err.println("on invalid ajax redirect: "+redirectUrl);
           
        // ✅ Créer une session pour que /expired.ba ne déclenche plus la stratégie  added 15/03/26
           request.getSession(true); 
           String ajaxRedirectXml = createAjaxRedirectXml(redirectUrl);
           
            //logger.debug("Ajax partial response to redirect: {}", ajaxRedirectXml);
System.err.println("ajax redirect xml: "+ajaxRedirectXml);
            response.setContentType("text/xml");
            response.getWriter().write(ajaxRedirectXml);
        } else {
            System.err.println("MyInvalidSessionStrategy non ajax");
            LOGGER.debug("Non-ajax invalid session → redirect to: {}", redirectUrl);
        	String requestURI1 = getRequestUrl(request);
        	System.err.println("non ajax getrequest: "+requestURI1);
            //logger.debug("Session expired due to non-ajax request, starting a new session and redirect to requested url '{}'", requestURI);
            
       // ********************* removed 05/03/26 ****************************** 	
  
      request.getSession(true);  // change 22/7/21
        	
        	// ✅ Seule correction — NE PAS créer de nouvelle session ici
            // request.getSession(true) était la cause du problème de pool
            // Spring Security crée la session lui-même si nécessaire
        	
        	 // ✅ CORRECTION 1 — supprimer request.getSession(true)
            // Elle créait une session vide → JSF essayait de l'utiliser
            // → "Impossible de créer une session après réponse envoyée"

            // ✅ CORRECTION 2 — rediriger vers /expired.ba, PAS vers requestURI
            // requestURI = URL protégée → JSF essaie de rendre la page
        	
            System.err.println("on invalid non ajax request URI: "+requestURI);
            
            /*  change 22/7/21*/
           // String contextPath = request.getContextPath();
        	System.err.println("on invalid non ajax context: "+contextPath);
        	
           // String redirectUrl = contextPath + invalidSessionUrl;
        	
            //logger.debug("Session expired due to ajax request, redirecting to '{}'", redirectUrl);
           System.err.println("MyInvalidSessionStrategy on invalid non ajax redirect URL: "+redirectUrl);
        
            
       response.sendRedirect(requestURI);   // requestURI TO   redirectUrl   removed 05/03/26 
             
          
        }

		
	}
	
	private String getRequestUrl(HttpServletRequest request) {
        StringBuffer requestURL = request.getRequestURL();

        String queryString = request.getQueryString();
       // System.err.println("get request: "+queryString);
        if (StringUtils.hasText(queryString)) {
           // System.err.println("string utils has text ");
        	requestURL.append("?").append(queryString);
        }

        return requestURL.toString();
    }

	private String createAjaxRedirectXml(String redirectUrl) {
        return new StringBuilder()
                        .append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
                        .append("<partial-response><redirect url=\"")
                        .append(redirectUrl)
                        .append("\"></redirect></partial-response>")
                        .toString();
    }

	
	public String getInvalidSessionUrl() {
		return invalidSessionUrl;
	}

	public void setInvalidSessionUrl(String invalidSessionUrl) {
		this.invalidSessionUrl = invalidSessionUrl;
	}

	public static String getFacesRequestHeader() {
		return FACES_REQUEST_HEADER;
	}

}
