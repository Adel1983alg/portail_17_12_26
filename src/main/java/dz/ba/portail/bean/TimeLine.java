package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;

import org.apache.poi.ss.formula.functions.T;
import org.primefaces.PrimeFaces;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.BordereauComplement;
import dz.ba.portail.model.FormulesComplement;
import dz.ba.portail.model.TableUploadComplement;
import dz.ba.portail.service.BordereauComplementService;
import dz.ba.portail.service.TableUploadComplementService;

@Component
@RequestScoped
//@ViewScoped
public class TimeLine implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -4735874463535543772L;

	@Autowired
	TableUploadComplementService tUpComplement;
	
	@Autowired
	BordereauComplementService bcService;
	
	private List<TableUploadComplement> liTableComplement= new ArrayList<>();
	private Set<TableUploadComplement> liTableComplementdateAsc= new HashSet<>();
	
	private List<BordereauComplement> liBc=new ArrayList<BordereauComplement>();
	
	private Set<BordereauComplement> liBordereaudateAsc= new HashSet<>();
	private TableUploadComplement tUp;
	private String fileN;
	private  LocalDate date;
	private LocalDateTime time;
	private String colo;
	@PostConstruct
	public void init() {
		
		//liTableComplement=tUpComplement.getAll();
		//liTableComplementdateAsc=tUpComplement.getAllTabUpByFormuleImage("o", "p");
		liBc=bcService.getListBordereauBy2ImageDateAsc("o", "p");
		/*
		 * for(TableUploadComplement t:liTableComplementdateAsc) {
		 * 
		 * liBordereaudateAsc=t.getBordereau(); for(BordereauComplement
		 * b:liBordereaudateAsc) {
		 * System.err.println("tc : "+b.getTableUploadC().getFilename());
		 * Set<FormulesComplement >lif=b.getFormulesc();
		 * System.err.println("form: "+lif.size());
		 * lif.removeIf(f->f.getImage().equalsIgnoreCase("b") ||
		 * f.getImage().equalsIgnoreCase("r"));
		 * System.err.println("form rem: "+lif.size()); }
		 * 
		 * }
		 */
		
		/*
		 * for(TableUploadComplement t:liTableComplement) { colo=t.getColor();
		 * date=t.getDateUpload(); fileN=t.getFilename(); time=t.getTimeUpload();
		 * 
		 * 
		 * 
		 * }
		 */
	}

	public void view(Long bordereauId) {
	    Map<String,Object> options=new HashMap<>();
	    options.put("modal", true);
	    options.put("draggable", true);
	    options.put("resizable", true);
	    options.put("width", "100%"); options.put("height", "100%");
	    options.put("contentWidth", "100%"); options.put("contentHeight", "100%");
		/*
		 * options.put("contentWidth", "100%"); options.put("contentHeight", "100%");
		 * options.put("responsive ", true); options.put("fitViewport", true);
		 */
	    
	    Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
	    sessionMap.put("bo", bordereauId);
		PrimeFaces.current().dialog().openDynamic("edit_complement",options,null);
	}

	public String getFileN() {
		return fileN;
	}

	public void setFileN(String fileN) {
		this.fileN = fileN;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public LocalDateTime getTime() {
		return time;
	}

	public void setTime(LocalDateTime time) {
		this.time = time;
	}

	public String getColo() {
		return colo;
	}

	public void setColo(String colo) {
		this.colo = colo;
	}

	public TableUploadComplement gettUp() {
		return tUp;
	}

	public void settUp(TableUploadComplement tUp) {
		this.tUp = tUp;
	}



	public List<TableUploadComplement> getLiTableComplement() {
		return liTableComplement;
	}



	public void setLiTableComplement(List<TableUploadComplement> liTableComplement) {
		this.liTableComplement = liTableComplement;
	}



	


	public Set<TableUploadComplement> getLiTableComplementdateAsc() {
		return liTableComplementdateAsc;
	}



	public void setLiTableComplementdateAsc(Set<TableUploadComplement> liTableComplementdateAsc) {
		this.liTableComplementdateAsc = liTableComplementdateAsc;
	}



	public Set<BordereauComplement> getLiBordereaudateAsc() {
		return liBordereaudateAsc;
	}



	public void setLiBordereaudateAsc(Set<BordereauComplement> liBordereaudateAsc) {
		this.liBordereaudateAsc = liBordereaudateAsc;
	}

	public List<BordereauComplement> getLiBc() {
		return liBc;
	}

	public void setLiBc(List<BordereauComplement> liBc) {
		this.liBc = liBc;
	}

	}
