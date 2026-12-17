package dz.ba.portail.bean;

import java.io.Serializable;



import org.springframework.stereotype.Component;

import org.springframework.web.context.annotation.SessionScope;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


//@Component
//@SessionScope
public class UserController  implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6755451829757853833L;

	
	private String userid;
	private String password;
	
	public String go() {
		
		return "Users/captcha.xhtml";
	}

	
	public UserController() {
		super();
		// TODO Auto-generated constructor stub
	}


	public String getUserid() {
		return userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	@Override
	public String toString() {
		return "UserController [userid=" + userid + ", password=" + password + "]";
	}

	public UserController(String userid, String password) {
		super();
		this.userid = userid;
		this.password = password;
	}
	
}
