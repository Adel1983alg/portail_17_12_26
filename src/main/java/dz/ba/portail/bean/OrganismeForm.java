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
import dz.ba.portail.service.EcheancierService;
import dz.ba.portail.service.FilesService;
import dz.ba.portail.service.MediaTypeService;
import dz.ba.portail.service.NatureDocService;
import dz.ba.portail.service.OrganismeService;

@Component
@ViewScoped
public class OrganismeForm implements Serializable{



	/**
	 * 
	 */
	private static final long serialVersionUID = 9054563988858676458L;
	@Autowired
	SessionMB sessionMB;
	
	
	private Organisme tr;
	private Organisme selectedTransaction;
	private LazyDataModel<Organisme> transaBanques;
    List<Organisme > allTransaction;
	
	private boolean edit;
	
	private Status status;
	private List<Status> statusList;
	private List<Organisme> filteredValue;
	
	
	
	private Long id;
	private String className;
	private String buttonName;
	private String iClass;
	
	private LocalDate dateValeur;
private String canEdit;
private boolean contain;
private List<Direction> liDirection=new ArrayList<Direction>();

@Autowired
OrganismeService oService;

@Autowired
FilesService fService;

private boolean show=false;
private String display="n";

private DualListModel<Files> filesList;
private List<Files> listFilesSource=new ArrayList<Files>();
private List<Files> listFilesTarget=new ArrayList<Files>();
private List<Files> liSourceNotInTarget=new ArrayList<Files>();

@PostConstruct
public void init() {
	

	System.err.println("init organisme form");
	
	
	
	System.err.println("id organisme: "+sessionMB.getId_organisme());
	
	
	allTransaction= oService.getAllOrganisme(); //tBanqService.getAllByUsername(sessionMB.getCurrentUser());   //tBanqService.getAll();
	System.err.println("all size: "+allTransaction.size());
	
	
	buttonName="Ajouter";
	className="btnAdd";
	iClass="fa fa-plus pull-left";
	
	
	
	
	transaBanques=new LazyDataModel<Organisme>() {
		
		/**
		 * 
		 */
		private static final long serialVersionUID = 3435533184756982394L;

		@Override
		public String getRowKey(Organisme transactionBanque) {
			System.err.println("all row key : "+allTransaction.size());  // il ya un rowKey null du dialog car il na pas encore été commited
			System.err.println("tr row key : "+transactionBanque.getCodeNum()+" id: "+transactionBanque.getIdorganisme());
			
			//return String.valueOf(transactionBanque.getIdTransactionBanque());
			return transactionBanque.getCodeNum()!=null ?  String.valueOf(transactionBanque.getCodeNum()) :null;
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
		
		public Organisme getRowData(String rowKey) {
	        System.err.println("get row data: "+rowKey+" all transac: "+allTransaction.size());
	        //allTransaction= tBanqService.getAllByOrganismeId(sessionMB.getId_organisme());
			if(rowKey!=null) {
				System.err.println("row data key not null: "+rowKey);
				for (Organisme envoi : allTransaction) {
		            System.err.println("in get row data for transaction code: "+envoi.getCodeNum()+" envoi id: "+envoi.getIdorganisme());
		        	if (envoi.getCodeNum().equals(rowKey)) {
		                System.err.println("in get row data transaction found: "+envoi.getCodeNum()+" row key: "+rowKey);
		        		return envoi;
		            }
		        }
			}
	        

	        return null;
	    }
		
		@Override
		public List<Organisme> load(int first, int pageSize, Map<String, SortMeta> sortBy,
				Map<String, FilterMeta> filterBy) {

			// TODO Auto-generated method stub
			/*long rowCount=0;
			if(allTransaction.size()!=0) {*/
			long	rowCount = allTransaction.stream().filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).count();	
			
			

			
			System.err.println("ds load: "+first+" size: "+pageSize);
			Pageable paging=PageRequest.of(first/pageSize, pageSize);
			System.err.println("paging offset: "+paging.getOffset()+" page number: "+paging.getPageNumber()
			+" page size: "+paging.getPageSize());
			
			Page<Organisme> pageUser=oService.getPageableListOrganisme(paging);
			System.err.println("page user: "+pageUser.getSize()+" number: "+pageUser.getNumber()
			+" number element: "+pageUser.getNumberOfElements()+" total page: "+pageUser.getTotalPages());
			if(pageUser.hasContent()) {
				System.err.println("has content");
			}else {
				System.err.println("no content");
			}
				
			
			List<Organisme> liTransactPage=pageUser.getContent();
			System.err.println("li files page: "+liTransactPage.size());
			long rowCountPage=pageUser.getTotalElements();
			System.err.println("row count page : "+rowCountPage);
			System.err.println("row count : "+rowCount);
			/*
			 * List<User> liUse = allEnvoi.stream().skip(first) .filter(o ->
			 * filter(FacesContext.getCurrentInstance(), filterBy.values(),
			 * o)).limit(pageSize) .collect(Collectors.toList());
			 */

			// sort
			if (!sortBy.isEmpty()) {
				List<Comparator<User>> comparators = sortBy.values().stream()
						.map(o -> new LazySorter(o.getField(), o.getOrder())).collect(Collectors.toList());
				Comparator<User> cp = ComparatorUtils.chainedComparator(comparators); // from apache
				//liUse.sort(cp);
			}

			// List<User> list = paginate(filter);

			// rowCount
			// setRowCount((int) count(filter));
			setRowCount((int) rowCountPage);//rowCount);
			return liTransactPage;
		}
		
	};

	statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
	
	List<Files> filesSource = new ArrayList<Files>();
    List<Files> filesTarget = new ArrayList<Files>();
    listFilesSource=fService.getListFiles();
    filesList=new DualListModel<Files>(filesSource, filesTarget);	
	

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
	return tr == null || tr.getCodeNum() == null;

}

public void select(SelectEvent<Organisme> event) {
	System.err.println("select");
	
	System.err.println("sel : " + event.getObject().getCodeNum());
	if (this.selectedTransaction == null) {
		System.err.println("null select");
		this.selectedTransaction = new Organisme();
		edit = true;
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
		System.err.println("edit: " + edit);
	} else {
		System.err.println("not new select");
		edit = false;
		show=false;
		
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
		this.selectedTransaction = new Organisme();
		edit = true;
		buttonName="Ajouter";
		className="btnAdd";
		//listFilesSource=fService.getListFiles();
	    filesList=new DualListModel<Files>(listFilesSource, new ArrayList<Files>());	
				System.err.println("edit: " + edit);
	} else {
		System.err.println("not null ----> not new ---> edit user: "+this.selectedTransaction.getCodeNum());
		edit = false;
		
		buttonName="Modifier";
		className="btnEdit";
		//Organisme=oService.
		Organisme oF=oService.getFilesByOrganismeCode(this.selectedTransaction.getCodeNum());          //organisme.getSetFilesOrg(); 
		System.err.println("oF abreviation: "+oF.getOrganismeAbreviation());
		
		Set<Files> setFileSource=oF.getSetFilesOrg();
		listFilesTarget=new ArrayList<Files>(setFileSource);
		if(setFileSource.size()!=0) {
			System.err.println("org alredy has file --> stream");
			
			  liSourceNotInTarget = listFilesSource.stream() // blue list info not in 			  complement 
					  .filter(f -> listFilesTarget.stream() .noneMatch(s ->
			  f.getCodeFile().equalsIgnoreCase(s.getCodeFile()) ))
			  .collect(Collectors.toList());
			 
			 //listFilesTarget=new ArrayList<Files>(setFileSource);
			
				//filesList=new DualListModel<Files>(liSourceNotInTarget, listFilesTarget);
			 
		}else {
			System.err.println("org na pas encore de fichier");
			//listFilesTarget=new ArrayList<Files>(setFileSource);
			liSourceNotInTarget=listFilesSource;
			//filesList=new DualListModel<Files>(liSourceNotInTarget, listFilesTarget);
		}
		
		filesList=new DualListModel<Files>(liSourceNotInTarget, listFilesTarget);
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
	
	if (this.selectedTransaction.getCodeNum() == null) {
        System.err.println("save organisme new null"); 
		//envoi=new Envoi();
		tr=new Organisme();
        
	//	tr.setStatus(Status.ACTIVER);
	//	tr.setCreatedBy(sessionMB.getCurrentUser());
	//	tr.setDateSys(LocalDate.now());
		

		//tr.setOrganisme(this.selectedTransaction.getOrganisme());
		tr.setCodeNum(this.selectedTransaction.getCodeNum());
		tr.setIdorganisme(this.selectedTransaction.getIdorganisme());
		tr.setOrganismeAbreviation(this.selectedTransaction.getOrganismeAbreviation());
		tr.setOrganismename(this.selectedTransaction.getOrganismename());
		
		tr.setCanAdd(this.selectedTransaction.getCanAdd());
		if(this.selectedTransaction.getOrganismeAbreviation()!=null) {
			tr.setImage_small(this.selectedTransaction.getOrganismeAbreviation()+"_S");
			tr.setImage_large(this.selectedTransaction.getOrganismeAbreviation()+"_L");
		}else {
			tr.setImage_small(this.selectedTransaction.getCodeNum()+"_S");
			tr.setImage_large(this.selectedTransaction.getCodeNum()+"_L");
		}
		
		Organisme trSaved=oService.saveOrg(tr);
		System.err.println("org saved: " + trSaved.getCodeNum());
		trSaved.getSetFilesOrg().addAll(filesList.getTarget());
		Organisme trSaved2=oService.saveOrg(trSaved);
		System.err.println("trs saved file: "+trSaved2.getCodeNum());
		
		allTransaction= oService.getAllOrganisme();
		msg = "Organisme created successfully";
	} else {
		System.err.println("save org not null");
		//**********uService.add(this.selectedUser);
		this.selectedTransaction.setSetFilesOrg(new HashSet<Files>(filesList.getTarget()));  //get list of roles no session
		oService.saveOrg(this.selectedTransaction);
		msg = "Organisme  updated successfully";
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


public void onTransfer(TransferEvent event) {
    System.err.println("before transfert size: "+filesList.getTarget().size());
	StringBuilder builder = new StringBuilder();
    for (Object item : event.getItems()) {
        builder.append(((Files) item).getFilesname()).append("<br />");
        System.err.println("file: "+ ((Files) item).getCodeFile());
        filesList.getTarget().add(((Files) item));
        
    }
List<Files> li=(List<Files>) event.getItems();
System.err.println("li size: "+li.size());

System.err.println("after transfert size: "+filesList.getTarget().size());
    FacesMessage msg = new FacesMessage();
    msg.setSeverity(FacesMessage.SEVERITY_INFO);
    msg.setSummary("Items Transferred");
    msg.setDetail(builder.toString());

    FacesContext.getCurrentInstance().addMessage(null, msg);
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

public List<String> completeModel(String query) {
    
	return allTransaction.stream().filter(c -> c.getCodeNum()
            .toLowerCase().contains(query.toLowerCase()))
            .map(Organisme::getCodeNum)
            .collect(Collectors.toList());

	
	//List<String> result = uService.getUser1(query, Status.ACTIVER);
    //return result;
}

public void change() {
	
	System.err.println("change: "+this.selectedTransaction);
	Example<Organisme> example=Example.of(this.selectedTransaction);
	boolean existe =oService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("code existe");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Code Organisme: "+this.selectedTransaction.getCodeNum()+" existe,Veuillez modifier!"));
	}else {
		show=false;
	}
}

public void changeID() {
	
	System.err.println("change id org: "+this.selectedTransaction);
	Organisme trE=new Organisme();
	trE.setIdorganisme(this.selectedTransaction.getIdorganisme());
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Organisme> example=Example.of(trE);
	boolean existe =oService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("Code commerce existe");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Code Organisme dans le commerce exterieur : "+this.selectedTransaction.getIdorganisme()+" existe,Veuillez modifier!"));
	}else {
		show=false;
	}
}

public void changeCode() {
	
	System.err.println("change code org: "+this.selectedTransaction);
	Organisme trE=new Organisme(this.selectedTransaction.getCodeNum());
	
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Organisme> example=Example.of(trE);
	boolean existe =oService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("code existe");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Code Organisme  : "+this.selectedTransaction.getCodeNum()+" existe,Veuillez modifier!"));
	}else {
		show=false;
	}
}

public void changeAbr(AjaxBehaviorEvent a) {
	System.err.println("abr Action");
	
	System.err.println("change abreviatio org: "+this.selectedTransaction.getOrganismeAbreviation());
	Organisme trE=new Organisme();
	trE.setOrganismeAbreviation(this.selectedTransaction.getOrganismeAbreviation());
	
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Organisme> example=Example.of(trE);
	boolean existe =oService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("abreviation existe");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Abreviation Organisme  : "+this.selectedTransaction.getOrganismeAbreviation()+" existe,Veuillez modifier!"));
	}else {
		show=false;
	}
}


public void changeName() {
	
	System.err.println("change org name: "+this.selectedTransaction);
	Organisme trE=new Organisme();
	trE.setOrganismename(this.selectedTransaction.getOrganismename());
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Organisme> example=Example.of(trE);
	boolean existe =oService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("org name existe");
		show=true;
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Organisme name  : "+this.selectedTransaction.getOrganismename()+" existe,Veuillez modifier!"));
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


public Organisme getTr() {
	return tr;
}


public void setTr(Organisme tr) {
	this.tr = tr;
}


public Organisme getSelectedTransaction() {
	return selectedTransaction;
}


public void setSelectedTransaction(Organisme selectedTransaction) {
	this.selectedTransaction = selectedTransaction;
}


public LazyDataModel<Organisme> getTransaBanques() {
	return transaBanques;
}


public void setTransaBanques(LazyDataModel<Organisme> transaBanques) {
	this.transaBanques = transaBanques;
}


public List<Organisme> getFilteredValue() {
	return filteredValue;
}


public void setFilteredValue(List<Organisme> filteredValue) {
	this.filteredValue = filteredValue;
}


public DualListModel<Files> getFilesList() {
	return filesList;
}


public void setFilesList(DualListModel<Files> filesList) {
	this.filesList = filesList;
}


public List<Files> getListFilesSource() {
	return listFilesSource;
}


public void setListFilesSource(List<Files> listFilesSource) {
	this.listFilesSource = listFilesSource;
}


public List<Files> getListFilesTarget() {
	return listFilesTarget;
}


public void setListFilesTarget(List<Files> listFilesTarget) {
	this.listFilesTarget = listFilesTarget;
}


public List<Files> getLiSourceNotInTarget() {
	return liSourceNotInTarget;
}


public void setLiSourceNotInTarget(List<Files> liSourceNotInTarget) {
	this.liSourceNotInTarget = liSourceNotInTarget;
}





}
