package dz.ba.portail;

import java.io.Serializable;
import java.util.Map;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

import nl.captcha.Captcha;


import org.springframework.web.util.WebUtils;

public class CaptchaAuthenticationDetails implements Serializable {

	private static final long serialVersionUID = 8047091036777813803L;

	private final String answer;
	private final Captcha captcha;
	private String loc;

	
	public CaptchaAuthenticationDetails(HttpServletRequest req) {
		
		
		this.answer = req.getParameter("j_captcha");
		
		this.captcha = (Captcha) WebUtils.getSessionAttribute(req, "captcha");
		this.loc=req.getParameter("loc");
		
	}

	public String getLoc() {
		return loc;
	}

	public void setLoc(String loc) {
		this.loc = loc;
	}

	public String getAnswer() {
		return answer;
	}

	public Captcha getCaptcha() {
		return captcha;
	}

}
