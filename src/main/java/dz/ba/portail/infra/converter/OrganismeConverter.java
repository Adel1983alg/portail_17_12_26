package dz.ba.portail.infra.converter;

import javax.enterprise.context.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Organisme;
import dz.ba.portail.service.OrganismeService;

@Component
//@FacesConverter(value = "roleConverter")
@RequestScoped
public class OrganismeConverter implements Converter<Organisme>{
	@Autowired
	OrganismeService oService;
	@Override
	public Organisme getAsObject(FacesContext context, UIComponent component, String value) {
		// TODO Auto-generated method stub
		System.err.println("org get as object: "+value);
		Organisme o=oService.getOrgByCode(value);
		return o;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Organisme value) {
		// TODO Auto-generated method stub
		System.err.println("get as string");
		//if (value != null) {
            System.err.println("converter org not null as string");			
			//return String.valueOf(value.getCodeNum());
           return  value.getOrganismename();
        //} else {
          //  return null;
        //}
	}

}
