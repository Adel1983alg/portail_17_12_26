package dz.ba.portail.infra.converter;

import java.util.List;

import javax.enterprise.context.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Monnaie;
import dz.ba.portail.service.MonService;

@Component
//@FacesConverter(value = "roleConverter")
@RequestScoped
public class MonnaieConverter implements Converter<Monnaie> {

	@Autowired
	MonService mService;
	@Override
	public Monnaie getAsObject(FacesContext context, UIComponent component, String value) {
		// TODO Auto-generated method stub
		System.err.println("as object role converter: "+value);
		List<Monnaie> liMon=mService.getAllMonnaie();
		System.err.println("liMon: "+liMon.size());
		//liMon.removeIf(mon-> (mon.getCode().contains("/")) || !( mon.getDesignation().equalsIgnoreCase(value)));
		Monnaie m=mService.findByCode(value);
		return m;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Monnaie value) {
		// TODO Auto-generated method stub
		System.err.println("converter mon as string");
		if (value != null) {
        System.err.println("converter mon not null: "+value.getCode());
			return value.getCode();
        } else {
            System.err.println("null");
        	return null;
        }
	}

}
