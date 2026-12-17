package dz.ba.portail.model;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.springframework.security.authentication.AuthenticationServiceException;
//import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.stereotype.Component;

//import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class CustomSessionInformationExpiredStrategy implements SessionInformationExpiredStrategy{

	private static final Logger LOGGER = LoggerFactory.getLogger(CustomSessionInformationExpiredStrategy.class);
	// added 22/02/2026  ← objectMapper était null avant, NPE garanti sur les requêtes AJAX
 
	// removed 30/03/26     private final ObjectMapper objectMapper = new ObjectMapper();
    
	// removed 22/02/26 private ObjectMapper objectMapper;
	private final RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
	
	@Override
	public void onExpiredSessionDetected(SessionInformationExpiredEvent event) throws IOException, ServletException {
		// TODO Auto-generated method stub
		LOGGER.info("CustomSessionInformationExpiredStrategy detected session expired !.");
		HttpServletRequest request = event.getRequest();
        HttpServletResponse response = event.getResponse();
        
        String ajaxHeader = request.getHeader("X-Requested-With");
	    String facesHeader = request.getHeader("Faces-Request");

	    // Requête AJAX JSF (PrimeFaces)
	    boolean isJsfAjax = "partial/ajax".equals(facesHeader);
	    // Requête AJAX classique (XMLHttpRequest)
	    boolean isXhrAjax = "XMLHttpRequest".equals(ajaxHeader);
	    
	    if(isJsfAjax) {
	    	System.err.println("on expire jsf");
	    }else if(isXhrAjax){
	    	System.err.println("on expire XHR");
	    }else {
	    	System.err.println("on expire no jsf,no xhr");
	    }

	    
        // Information displayed when the oldest session is kicked offline
        //UserDetails userDetails = (UserDetails) event.getSessionInformation().getPrincipal();
        //String msg = String.format("user[%s]Log in on another machine, you're offline!", userDetails.getUsername());
        
        /* added 22/02/26 */
     // Toujours invalider proprement la session expirée
        // pour libérer les beans @SessionScope et leurs connexions HikariCP
        HttpSession session = request.getSession(false);
        if (session != null) {
            System.err.println("on CustomSessionInformationExpiredStrategy session not null ");
        	try {
                session.invalidate();  // ← libère UserSercvice @SessionScope  et rend la connexion au pool
                System.err.println("on CustomSessionInformationExpiredStrategy session not null ");
                LOGGER.info("onExpiredSessionDetected; session.invalidate() ; @SessionScope  et rend la connexion au pool !.");
            } catch (IllegalStateException e) {
                LOGGER.info("CustomSessionInformationExpiredStrategy, Session already invalidated");
            }
        }
        SecurityContextHolder.clearContext();  //           ***************************************           added 22/02/26
        
        String loginUrl = request.getContextPath() + "/?expired=true";
        
      

        if (isJsfAjax) {
            //  PrimeFaces lit cette réponse et redirige proprement
            LOGGER.info("Session concurrence — JSF Ajax → redirect XML vers login");
            System.err.println("on CustomSessionInformationExpiredStrategy isJSFAJAX");
            response.setContentType("text/xml");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<partial-response><redirect url=\"" + loginUrl + "\"></redirect></partial-response>"
            );
        } else if (isXhrAjax) {
            //  XHR pur (WebSocket handshake, etc.) — redirection dans le header
            LOGGER.info("Session concurrence — XHR → redirect 302 vers login");
            System.err.println("on CustomSessionInformationExpiredStrategy isXhrAjax");
            response.sendRedirect(loginUrl);
        } else {
            //  Requête standard (navigation normale)
            LOGGER.info("Session concurrence — standard → redirect vers login");
            System.err.println("on CustomSessionInformationExpiredStrategy is Standard");
            response.sendRedirect(loginUrl);
        }
        
        /*
        // 2. Vérification AJAX
        boolean isAjax = "partial/ajax".equals(request.getHeader("Faces-Request")) ||   "XMLHttpRequest".equals(request.getHeader("x-requested-with"));

        String redirectUrl = request.getContextPath()+  "/expired.ba";

        if (isAjax) {
            LOGGER.info("Concurrency: Requête Ajax détectée, redirection XML vers login.xhtml // removed  expired.ba");
            String ajaxRedirectXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response><redirect url=\"" + loginUrl + "\"></redirect></partial-response>";
            response.setContentType("text/xml");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(ajaxRedirectXml);
        } else {
            LOGGER.info("Concurrency: Requête standard, redirection classique vers  expired.ba");
            redirectStrategy.sendRedirect(request, response, "/expired.ba");
        }
        
        // ✅ XHR pur (WebSocket handshake, etc.) — redirection dans le header
        LOGGER.info("Session concurrence — XHR → redirect 302 vers login");
        response.sendRedirect(loginUrl);
        
        */
        
        /* 
         * removed 30/03/26
         * 
        String xRequestedWith = event.getRequest().getHeader("x-requested-with");
        // Determine if the front-end request is an ajax request
       
        if ("XMLHttpRequest".equals(xRequestedWith)) {
            // Authentication succeeded in responding to JSON data
        	LOGGER.info("Session expired — Ajax request detected, returning 401");
        	System.err.println("custom session expired ajax");
        	
        	//  response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // 401
        	
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write(objectMapper.writeValueAsString(new User()));
        }else {
            // Return to the login page to display information
        	System.err.println("custom session not ajax");
        	LOGGER.info("Session expired — standard request, redirecting to expired page");
         //   removed 29/03/26   AuthenticationException e = new AuthenticationServiceException("expired new");
           //                                                                                 removed 29/03/26  request.getSession().setAttribute("SPRING_SECURITY_LAST_EXCEPTION", e);
            redirectStrategy.sendRedirect(request, response, "/expired.ba");
        }
        
        */
    }
	

}
