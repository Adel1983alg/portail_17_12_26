package dz.ba.portail.infra.converter;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import javax.enterprise.context.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import javax.inject.Named;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Roles;
import dz.ba.portail.model.User;
import dz.ba.portail.service.RoleService;
import dz.ba.portail.service.UserSercvice;
@Component
//@FacesConverter(value = "roleConverter")
@RequestScoped
public class RoleConverter implements Converter<Roles>{
@Autowired
RoleService rService;

@Autowired
UserSercvice uService;
	
	@Override
	public Roles getAsObject(FacesContext context, UIComponent component, String value) {
		// TODO Auto-generated method stub
		//Roles ro=null;
		System.err.println("as object role converter: "+value);
		//Optional<Roles> r=rService.getRoleById(value);
		/*
		 * if(r.isPresent()) { ro=r.get(); }
		 */
		
	//List<Roles>	liRoles = rService.getAllRoles();
	//System.err.println("li role converter: "+liRoles.size());
	Roles	ro=rService.getRoleByName(value);
	//Set<User> users=  ro.getUser();
		
		//System.err.println("as object role: "+ro.getRoleId());
		return ro;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Roles value) {
		// TODO Auto-generated method stub
		System.err.println("as string role converter "+value.getRoleName());
		return value.getRoleName();
	}

}
