package dz.ba.portail.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.transaction.Transactional;

import org.primefaces.PrimeFaces;
import org.primefaces.event.CloseEvent;
import org.primefaces.event.SelectEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.Files;
import dz.ba.portail.model.Nature_Document;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.service.NatureDocService;

@Component
@ViewScoped
public class SecteurForm implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5551947440547627084L;

	@Autowired
	SessionMB sessionMB;
	
	private String className;
	private String buttonName;
	private String iClass;
	private Nature_Document nature;
	private List<Nature_Document> listNatureDocument;
	private List<Nature_Document> filteredValue;
	private Nature_Document selectedTransaction;
	private Nature_Document tr;
	@Autowired
	NatureDocService nService;
	private boolean edit;
	
	@PostConstruct
	public void init() {
		
		System.err.println("init secteur");
		
		listNatureDocument=new ArrayList<Nature_Document>();
		listNatureDocument=nService.getAllNatureDoc();
		System.err.println("list nature size: "+listNatureDocument.size());
		
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
		
	}
	
	public String clear() {
		System.err.println("clear");
		this.selectedTransaction=null;
		//this.selectedTransaction=new TransactionBanque();
		//tr = new TransactionBanque();
		//id = null;
		return "";
	}

	public void clear1() {
		System.err.println("clear 1");
		this.selectedTransaction=null;
		//this.selectedTransaction=new TransactionBanque();
		//tr = new TransactionBanque();
		//id = null;
		
	}

	public void handleClose(CloseEvent event) {
	    //Add facesmessage
		System.err.println("close");
		this.selectedTransaction=null;
	}

	public boolean isNew() {
		return tr == null || tr.getCodeNatureDocument() == null;

	}

	public void select(SelectEvent<Files> event) {
		System.err.println("select");
		
		System.err.println("sel : " + event.getObject().getCodeFile());
		if (this.selectedTransaction == null) {
			System.err.println("null select");
			this.selectedTransaction = new Nature_Document();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			iClass="fa fa-plus pull-left";
			System.err.println("edit: " + edit);
		} else {
			System.err.println("not new select");
			edit = false;
			
			
			buttonName="Modifier";
			className="btnEdit";
			iClass="fa fa-edit pull-left";
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			//System.err.println("edit: " + edit+" organisme: "+organisme.getOrganismename());

		}
	}

	public void openNew() {
	System.err.println("open new");
		if (this.selectedTransaction == null) {
			System.err.println("null ----> new");
			this.selectedTransaction = new Nature_Document();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
					System.err.println("edit: " + edit);
		} else {
			System.err.println("not null ----> not new ---> edit user: "+this.selectedTransaction.getCodeNatureDocument());
			edit = false;
			
			buttonName="Modifier";
			className="btnEdit";
			
		}
	}

	@Transactional
	public void save() {
		

		String msg;
		System.err.println("ds save: "+this.selectedTransaction);
		
		
	System.err.println("verifier existance");

	Example<Nature_Document> example=Example.of(this.selectedTransaction);
	boolean exist=nService.verifierExiste(example);

	System.err.println("exiset: "+exist);

	if(exist) {
		System.err.println("le secteur existe");
		PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
		// change 14/6/21 PrimeFaces.current().ajax().update("msgs","f:table");
		msg="le Secteur existe déja";
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						msg));
	}else {
		System.err.println("la secteur non");
		
		if (this.selectedTransaction.getCodeNatureDocument() == null) {
	        System.err.println("save file new null"); 
			//envoi=new Envoi();
			tr=new Nature_Document();
	        
		    tr.setCodeNatureDocument(this.selectedTransaction.getCodeNatureDocument());
			tr.setAbreviation(this.selectedTransaction.getAbreviation());
			tr.setDescriptionNatureDocument(this.selectedTransaction.getDescriptionNatureDocument());
			tr.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());
			tr.setClassNatureDocument("");
			tr.setIconNatureDocument("");
			
			
			Nature_Document trSaved=nService.saveFile(tr);
			System.err.println("nature saved: " + trSaved.getCodeNatureDocument());
			//this.selectedTransaction.setIdfiles(trSaved.getIdfiles());
			
			listNatureDocument= nService.getAllNatureDoc();
			msg = "Nature document created successfully";
		} else {
			System.err.println("save file not null");
			//**********uService.add(this.selectedUser);
			nService.saveFile(this.selectedTransaction);
			msg = "Nature document updated successfully";
		}
		
		//allTransaction= fService.getListFiles();
		
		System.err.println("after save all file: "+listNatureDocument.size());
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
						msg));


		// change 14/6/21 addDetailMessage(msg);
		 PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
	 PrimeFaces.current().ajax().update("msgs","fTR:table");
		
		
	}
}
	
	public void change() {
		
		System.err.println("change: "+this.selectedTransaction);
		
		Example<Nature_Document> example=Example.of(this.selectedTransaction);
		boolean existe =nService.verifierExiste(example);
		System.err.println("existe: "+existe);
		if(existe) {
			System.err.println("user existe");
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
							"Code Nature: "+this.selectedTransaction.getCodeNatureDocument()+" existe,Veuillez modifier!"));
		}
	}
	
public void changeLib() {
		
		System.err.println("change lib: "+this.selectedTransaction.getLibNatureDocument());
		Nature_Document trE=new Nature_Document(this.selectedTransaction.getLibNatureDocument());
		
		//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
		//Example<TransactionBanque> example=Example.of(trE);
		Example<Nature_Document> example=Example.of(trE);
		boolean existe =nService.verifierExiste(example);
		System.err.println("existe: "+existe);
		if(existe) {
			System.err.println("user existe");
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
							"Libélé: "+this.selectedTransaction.getCodeNatureDocument()+" existe,Veuillez modifier!"));
		}
	}

	public String getClassName() {
		return className;
	}

	public void setClassName(String className) {
		this.className = className;
	}

	public String getButtonName() {
		return buttonName;
	}

	public void setButtonName(String buttonName) {
		this.buttonName = buttonName;
	}

	public String getiClass() {
		return iClass;
	}

	public void setiClass(String iClass) {
		this.iClass = iClass;
	}

	public Nature_Document getNature() {
		return nature;
	}

	public void setNature(Nature_Document nature) {
		this.nature = nature;
	}

	public List<Nature_Document> getListNatureDocument() {
		return listNatureDocument;
	}

	public void setListNatureDocument(List<Nature_Document> listNatureDocument) {
		this.listNatureDocument = listNatureDocument;
	}

	public List<Nature_Document> getFilteredValue() {
		return filteredValue;
	}

	public void setFilteredValue(List<Nature_Document> filteredValue) {
		this.filteredValue = filteredValue;
	}

	public Nature_Document getSelectedTransaction() {
		return selectedTransaction;
	}

	public void setSelectedTransaction(Nature_Document selectedTransaction) {
		this.selectedTransaction = selectedTransaction;
	}

	public Nature_Document getTr() {
		return tr;
	}

	public void setTr(Nature_Document tr) {
		this.tr = tr;
	}

	public boolean isEdit() {
		return edit;
	}

	public void setEdit(boolean edit) {
		this.edit = edit;
	}
}
