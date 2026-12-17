package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDate;

import javax.enterprise.context.Dependent;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.ValidatorException;
import javax.transaction.Transactional;

import org.omnifaces.cdi.ViewScoped;
import org.omnifaces.util.Faces;
import org.primefaces.PrimeFaces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.service.UserSercvice;

import static com.github.adminfaces.template.util.Assert.has;
import static dz.ba.portail.util.Utils.addDetailMessage;

@Component
@ViewScoped
// removed 25/03/26 @Transactional

public class UsernamePassword implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 9164347418630591654L;
private Long id;
private User user;
private String userName;



private String pass;
private String rePass;
private String cryptOrNot;


String passOld=null;

@Autowired
UserSercvice uService;

@Autowired
PasswordEncoder passEncoder;




	public void init() {
        if (Faces.isAjaxRequest()) {
            //System.err.println("yes ajax request");
        	return;
        }
        if (has(userName)) {
            //System.err.println("has userName: "+userName);
        	user = uService.getUser1(userName, Status.ACTIVER);
        	passOld=user.getPassword();
        	cryptOrNot=user.getEmail();
        	// removed 14/06/26 System.err.println("old pass: "+passOld);
        } else {
            // removed 14/06/26 System.err.println("new user");
        	user = new User();
        }

	}
	
	
	@Transactional
	@PreAuthorize("hasRole('')" )
    public void save() {
        String msg;
        //System.err.println("ds save");
        //System.err.println("ds save userna: "+userName);System.err.println("ds save pass: "+pass);
       BCryptPasswordEncoder passEncode=new BCryptPasswordEncoder(); 
		
      // System.err.println("ds save user n: "+user.getUsername());
      // System.err.println("ds save user n: "+user.getIdUser());
      // System.err.println("ds save user n: "+user.getPassword());
      // System.err.println("ds save user rePasse: "+rePass);
		/*
		 * Authentication authentication
		 * =SecurityContextHolder.getContext().getAuthentication(); User u= (User)
		 * authentication.getPrincipal();
		 * System.err.println("auth get principal: pass : "+u.getPassword()+" usernam: "
		 * +u.getUsername());
		 */
       
     //user.setUsername(username);
     
       String newPass=  passEncode.encode(pass);
        System.err.println("new pass bcrypt: "+newPass);
       // user.setPassword(newPass);
        String newPa=passEncoder.encode(pass);
        System.err.println("new pass: "+newPa);
        user.setPassword(newPa);
        
        
        System.err.println("after: ");
        if (user.getIdUser() == null) {
          System.err.println("save user null");
        	
            msg = "Password is not updated ";
            FacesContext.getCurrentInstance().addMessage("msgs",
    				new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR",
    						msg)); 
        } else {
        	System.err.println("save user not null");
        	user.setUserupload("o"); // change user pass from default
        	user.setEmail("o");
        	uService.add(user);
        	
        	Authentication newAuth2=	SecurityContextHolder.getContext().getAuthentication();
        	Authentication newAuth = new UsernamePasswordAuthenticationToken(user.getUsername(),pass );
        	Authentication newAuth1 = new UsernamePasswordAuthenticationToken(user.getUsername(), newAuth2.getCredentials(),newAuth2.getAuthorities());
        	
        	UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user.getUsername(),newPa );
            
        	//SecurityContextHolder.getContext().setAuthentication(auth);
        	SecurityContextHolder.getContext().setAuthentication(newAuth1);
            msg = user.getUsername() + " ,you have updated your password successfully";
            
            FacesContext.getCurrentInstance().addMessage("msgs",new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",msg));
            PrimeFaces.current().ajax().update("msgs");
        }
        
        
        
		  
         
        
        // addDetailMessage(msg);
    }

    public void clear() {
        user = new User();
        id = null;
    }

	
	
	public boolean isNew() {
        return user == null || user.getIdUser() == null;
    }

	public void change() {
		
		System.err.println("change");
	}
	
	public void validatePassword(FacesContext context, UIComponent component, Object value) { 
		// Retrieve the value passed to this method String confirmPassword = (String) value; 
		// Retrieve the temporary value from the password field 
		UIInput passwordInput = (UIInput) component.findComponent("inptPasswordOld"); 
				String pass1 = (String) passwordInput.getLocalValue(); 
				System.err.println("old pass from input : "+pass1);
			BCryptPasswordEncoder passEncoder=new BCryptPasswordEncoder();
			
			if (pass1== null || passOld == null ) { 
				System.err.println("les pass sont null");
				
				String message = context.getApplication().evaluateExpressionGet(context, "pass null", String.class); 
				FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_ERROR, message, message); 
				throw new ValidatorException(msg); 
				
			}else {
					String enCodepass1=	passEncoder.encode(pass1);
					System.err.println("encode pass input: "+enCodepass1);
					switch (cryptOrNot) {
					case "n":
						System.err.println("validate pass case n");
						if(!(pass1.equals(passOld))) {
							System.err.println("valida pass1 passold not equal");
							String message = context.getApplication().evaluateExpressionGet(context, "pass not equal", String.class); 
							FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_ERROR, message, message); 
							throw new ValidatorException(msg); 
						}
						break;

					case "o":
						if(!(enCodepass1.equals(passOld))) {
							System.err.println("encode pass1 old are not equal");
							String message = context.getApplication().evaluateExpressionGet(context, "pass not equal", String.class); 
							FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_ERROR, message, message); 
							throw new ValidatorException(msg); 
						}
						break;
					default:
						break;
					}
					
					
				}
			
			}
	

	public Long getId() {
		return id;
	}


	public void setId(Long id) {
		this.id = id;
	}


	public User getUser() {
		return user;
	}


	public void setUser(User user) {
		this.user = user;
	}


	


	public String getPass() {
		return pass;
	}


	public void setPass(String pass) {
		this.pass = pass;
	}


	public String getUserName() {
		return userName;
	}


	public void setUserName(String userName) {
		this.userName = userName;
	}


	public String getRePass() {
		return rePass;
	}


	public void setRePass(String rePass) {
		this.rePass = rePass;
	}


	public String getCryptOrNot() {
		return cryptOrNot;
	}


	public void setCryptOrNot(String cryptOrNot) {
		this.cryptOrNot = cryptOrNot;
	}
}

