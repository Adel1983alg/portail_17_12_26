package dz.ba.portail.i18n;

import java.io.Serializable;
import java.util.Locale;

//import javax.faces.application.ViewExpiredException;
//import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
//import javax.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

//import dz.ba.portail.model.AjaxAwareAuthenticationEntryPoint;

@Named
@ViewScoped
public class Locali18n implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1962964917602715803L;
private String lo=  "fr"; // removed 14/09/26 "en";
	
	public void preRenderView() {
	    // Do here your job which should run right before the RENDER_RESPONSE.		
				
		//I fixed this issue by implementing by own custom filter, placing it before ANONYMOUS_FILTER and return 403 if the Spring principal doesn't exist.
		 
		//FacesContext.getCurrentInstance().getApplication().getViewHandler().
	String currentUser=null;
		SecurityContext context = SecurityContextHolder.getContext();
        if (context == null) {
            //System.err.println("locali context null");
        }else {
        	 Authentication authentication = context.getAuthentication();
        	 if (authentication == null) {
               //  System.err.println("locali auth null");
        	 }else {
        		// System.err.println("locali auth not");
        		 HttpServletRequest request= (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
        		 HttpServletResponse response= (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();
        		 String ajaxHeader = ((HttpServletRequest) request).getHeader("X-Requested-With");
        	       // System.err.println("ds locali: "+ajaxHeader);
        		 currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        		 if(currentUser.equalsIgnoreCase("anonymousUser")) {
        			// System.err.println("locali anonyme");
        			 
        			//  ******** removed 08/03/26  new AjaxAwareAuthenticationEntryPoint("login.xhtml");
        		 }
        	 }
        }

       
        

		
		

				  
		Locale locale = Locale.getDefault();
		lo = locale.getLanguage();
		//System.err.println("ds loc pre render view: "+locale);
		//System.err.println("ds loc pre render view language: "+lo);
		if (FacesContext.getCurrentInstance() != null && FacesContext.getCurrentInstance().getViewRoot() != null) {
            locale = FacesContext.getCurrentInstance().getViewRoot().getLocale();
           // System.err.println("ds local pre render view:"+locale);
            lo = locale.getLanguage();
        }else {
        	//System.err.println("null");
        }
		
		if(locale!=null) {
			FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
		}
		
		
	}
	
	public String getLang() {
	    return lo != null && lo.length() >= 2 ? lo.substring(0, 2).toLowerCase() : "fr";
	}
	public boolean isRtl() { return "ar".equals(getLang()); }
	public String getDir() { return isRtl() ? "rtl" : "ltr"; }

	public String getLo() {
		return lo;
	}

	public void setLo(String lo) {
		this.lo = lo;
	}
}
