package dz.ba.portail.model;

import java.io.IOException;
import java.util.Enumeration;

import javax.faces.application.ViewExpiredException;
import javax.faces.context.FacesContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import com.github.adminfaces.template.exception.AccessDeniedException;

public class AjaxAwareAuthenticationEntryPoint extends LoginUrlAuthenticationEntryPoint{

	private static final Logger LOGGER = LoggerFactory.getLogger(AjaxAwareAuthenticationEntryPoint.class);
	
	public AjaxAwareAuthenticationEntryPoint(String loginFormUrl) {
		super(loginFormUrl);
		// TODO Auto-generated constructor stub
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        
		// I fixed this issue by implementing by own custom filter, placing it before ANONYMOUS_FILTER and return 403 if the Spring principal doesn't exist.
		
		//String ajaxHeader = ((HttpServletRequest) request).getHeader("X-Requested-With");
		String ajaxHeader = request.getHeader("X-Requested-With");
	    String facesHeader = request.getHeader("Faces-Request");
	    
	    // System.err.println("REQUEST URI : " + request.getRequestURI());
	    LOGGER.info("REQUEST URI : " + request.getRequestURI());
	    //System.err.println("QUERY STRING: " + request.getQueryString());
	    LOGGER.info("QUERY STRING: " + request.getQueryString());
	    //System.err.println("SESSION ID  : " + request.getRequestedSessionId());
	   LOGGER.info("SESSION ID  : " + request.getRequestedSessionId());
	    //System.err.println("AUTH        : " + request.getUserPrincipal());
	    LOGGER.info("AUTH        : " + request.getUserPrincipal());
	    Enumeration<String> headers = request.getHeaderNames();

	    while(headers.hasMoreElements()) {
	        String h = headers.nextElement();
	        //System.err.println(h + " = " + request.getHeader(h));
	        LOGGER.info(h + " = " + request.getHeader(h));
	    }

	    // Requête AJAX JSF (PrimeFaces)
	    boolean isJsfAjax = "partial/ajax".equals(facesHeader);
	    // Requête AJAX classique (XMLHttpRequest)
	    boolean isXhrAjax = "XMLHttpRequest".equals(ajaxHeader);
	    
        //System.err.println("ds commence: "+ajaxHeader);
        String loginUrl = request.getContextPath() + "/?expired=true";
        
        if (isJsfAjax) {
            //  Réponse JSF partielle — PrimeFaces redirige proprement
        	//System.err.println("dans commence isJsfAjax");
        	LOGGER.info("isJsfAjax partial/ajax Faces-Request  (Authentication Entry Point) - redirecting to login is ajax");
            response.setContentType("text/xml");
            response.setCharacterEncoding("UTF-8");
            String contextPath = request.getContextPath();
            response.getWriter().write(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
              //  "<partial-response><redirect url=\"" + contextPath + "/?expired=true\"></redirect></partial-response>"
              "<partial-response><redirect url=\"" + loginUrl + "\"></redirect></partial-response>"

            );
        } else if (isXhrAjax) {
            //  Requête XHR — retourner 401, le JS client gère la redirection
        	//System.err.println("dans commence isXhrAjax");
        	LOGGER.info("isXhrAjax , X-Requested-With   (Authentication Entry Point) - redirecting to login is XHR");
        	 //  XHR sans page 401 — redirection directe
             response.sendRedirect(loginUrl);
          // removed 30/03/26  response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Session expirée");
        } else {
            //  Requête normale — redirection Spring Security standard
        	//System.err.println("dans commence requette normale");
        	LOGGER.info("request Normal (Authentication Entry Point) - redirecting to login, normal request");
        	response.sendRedirect(loginUrl);  // ← remplace super.commence()
            // removed 30/04/26 super.commence(request, response, authException);
        }
        
        /*
         *  removed 30/03/26
         * 
        if ("XMLHttpRequest".equals(ajaxHeader)) {
            System.err.println("AjaxAwareAuthenticationEntryPoint , XMLHttpRequest equal ((HttpServletRequest) request).getHeader(\"X-Requested-With\")");
        	
            SecurityContext context = SecurityContextHolder.getContext();
            if (context == null) {
                System.err.println("ajax context null");
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ajax Request Denied (Session Expired)");
                throw new AccessDeniedException("Ajax request time out.");
            }else {
            	 Authentication authentication = context.getAuthentication();
            	 if (authentication == null) {
                     System.err.println("ajax auth null");
                     response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ajax Request expired (Session Expired)");
                     //throw new AccessDeniedException("Ajax request time out.");
                     //throw new ViewExpiredException("Ajax aware Session Expired", FacesContext.getCurrentInstance().getViewRoot().getViewId());
            	 }else {
            		String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
             		System.err.println("session mb current: "+currentUser);
             		
             		String principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
                    System.err.println("principal: "+principal);
                    if(principal==null) {
                    	System.err.println("principal null");
                    	response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ajax Request Denied (Session Expired)");
                    	//resp.setStatus(this.errorCode);
                        //resp.sendError(this.errorCode, "Ajax time out");
                        SecurityContextHolder.clearContext();
                        throw new AccessDeniedException("Ajax request time out.");
                    }else 
                	if("anonymousUser".equals(principal.toString())){
                    	System.err.println("ajax anonym user");
                    	response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ajax Request Denied (Session Expired)");
                    	//resp.setStatus(this.errorCode);
                        //resp.sendError(this.errorCode, "Ajax time out");
                        SecurityContextHolder.clearContext();
                        throw new AccessDeniedException("Ajax request time out.");
                    }
 
            	 }
            }

        } else {
            System.err.println("not equal");
        	super.commence(request, response, authException);
        }
        
        */
    }
}
