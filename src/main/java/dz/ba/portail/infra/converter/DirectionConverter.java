package dz.ba.portail.infra.converter;

import java.util.Map;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;

import dz.ba.portail.model.Direction;

public class DirectionConverter implements Converter<Direction>{

	@Override
	public Direction getAsObject(FacesContext context, UIComponent component, String value) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Direction value) {
		// TODO Auto-generated method stub
		if (value != null) {
            return String.valueOf(value.getDirectionname());
        } else {
            return null;
        }
	}

	
	
}
