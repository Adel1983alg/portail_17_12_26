package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.view.ViewScoped;
import javax.transaction.Transactional;

import org.apache.commons.collections4.ComparatorUtils;
import org.primefaces.PrimeFaces;
import org.primefaces.event.CloseEvent;
import org.primefaces.event.SelectEvent;
import org.primefaces.event.TransferEvent;
import org.primefaces.model.DualListModel;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.filter.FilterConstraint;
import org.primefaces.util.LocaleUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.github.adminfaces.template.exception.BusinessException;

import dz.ba.portail.infra.model.LazySorter;
import dz.ba.portail.model.DTD_SCHEMA;
import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Echeancier;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.MediaType;
import dz.ba.portail.model.Nature_Document;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.service.DTD_SCHEMA_SERVICE;
import dz.ba.portail.service.DirectionService;
import dz.ba.portail.service.EcheancierService;
import dz.ba.portail.service.FilesService;
import dz.ba.portail.service.MediaTypeService;
import dz.ba.portail.service.NatureDocService;
import dz.ba.portail.service.OrganismeService;

@Component
@ViewScoped
public class DirectionForm implements Serializable{



	/**
	 * 
	 */
	private static final long serialVersionUID = 9054563988858676458L;
	@Autowired
	SessionMB sessionMB;
	
	
	private Direction tr;
	private Direction selectedTransaction;
	private LazyDataModel<Direction> transaBanques;
    List<Direction > allTransaction;
	
	private boolean edit;
	
	private Status status;
	private List<Status> statusList;
	private List<Direction> filteredValue;
	
	
	
	private Long id;
	private String className;
	private String buttonName;
	private String iClass;
	
	private LocalDate dateValeur;
private String canEdit;
private boolean contain;
private List<Direction> liDirection=new ArrayList<Direction>();
private List<Organisme> organismeList;

@Autowired
OrganismeService oService;

@Autowired
FilesService fService;

@Autowired
DirectionService dService;

private boolean show=false;
private String display="n";



@PostConstruct
public void init() {
	

	System.err.println("init direction form");
	
	
	
	System.err.println("id organisme: "+sessionMB.getId_organisme());
	organismeList = oService.getAllOrganisme();
	
	allTransaction= dService.getAllDirection(); //tBanqService.getAllByUsername(sessionMB.getCurrentUser());   //tBanqService.getAll();
	System.err.println("all size: "+allTransaction.size());
	
	
	buttonName="Ajouter";
	className="btnAdd";
	iClass="fa fa-plus pull-left";
	
	
	
	
	transaBanques=new LazyDataModel<Direction>() {
		
		/**
		 * 
		 */
		private static final long serialVersionUID = 3435533184756982394L;

		@Override
		public String getRowKey(Direction transactionBanque) {
			System.err.println("all row key : "+allTransaction.size());  // il ya un rowKey null du dialog car il na pas encore été commited
			//System.err.println("tr row key : "+transactionBanque.getCodeNum()+" id: "+transactionBanque.getIdorganisme());
			
			//return String.valueOf(transactionBanque.getIdTransactionBanque());
			return transactionBanque.getIddirection()!=null ?  String.valueOf(transactionBanque.getIddirection()) :null;
		}

		@Override
		public int getRowCount() {
			return super.getRowCount();
		}

		@Override
		/*
		 * public User getRowData(String key) { return uService.getUser(new Long(key));
		 * }
		 */
		
		public Direction getRowData(String rowKey) {
	        System.err.println("get row data: "+rowKey+" all transac: "+allTransaction.size());
	        //allTransaction= tBanqService.getAllByOrganismeId(sessionMB.getId_organisme());
			if(rowKey!=null) {
				System.err.println("row data key not null: "+rowKey);
				for (Direction envoi : allTransaction) {
		            //System.err.println("in get row data for transaction code: "+envoi.getCodeNum()+" envoi id: "+envoi.getIdorganisme());
		        	if (envoi.getIddirection().equals(rowKey)) {
		                //System.err.println("in get row data transaction found: "+envoi.getCodeNum()+" row key: "+rowKey);
		        		return envoi;
		            }
		        }
			}
	        

	        return null;
	    }
		
		@Override
		public List<Direction> load(int first, int pageSize, Map<String, SortMeta> sortBy,
				Map<String, FilterMeta> filterBy) {

			// TODO Auto-generated method stub
			/*long rowCount=0;
			if(allTransaction.size()!=0) {*/
			long	rowCount = allTransaction.stream().filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).count();	
			
			

			
			System.err.println("ds load: "+first+" size: "+pageSize);
			Pageable paging=PageRequest.of(first/pageSize, pageSize);
			System.err.println("paging offset: "+paging.getOffset()+" page number: "+paging.getPageNumber()
			+" page size: "+paging.getPageSize());
			
			Page<Direction> pageUser=dService.getPageableListDirection(paging);
			//System.err.println("page user: "+pageUser.getSize()+" number: "+pageUser.getNumber() +" number element: "+pageUser.getNumberOfElements()+" total page: "+pageUser.getTotalPages());
			if(pageUser.hasContent()) {
				//System.err.println("has content");
			}else {
				//System.err.println("no content");
			}
				
			
			List<Direction> liTransactPage=pageUser.getContent();
			//System.err.println("li files page: "+liTransactPage.size());
			long rowCountPage=pageUser.getTotalElements();
			
			setRowCount((int) rowCountPage);//rowCount);
			return liTransactPage;
		}
		
	};

	
	
	

}


public String clear() {
	System.err.println("clear");
	this.selectedTransaction=null;
	
	return "";
}

public void clear1() {
	System.err.println("clear 1");
	this.selectedTransaction=null;
	
	
}

public void handleClose(CloseEvent event) {
    //Add facesmessage
	System.err.println("close");
	this.selectedTransaction=null;
}

public boolean isNew() {
	return tr == null || tr.getIddirection() == null;

}

public void select(SelectEvent<Organisme> event) {
	//System.err.println("select");
	
	//System.err.println("sel : " + event.getObject().getCodeNum());
	if (this.selectedTransaction == null) {
		//System.err.println("null select");
		this.selectedTransaction = new Direction();
		edit = true;
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
		//System.err.println("edit: " + edit);
	} else {
		//System.err.println("not new select");
		edit = false;
		show=false;
		
		buttonName="Modifier";
		className="btnEdit";
		iClass="fa fa-edit pull-left";
		

	}
}

public void openNew() {
//System.err.println("open new");
	if (this.selectedTransaction == null) {
		//System.err.println("null ----> new");
		this.selectedTransaction = new Direction();
		edit = true;
		buttonName="Ajouter";
		className="btnAdd";
		
				//System.err.println("edit: " + edit);
	} else {
		//System.err.println("not null ----> not new ---> edit user: "+this.selectedTransaction.getCodeNum());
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

//Example<Organisme> example=Example.of(this.selectedTransaction);
//boolean exist=oService.verifierExiste(example);

/*
 * if(exist) { System.err.println("organisme existe");
 * PrimeFaces.current().executeScript("PF('dlgLogin').hide() "); // change
 * 14/6/21 PrimeFaces.current().ajax().update("msgs","f:table");
 * msg="l'organisme existe déja";
 * FacesContext.getCurrentInstance().addMessage("msgs", new
 * FacesMessage(FacesMessage.SEVERITY_FATAL, "Error", msg)); }
 */	
	
	if (this.selectedTransaction.getIddirection() == null) {
        System.err.println("save organisme new null"); 
		//envoi=new Envoi();
		tr=new Direction();
        
	//	tr.setStatus(Status.ACTIVER);
	//	tr.setCreatedBy(sessionMB.getCurrentUser());
	//	tr.setDateSys(LocalDate.now());
		

		//tr.setOrganisme(this.selectedTransaction.getOrganisme());
		tr.setIddirection(this.selectedTransaction.getIddirection());
		tr.setDirectionname(this.selectedTransaction.getDirectionname());
		tr.setIdOrganisme(this.selectedTransaction.getIdOrganisme());
		
		Direction trSaved=dService.saveDirection(tr);
		System.err.println("direction saved: " + trSaved.getIddirection());
		
		allTransaction= dService.getAllDirection();
		msg = "Direction created successfully";
	} else {
		System.err.println("save org not null");
		//**********uService.add(this.selectedUser);
		//this.selectedTransaction.setSetFilesOrg(new HashSet<Files>(filesList.getTarget()));  //get list of roles no session
		dService.saveDirection(this.selectedTransaction);
		msg = "Direction  updated successfully";
	}
	
	//allTransaction= fService.getListFiles();
	
	System.err.println("after save all org: "+allTransaction.size());
	FacesContext.getCurrentInstance().addMessage("msgs",
			new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
					msg));


	// change 14/6/21 addDetailMessage(msg);
	 PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
 PrimeFaces.current().ajax().update("msgs","fTR:table");
	
	

}






public void findUserById(Long id) {
    if (id == null) {
        throw new BusinessException("Provide Transaction ID to load");
    }
    //selectedTransaction.add(tBanqService.getByID(id));
}

private boolean filter(FacesContext context, Collection<FilterMeta> filterBy, Object o) {
	boolean matching = true;

	for (FilterMeta filter : filterBy) {
		FilterConstraint constraint = filter.getConstraint();
		Object filterValue = filter.getFilterValue();

		try {
			Object columnValue = String.valueOf(o.getClass().getField(filter.getField()).get(o));
			matching = constraint.isMatching(context, columnValue, filterValue, LocaleUtils.getCurrentLocale());
		} catch (ReflectiveOperationException e) {
			matching = false;
		}

		if (!matching) {
			break;
		}
	}

	return matching;
}

public void changeID() {
	
	System.err.println("change id direction: "+this.selectedTransaction.getIddirection());
	Direction trE=new Direction();
	trE.setIddirection(this.selectedTransaction.getIddirection());
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Direction> example=Example.of(trE);
	boolean existe =dService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("code direction");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Code direction : "+this.selectedTransaction.getIddirection()+" existe,Veuillez modifier!"));
	}else {
		show=false;
	}
}


public void changeName(AjaxBehaviorEvent a) {
	System.err.println("abr Action");
	
	System.err.println("change abreviatio org: "+this.selectedTransaction.getDirectionname());
	Direction trE=new Direction();
	trE.setDirectionname(this.selectedTransaction.getDirectionname());
	
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Direction> example=Example.of(trE);
	boolean existe =dService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("abreviation existe");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"le Nom de la direction  : "+this.selectedTransaction.getDirectionname()+" existe,Veuillez modifier!"));
	}else {
		show=false;
	}
}



public boolean isEdit() {
	return edit;
}
public void setEdit(boolean edit) {
	this.edit = edit;
}
public Status getStatus() {
	return status;
}
public void setStatus(Status status) {
	this.status = status;
}
public List<Status> getStatusList() {
	return statusList;
}
public void setStatusList(List<Status> statusList) {
	this.statusList = statusList;
}

public Long getId() {
	return id;
}
public void setId(Long id) {
	this.id = id;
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
public LocalDate getDateValeur() {
	return dateValeur;
}
public void setDateValeur(LocalDate dateValeur) {
	this.dateValeur = dateValeur;
}
public String getCanEdit() {
	return canEdit;
}
public void setCanEdit(String canEdit) {
	this.canEdit = canEdit;
}
public boolean isContain() {
	return contain;
}
public void setContain(boolean contain) {
	this.contain = contain;
}


public List<Direction> getLiDirection() {
	return liDirection;
}


public void setLiDirection(List<Direction> liDirection) {
	this.liDirection = liDirection;
}


public boolean isShow() {
	return show;
}


public void setShow(boolean show) {
	this.show = show;
}


public String getDisplay() {
	return display;
}


public void setDisplay(String display) {
	this.display = display;
}



public Direction getTr() {
	return tr;
}


public void setTr(Direction tr) {
	this.tr = tr;
}


public Direction getSelectedTransaction() {
	return selectedTransaction;
}


public void setSelectedTransaction(Direction selectedTransaction) {
	this.selectedTransaction = selectedTransaction;
}


public LazyDataModel<Direction> getTransaBanques() {
	return transaBanques;
}


public void setTransaBanques(LazyDataModel<Direction> transaBanques) {
	this.transaBanques = transaBanques;
}


public List<Direction> getFilteredValue() {
	return filteredValue;
}


public void setFilteredValue(List<Direction> filteredValue) {
	this.filteredValue = filteredValue;
}


public List<Organisme> getOrganismeList() {
	return organismeList;
}


public void setOrganismeList(List<Organisme> organismeList) {
	this.organismeList = organismeList;
}





}
