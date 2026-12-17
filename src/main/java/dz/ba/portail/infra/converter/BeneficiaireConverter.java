package dz.ba.portail.infra.converter;

import javax.enterprise.context.RequestScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

import org.springframework.stereotype.Component;

import dz.ba.portail.bean.FileUploadController;
import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.util.BeneficiaireMatchResult;

@FacesConverter(value = "beneficiaireConverter",managed = true)
//@Component
//@FacesConverter(value = "roleConverter")
//@RequestScoped
public class BeneficiaireConverter implements Converter<Beneficiaire> {

	@Override
    public Beneficiaire getAsObject(FacesContext context, UIComponent component, String value) {
       System.err.println("as object with value: "+value);
    	if (value == null || value.trim().isEmpty()) {
            //System.err.println("as object value is null or empty: "+value);
        	return null;
        }
    	try {
		        FileUploadController controller = context.getApplication().evaluateExpressionGet(context, "#{fileUploadController}", FileUploadController.class);
		        if (controller == null || controller.getResultBenef() == null) {
	                //System.out.println("CONVERTER: Controller or resultBenef is null");
	                return null;
	            }
				/*
				 * Long id = Long.valueOf(value); System.err.println("as object id: "+id);
				 * return controller.findBeneficiaireById(id);
				 */
		     // Simply try to find the Beneficiaire with the given ID (value)
		        Long id = Long.valueOf(value);
		        System.err.println("as object id: "+id);
		        for (BeneficiaireMatchResult result : controller.getResultBenef()) {
	                for (Beneficiaire benef : result.getDbMatches()) {
	                    if (benef.getIdBenef() != null && benef.getIdBenef().equals(id)) {
	                        //System.out.println("CONVERTER: Found match: " + benef.getNomBeneficiaire());
	                        return benef;
	                    }
	                }
	            }
	            
	            //System.out.println("CONVERTER: No beneficiaire found with NIN: " + value);
	            return null;
    	} catch (NumberFormatException e) {
           // System.err.println("CONVERTER: Invalid ID format: " + value);
            return null;
        
    	 } catch (Exception e) {
             //System.out.println("CONVERTER: Error in getAsObject: " + e.getMessage());
             //e.printStackTrace();
             return null;
         }
    }
	
	
    @Override
    public String getAsString(FacesContext context, UIComponent component, Beneficiaire value) {
       //System.err.println("as string with value: "+value.getIdBenef());
    	if (value == null || value.getIdBenef() == null) {
        	//System.err.println("as String value is null or empty: "+value);
        	return "";
        }
       // return String.valueOf(value.getIdBenef());
    	try {
            if (value instanceof Beneficiaire) {
                Beneficiaire beneficiaire = (Beneficiaire) value;
                String idString = beneficiaire.getIdBenef().toString();
                //System.out.println("Converter getAsString: converted " +     beneficiaire.getIdBenef() + " to ID " + idString);
                return idString;
            } else {
                //System.out.println("Converter getAsString: value is not a Beneficiaire: " + value.getClass());
                return value.toString();
            }
        } catch (Exception e) {
            //System.err.println("Error in converter getAsString: " + e.getMessage());
            e.printStackTrace();
            return "";
        }
    }

	

    
}
