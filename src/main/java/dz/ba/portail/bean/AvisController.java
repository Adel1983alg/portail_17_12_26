package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;

import org.primefaces.PrimeFaces;
import org.primefaces.event.CloseEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Avis;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.TypeAvis;
import dz.ba.portail.service.AvisService;

@Component

@ViewScoped
public class AvisController implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -8535190557918774462L;
	
	@Autowired
	AvisService aService;
	@Autowired
	SessionMB sessionMB;
	
	private List<Avis> liAvis=new ArrayList<Avis>();
	private Avis selectedAvis;
	private List<TypeAvis> liTypeAvis;
	private TypeAvis typAvis;
	Avis av;
	
	@PostConstruct
	public void init() {
	
		liAvis=aService.getAllByUsernameAndOrganismeAndStatus(sessionMB.getCurrentUser(),sessionMB.getOrg_abreviation(), Status.ACTIVER);
		System.err.println("li avis size: "+liAvis.size());
		liTypeAvis=Arrays.asList(TypeAvis.BUGS,TypeAvis.COMMENT,TypeAvis.IMPROVED);
	}

	public void handleClose(CloseEvent event) {
        //Add facesmessage
		System.err.println("close");
		this.selectedAvis=null;
    }

	
	public void openNew() {

		if (this.selectedAvis == null) {
			System.err.println("null new");
			this.selectedAvis = new Avis();
			
			
			PrimeFaces.current().executeScript("PF('dlgLogin').show() ");
		}
		
	}
	
	public void save() {
		String msg = null;
		System.err.println("ds save");
		if (this.selectedAvis.getId_avis() == null) {
            System.err.println("save avis new null"); 
			
			av=new Avis();			
			av.setUsername(sessionMB.getCurrentUser());
			av.setDate_avis(LocalDate.now());
			av.setOrganisme(sessionMB.getOrg_abreviation());
			av.setContent_avis(this.selectedAvis.getContent_avis());
			av.setStatus(Status.ACTIVER);
			av.setType_avis(this.selectedAvis.getType_avis());
			switch (this.selectedAvis.getType_avis().toString()) {
			case "BUGS":
				av.setColor("red");
				break;

			case "COMMENT":
				av.setColor("blue");
				break;
				
			case "IMPROVED":
				av.setColor("orange");
				break;
			default:
				break;
			}
		
			
			Avis avSaved=aService.save(av);
			System.err.println("user saved: " + avSaved.getId_avis());
			
			msg = "Comments created successfully";
			if(avSaved.getId_avis()!=null) {
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Bonne réception",
								msg));
				liAvis=aService.getAllByUsernameAndOrganismeAndStatus(sessionMB.getCurrentUser(), sessionMB.getOrg_abreviation(), Status.ACTIVER);
			}
		}else {
			System.err.println("not null");
		}
		
	}
	
	public List<Avis> getLiAvis() {
		return liAvis;
	}

	public void setLiAvis(List<Avis> liAvis) {
		this.liAvis = liAvis;
	}


	public Avis getSelectedAvis() {
		return selectedAvis;
	}


	public void setSelectedAvis(Avis selectedAvis) {
		this.selectedAvis = selectedAvis;
	}


	public List<TypeAvis> getLiTypeAvis() {
		return liTypeAvis;
	}


	public void setLiTypeAvis(List<TypeAvis> liTypeAvis) {
		this.liTypeAvis = liTypeAvis;
	}


	public TypeAvis getTypAvis() {
		return typAvis;
	}


	public void setTypAvis(TypeAvis typAvis) {
		this.typAvis = typAvis;
	}

}
