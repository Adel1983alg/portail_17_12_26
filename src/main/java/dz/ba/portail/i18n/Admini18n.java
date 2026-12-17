package dz.ba.portail.i18n;

//import java.awt.event.ActionListener;
import java.io.Serializable;
import java.util.Locale;
import java.util.Map;

//import javax.annotation.ManagedBean;
import javax.enterprise.context.RequestScoped;
//import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
//import javax.faces.event.ActionEvent;
//import javax.faces.event.ValueChangeEvent;
//import javax.inject.Inject;
import javax.inject.Named;

//import org.springframework.stereotype.Component;
//import org.springframework.web.context.annotation.ApplicationScope;
//import org.springframework.web.context.annotation.SessionScope;

import dz.ba.portail.bean.SessionMB;

@Named
//@SessionScoped  15/8/22
@RequestScoped
public class Admini18n implements Serializable{

	/**
	 * 
	 */
	@Inject
	SessionMB session;
	private static final long serialVersionUID = -7929760449865909038L;

	/*
	 * private String locale= "fr"; // removed 27/09/26 "en";
	 * 
	 * 
	 * 
	 * public String getLocale() { return locale; }
	 * 
	 * 
	 * 
	 * public void setLocale(String locale) { this.locale = locale; }
	 */



	public void localChanged() {
		//System.out.println("locale: "+locale);
		//event.getFacesContext().getExternalContext().ge
		Map<String,String> params =
                FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
	 String  newLocale = params.get("local"); //local;
		/* added 26/09/26 and  removed 28/90/26 
		 * if (newLocale == null || newLocale.trim().isEmpty()) { return; }
		 */
	  
	  if (!"fr".equals(newLocale)
              && !"en".equals(newLocale)
              && !"ar".equals(newLocale)) {
          newLocale = "fr";
      }

      FacesContext fc = FacesContext.getCurrentInstance();

      if (fc != null && fc.getViewRoot() != null) {
          fc.getViewRoot().setLocale(new Locale(newLocale));
      }

      newLocale = newLocale.toLowerCase();
		System.out.println("local admin: "+newLocale);
		FacesContext.getCurrentInstance().getViewRoot().setLocale(new Locale(newLocale));
		session.setLoca(newLocale);
		//return "";
	}
}
