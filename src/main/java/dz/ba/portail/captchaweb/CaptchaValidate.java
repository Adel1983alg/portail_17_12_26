package dz.ba.portail.captchaweb;

import java.io.Serializable;

import javax.faces.event.AjaxBehaviorListener;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named
@ViewScoped
public class CaptchaValidate implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 6742797508901322653L;
	private String cap;

	public void val(AjaxBehaviorListener event) {
	System.err.println("ds val");
		//return null;	
	}
	
	
	public String getCap() {
		System.err.println("ds get");
		return cap;
	}

	public void setCap(String cap) {
		System.out.println("ds set");
		this.cap = cap;
	}
}
