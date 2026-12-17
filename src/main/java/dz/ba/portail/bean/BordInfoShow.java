package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.BordereauInfo;
import dz.ba.portail.service.BordereauInfoService;

@Component
//@RequestScoped
@ViewScoped
public class BordInfoShow implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5438362061651762670L;
	
	@Autowired
	BordereauInfoService bInfoService;
	@Autowired
	SessionMB sessionMB;
	
	private List<BordereauInfo> liBinfo=new ArrayList<BordereauInfo>();
	
	@PostConstruct
	public void init() {
		System.err.println("ds init b info show");
		Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
		LocalDate l=   (LocalDate) sessionMap.get("da");
		System.err.println("da: "+l);
		liBinfo=bInfoService.getAllByDateValAndIdOrg(l, sessionMB.getId_organisme());
		System.err.println("li bord info show: "+liBinfo.size());
		
	}

	public List<BordereauInfo> getLiBinfo() {
		return liBinfo;
	}

	public void setLiBinfo(List<BordereauInfo> liBinfo) {
		this.liBinfo = liBinfo;
	}

}
