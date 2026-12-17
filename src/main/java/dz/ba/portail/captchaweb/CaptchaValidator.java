package dz.ba.portail.captchaweb;

import java.util.Map;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;
import javax.servlet.http.HttpServletRequest;

import org.primefaces.validate.ClientValidator;

@FacesValidator(value = "captchaValidator")
public class CaptchaValidator implements Validator<Object>, ClientValidator {

	@Override
	public void validate(FacesContext context, UIComponent component,
			Object value) throws ValidatorException {
		String captchaEntered = (String) value;

		System.out.println("captcha enter" + captchaEntered);

		FacesMessage message = null;

		try {

			 if (captchaEntered == null || captchaEntered.isEmpty()) {
				System.err.println("validator null or empty");
				message = new FacesMessage(
						"Please Enter Security Code shown in the image box");

		    }else {
				HttpServletRequest request = (HttpServletRequest) FacesContext
						.getCurrentInstance().getExternalContext().getRequest();
				javax.servlet.http.HttpSession session = request.getSession();
				String captcha = (String) session.getAttribute("captchaEnc");
				String captchaImg = (String) session.getAttribute("captcha");
				System.out.println("captcha G " + captcha+" captcha : "+captchaImg);
				if (!captchaEntered.equals(captcha)) {
					System.err.println("not equal");
					message = new FacesMessage("Captcha is invalid");
				}
				
				if (captchaEntered.equals(captchaImg)) {
					System.out.println("equal");
					message = new FacesMessage("Captcha is valid");
				}
			}

			if (message != null)
				throw new ValidatorException(message);

		} catch (Exception ex) {
			throw new ValidatorException(new FacesMessage(ex.getMessage()));
		}

	}

	@Override
	public Map<String, Object> getMetadata() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getValidatorId() {
		// TODO Auto-generated method stub
		return "captchaValidator";
	}

}
