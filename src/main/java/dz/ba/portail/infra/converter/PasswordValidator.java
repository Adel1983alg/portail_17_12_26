package dz.ba.portail.infra.converter;

import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import javax.inject.Named;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import dz.ba.portail.CustomAuthenticationProvider;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.service.UserSercvice;

@Named
@FacesValidator(value = "passwordValidator",managed = true)
@RequestScoped
public class PasswordValidator implements Validator<Object> {

	@Autowired
	UserSercvice uService;
	
	@Autowired
	PasswordEncoder passEncoder;
	
	
    @Override
    public void validate(FacesContext context, UIComponent component,
        Object value) throws ValidatorException {


      String password = value.toString();
//System.err.println("password validator pass value: "+password);
String u=SecurityContextHolder.getContext().getAuthentication().getName();
//System.err.println("pass validator u: "+u);
User user = uService.getUser1(u, Status.ACTIVER);
String cryptOrNot=user.getEmail();
//System.err.println("pass validator crypt or not: "+cryptOrNot);
String old=user.getPassword();
 UIInput uiInputConfirmPassword = (UIInput) component.getAttributes().get("confirmPassword"); 
 String confirmPassword =  uiInputConfirmPassword.getSubmittedValue().toString();
  

      // Let required="true" do its job.
      if (password == null || password.isEmpty() || old == null || old.isEmpty()) {
            return;
      }

      switch (cryptOrNot) {
		case "n":
		     //System.err.println("pass validator case n: ");
		     if (!password.equals(old)) {
		         uiInputConfirmPassword.setValid(false);
		         throw new ValidatorException(new FacesMessage("Password must match confirm password"));
		       }
			break;

		case "o":
			//System.err.println("case o: "+passEncoder.matches(password, old));
			if(!passEncoder.matches(password, old) ) {
				//System.err.println("case o not match");
				uiInputConfirmPassword.setValid(false);
		         throw new ValidatorException(new FacesMessage("Password must match confirm password"));
			}
			break;

	default:
		break;
	}
      
	/* change 14/7/21
	 * if (!password.equals(old)) { uiInputConfirmPassword.setValid(false); throw
	 * new ValidatorException(new FacesMessage(
	 * "Password must match confirm password")); }
	 */

    }

}
