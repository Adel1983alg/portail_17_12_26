package dz.ba.portail.bean;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;

import org.primefaces.PrimeFaces;
import org.primefaces.event.RowEditEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.Formules;
import dz.ba.portail.model.FormulesComplement;
import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.FormuleComplementService;
import dz.ba.portail.service.FormulesService;
import dz.ba.portail.service.TableUploadComplementService;

@Component
//@RequestScoped
@ViewScoped
public class EditComplementBordereau implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6494827981047099532L;

	
	/*
	 * @Autowired TableUploadComplementService tUpComplement;
	 */
	@Autowired
	BordereauComplementService bcService;
	
	@Autowired
	FormuleComplementService fComplementService;
	
	private TableUploadComplement t;
	
	private BordereauComplement bc;
	
	private FormulesComplement formuleSelected;
	private FormulesComplement formuleBefor;
	
	
	@PostConstruct
	public void init() {
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
	    Long bordereauId= (Long) sessionMap.get("bo");
	    
	    System.err.println("edit comp id borderea: "+bordereauId);
		//t=tUpComplement.getTabUpComplement(bordereauId, "o");
		
		bc=bcService.getBordereauComplementById(bordereauId);
		System.err.println("edit comp id borderea:  + "+bc.getColor());
		
		/*
		 * Set< BordereauComplement> liBc=t.getBordereau();
		 * liBc.removeIf(bc->bc.getBordereauId().compareTo(bordereauId)!=0);
		 * for(BordereauComplement bc:liBc) { Set<FormulesComplement>
		 * liFc=bc.getFormulesc(); liFc.removeIf(fc->fc.getImage().equalsIgnoreCase("b")
		 * || fc.getImage().equalsIgnoreCase("r")); }
		 */
		
	}
	
	



	public EditComplementBordereau() {
		super();
		// TODO Auto-generated constructor stub
	}



	public TableUploadComplement getT() {
		return t;
	}



	public void setT(TableUploadComplement t) {
		this.t = t;
	}


	public FormulesComplement getFormuleSelected() {
		return formuleSelected;
	}


	public void setFormuleSelected(FormulesComplement formuleSelected) {
		this.formuleSelected = formuleSelected;
	}


	public FormulesComplement getFormuleBefor() {
		return formuleBefor;
	}


	public void setFormuleBefor(FormulesComplement formuleBefor) {
		this.formuleBefor = formuleBefor;
	}


	public BordereauComplement getBc() {
		return bc;
	}


	public void setBc(BordereauComplement bc) {
		this.bc = bc;
	}


	
	
	
}
