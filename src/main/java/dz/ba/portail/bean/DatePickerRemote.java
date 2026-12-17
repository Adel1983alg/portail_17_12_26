package dz.ba.portail.bean;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.primefaces.event.SelectEvent;
import org.springframework.stereotype.Component;

//@Component
//@RequestScoped
public class DatePickerRemote implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -4562015830150638151L;

	public void execute() {
		System.err.println("edd");
	}
	
	public void handleMonthSelect(SelectEvent event) {
	    Date date = (Date) event.getObject();
	    //Add facesmessage
	    
	    System.err.println("month date picker: "+date);
	    
	}
	
	public void handleDateSelect(SelectEvent event) {
	    
		Date date = (Date) event.getObject();
	    //Add facesmessage
	    
	    System.err.println("dat picker: "+date);
	    FacesContext facesContext = FacesContext.getCurrentInstance();
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Date Selected", format.format(event.getObject())));
	    
	}
}
