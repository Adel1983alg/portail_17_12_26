package dz.ba.portail.bean;

import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
import javax.faces.view.ViewScoped;
import javax.transaction.Transactional;

import org.apache.commons.collections4.ComparatorUtils;
import org.primefaces.PrimeFaces;
import org.primefaces.event.CloseEvent;
import org.primefaces.event.SelectEvent;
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
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.TypeTransaction;
import dz.ba.portail.model.User;
import dz.ba.portail.service.DTD_SCHEMA_SERVICE;
import dz.ba.portail.service.EcheancierService;
import dz.ba.portail.service.FilesService;
import dz.ba.portail.service.MediaTypeService;
import dz.ba.portail.service.NatureDocService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.util.Utils;

@Component
@ViewScoped
//@Transactional
public class FileForm implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 768250042585968153L;

	@Autowired
	SessionMB sessionMB;
	@Autowired
	FilesService fService;
	@Autowired
	MediaTypeService mediaService;
	
	private Files tr;
	private Files selectedTransaction;
	private LazyDataModel<Files> transaBanques;
    List<Files > allTransaction;
	
	private boolean edit;
	
	private Status status;
	private List<Status> statusList;
	private List<Files> filteredValue;
	
	
	
	private Long id;
	private String className;
	private String buttonName;
	private String iClass;
	
	private LocalDate dateValeur;
private String canEdit;
private boolean contain;
private List<Direction> liDirection=new ArrayList<Direction>();
private List<Nature_Document> listNatureDocument;
private List<String> DTD_SCHEMAs=new ArrayList<String>();
private String dtd_schema;

@Autowired
DTD_SCHEMA_SERVICE dtdService;

private List<DTD_SCHEMA> DTD_SCHEMAs_Name=new ArrayList<DTD_SCHEMA>();
List<DTD_SCHEMA> DTD_SCHEMAs_Name_All=new ArrayList<DTD_SCHEMA>();
private DTD_SCHEMA dtdName_schemaName;
//private String dtdName_schemaName;

@Autowired
NatureDocService nService;
@Autowired
OrganismeService oService;

@Autowired
EcheancierService eService;
private List<Echeancier> echeancierList;
private List<String> listFunction=new ArrayList<String>();

@Autowired
MediaTypeService mService;
List<MediaType> liMediaType;
private MediaType mediaType;
private boolean show=true;
private String display="n";

private boolean defProv=false;

private List<Organisme> organismeList;
private Set<Organisme> organismeList1;
int sizeOrg=0;

@PostConstruct
public void init() {
	

	System.err.println("init ");
	
	
	
	System.err.println("id organisme: "+sessionMB.getId_organisme());
	organismeList = oService.getAllOrganisme();
	organismeList1=new HashSet<Organisme>(organismeList);
	System.err.println("li org: " + organismeList.size());System.err.println("set org: " + organismeList1.size());
	listFunction.add("copy");listFunction.add("copyBP");
	listNatureDocument=new ArrayList<Nature_Document>();
	listNatureDocument=nService.getAllNatureDoc();
	System.err.println("list nature size: "+listNatureDocument.size());
	DTD_SCHEMAs.add("DTD");DTD_SCHEMAs.add("SCHEMA");DTD_SCHEMAs.add("AUCUN");

	DTD_SCHEMAs_Name_All=dtdService.getAllDTD_SCHEMA();
	
	liDirection=(List<Direction>) oService.getDirectionByOrganismeId(sessionMB.getCode_organisme()).getDirectionCollection();
	System.err.println("li diection size: "+liDirection.size());
echeancierList=eService.getAllEcheancier();
System.err.println("echeancier size: "+echeancierList.size());
liMediaType=mService.getAllMediaType();

	allTransaction= fService.getListFiles(); //tBanqService.getAllByUsername(sessionMB.getCurrentUser());   //tBanqService.getAll();
	System.err.println("all files: "+allTransaction.size());
	
	
	buttonName="Ajouter";
	className="btnAdd";
	iClass="fa fa-plus pull-left";
	
	
	
	
	transaBanques=new LazyDataModel<Files>() {
		
		/**
		 * 
		 */
		private static final long serialVersionUID = 3435533184756982394L;

		@Override
		public String getRowKey(Files transactionBanque) {
			System.err.println("all row key : "+allTransaction.size());  // il ya un rowKey null du dialog car il na pas encore été commited
			System.err.println("tr row key : "+transactionBanque.getCodeFile()+" id: "+transactionBanque.getIdfiles());
			
			//return String.valueOf(transactionBanque.getIdTransactionBanque());
			return transactionBanque.getIdfiles()!=null ?  String.valueOf(transactionBanque.getIdfiles()) :null;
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
		
		public Files getRowData(String rowKey) {
	        System.err.println("get row data: "+rowKey+" all transac: "+allTransaction.size());
	        //allTransaction= tBanqService.getAllByOrganismeId(sessionMB.getId_organisme());
			if(rowKey!=null) {
				System.err.println("row data key not null: "+rowKey);
				for (Files envoi : allTransaction) {
		            System.err.println("in get row data for transaction code: "+envoi.getCodeFile()+" envoi id: "+envoi.getIdfiles());
		        	if (envoi.getIdfiles()== Integer.parseInt(rowKey)) {
		                System.err.println("in get row data transaction found: "+envoi.getIdfiles()+" row key: "+rowKey);
		        		return envoi;
		            }
		        }
			}
	        

	        return null;
	    }
		
		@Override
		public List<Files> load(int first, int pageSize, Map<String, SortMeta> sortBy,
				Map<String, FilterMeta> filterBy) {

			// TODO Auto-generated method stub
			/*long rowCount=0;
			if(allTransaction.size()!=0) {*/
			//long	rowCount = allTransaction.stream().filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).count();	
			
			
			List<Files> liTransactPage=new ArrayList<Files>();
			
			System.err.println("ds load: "+first+" size: "+pageSize);
			
			
			
			if(filterBy.size()!=0) {
				System.err.println("not all users: "+allTransaction.size());
				liTransactPage = allTransaction.stream().skip(first)
						.filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).limit(pageSize)
						.collect(Collectors.toList());
System.err.println("li use page: "+liTransactPage.size());
//rowCountPage=liUsePage.size();
setRowCount(liTransactPage.size());
			
			}else {
				System.err.println("filter 0");
				
				Pageable paging=PageRequest.of(first/pageSize, pageSize);
				Page<Files> pageUser=fService.getPageableListFiles(paging);
				
				
				liTransactPage=pageUser.getContent();
				System.err.println("li use page 0: "+liTransactPage.size());
				//rowCountPage=pageUser.getTotalElements();
				setRowCount((int) pageUser.getTotalElements());
				
			}
			
			
			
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
			//setRowCount((int) rowCountPage);//rowCount);
			return liTransactPage;
		}
		
	};

	statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
	liMediaType=mediaService.getAllMediaType();
	
	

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
	return tr == null || tr.getIdfiles() == null;

}

public void select(SelectEvent<Files> event) {
	System.err.println("select");
	
	System.err.println("sel : " + event.getObject().getCodeFile());
	if (this.selectedTransaction == null) {
		System.err.println("null select");
		this.selectedTransaction = new Files();
		edit = true;
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
		System.err.println("edit: " + edit);
	} else {
		System.err.println("not new select");
		System.err.println("org: "+this.selectedTransaction.getSetOrganisme().size());
		sizeOrg=this.selectedTransaction.getSetOrganisme().size();
		System.err.println("size org: "+sizeOrg);
		edit = false;
		System.err.println("def prov select: "+this.selectedTransaction.getDefProvNone());
		if(this.selectedTransaction.getDefProvNone().equalsIgnoreCase("n")) {
			defProv=false;
		}else {
			defProv=true;
		}
		
		List<DTD_SCHEMA> liDTD_SCHEMAs_Name=new ArrayList<DTD_SCHEMA>();
		dtd_schema=this.selectedTransaction.getControleType();
		System.err.println("dtd name --< controle type: "+dtd_schema);
		dtdName_schemaName=new DTD_SCHEMA();
		if(dtd_schema.equalsIgnoreCase("n")) {
			System.err.println("dtd schema n  --->  initialiser les valeur a n");
			this.selectedTransaction.setControleType("n");
			this.selectedTransaction.setDtdName_schemaName("n");
			this.selectedTransaction.setDtdPath_schemaPath("n");
			/*
			 * liDTD_SCHEMAs_Name=DTD_SCHEMAs_Name_All.stream().filter( e->
			 * e.getDtd_schema().equalsIgnoreCase("AUCUN") &&
			 * e.getDtd_schema_name().equalsIgnoreCase
			 * (this.selectedTransaction.getDtdName_schemaName() ) &&
			 * e.getDtd_schema_path().equalsIgnoreCase(this.selectedTransaction.
			 * getDtdPath_schemaPath())) .collect(Collectors.toList()); for(DTD_SCHEMA d:
			 * liDTD_SCHEMAs_Name) { dtdName_schemaName.setId(d.getId());
			 * dtdName_schemaName.setDtd_schema(this.selectedTransaction.getControleType());
			 * dtdName_schemaName.setDtd_schema_name(this.selectedTransaction.
			 * getDtdName_schemaName());
			 * dtdName_schemaName.setDtd_schema_path(this.selectedTransaction.
			 * getDtdPath_schemaPath()); }
			 */

		}else {
			System.err.println("dtd schema non n");
			liDTD_SCHEMAs_Name=DTD_SCHEMAs_Name_All.stream().filter( e-> e.getDtd_schema().equalsIgnoreCase(dtd_schema) && e.getDtd_schema_name().equalsIgnoreCase
					(this.selectedTransaction.getDtdName_schemaName() ) && e.getDtd_schema_path().equalsIgnoreCase(this.selectedTransaction.getDtdPath_schemaPath()))
					.collect(Collectors.toList());
			for(DTD_SCHEMA d: liDTD_SCHEMAs_Name) {
				dtdName_schemaName.setId(d.getId()); dtdName_schemaName.setDtd_schema(this.selectedTransaction.getControleType()); dtdName_schemaName.setDtd_schema_name(this.selectedTransaction.getDtdName_schemaName());
			    dtdName_schemaName.setDtd_schema_path(this.selectedTransaction.getDtdPath_schemaPath());
			}

		}
		
				System.err.println("new dtd list : "+liDTD_SCHEMAs_Name.size());
		
		
		
		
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
		this.selectedTransaction = new Files();
		edit = true;
		buttonName="Ajouter";
		className="btnAdd";
				System.err.println("edit: " + edit);
	} else {
		System.err.println("not null ----> not new ---> edit user: "+this.selectedTransaction.getCodeFile());
		edit = false;
		
		buttonName="Modifier";
		className="btnEdit";
		
	}
}

@Transactional
public void save() {
	

	String msg = null;
	System.err.println("ds save: "+this.selectedTransaction);
	
	
System.err.println("verifier existance");

/*
 * Example<Files> example=Example.of(this.selectedTransaction); boolean
 * exist=fService.verifierExiste(example);
 * 
 * System.err.println("exiset: "+exist);
 */
	
	if (this.selectedTransaction.getIdfiles() == null) {
        System.err.println("save file new null"); 
		//envoi=new Envoi();
		tr=new Files();
		tr.setCodeFile(this.selectedTransaction.getCodeFile());
		
		Example<Files> example=Example.of(tr);
		boolean exist=fService.verifierExiste(example);
		
		if(exist) {
			System.err.println("le fichier existe");
			PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
			// change 14/6/21 PrimeFaces.current().ajax().update("msgs","f:table");
			msg="le fichier existe déja";
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
							msg));
		}else {
			System.err.println("le fichier non existe");
			try {
				tr.setStatus(Status.ACTIVER);
				tr.setIdDirection(this.selectedTransaction.getIdDirection());
				System.err.println("calendar type : "+this.selectedTransaction.getCalendarType());
				tr.setCalendarType(this.selectedTransaction.getCalendarType());
				
				
				tr.setControleEcheancier(this.selectedTransaction.getControleEcheancier());
				tr.setControleType(this.selectedTransaction.getControleType());
				tr.setCopyFunction(this.selectedTransaction.getCopyFunction());
				tr.setDateDebut(this.selectedTransaction.getDateDebut());
				tr.setDateFin(this.selectedTransaction.getDateFin());
				System.err.println("def prov: "+defProv);
				if(defProv) {
				  System.err.println("def prov true");
				  tr.setDefProvNone("o");
				}else {
					System.err.println("def prov non");
					tr.setDefProvNone("n");
				}
				
				tr.setDtdName_schemaName(this.selectedTransaction.getDtdName_schemaName());
				tr.setDtdPath_schemaPath(this.selectedTransaction.getDtdPath_schemaPath());
				tr.setFilesname(this.selectedTransaction.getFilesname());
				tr.setFilestype(this.selectedTransaction.getMediaTypeFile().getExtention() );  //mediaType.getExtention());
				tr.setIdEcheancier(this.selectedTransaction.getIdEcheancier());
				tr.setMediaType(this.selectedTransaction.getMediaTypeFile().getMediaType()   );   // mediaType.getMediaType());
				tr.setNatureDocument(this.selectedTransaction.getNatureDocument());
				tr.setPathEnvoi(this.selectedTransaction.getPathEnvoi());
				tr.setMediaTypeFile(this.selectedTransaction.getMediaTypeFile() );  //mediaType);
				Files trSaved=fService.saveFile(tr);
				System.err.println("file saved: " + trSaved.getIdfiles());
				this.selectedTransaction.setIdfiles(trSaved.getIdfiles());
				System.err.println("save set org: "+this.selectedTransaction.getSetOrganisme().size());
				trSaved.getSetOrganisme().addAll(this.selectedTransaction.getSetOrganisme());
				fService.saveFile(trSaved);
				
				allTransaction= fService.getListFiles();
				msg = "File created successfully";
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
								msg));
			} catch (Exception e) {
				// TODO: handle exception
				System.err.println("ds exce");
				e.printStackTrace();
			}
			

		}
        
		
		
		
		
		
	} else {
		System.err.println("save file not null");
		//**********uService.add(this.selectedUser);
		System.err.println("def prov: "+defProv);
		try {
			if(defProv) {
				  System.err.println("update def prov true");
				  this.selectedTransaction.setDefProvNone("o");
				}else {
					System.err.println("def prov non");
					this.selectedTransaction.setDefProvNone("n");
				}
			Files f=fService.saveFile(this.selectedTransaction);
			System.err.println("size org: "+sizeOrg); System.err.println("new size org: "+this.selectedTransaction.getSetOrganisme().size());
			if(sizeOrg!=this.selectedTransaction.getSetOrganisme().size()) {
				System.err.println("size org different");
				f.getSetOrganisme().addAll(this.selectedTransaction.getSetOrganisme());
				
				fService.saveFile(f);
			}
			
			msg = "File updated successfully";
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
							msg));
		} catch (Exception e) {
			// TODO: handle exception
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "ERROR","une erreur s'est produite"));
		}
		
		
	}
	
	//allTransaction= fService.getListFiles();
	
	System.err.println("after save all file: "+allTransaction.size());
	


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
			//Object columnValue = String.valueOf(o.getClass().getField(filter.getField()).get(o));
			Object columnValue = String.valueOf(getPropertyValueViaReflection(o, filter.getField()));
			matching = constraint.isMatching(context, columnValue, filterValue, LocaleUtils.getCurrentLocale());
		} catch (ReflectiveOperationException | IllegalArgumentException | IntrospectionException e) {
			matching = false;
		}

		if (!matching) {
			break;
		}
	}

	return matching;
}


public static final Object getPropertyValueViaReflection(Object o, String field)
        throws ReflectiveOperationException, IllegalArgumentException, IntrospectionException {
return new PropertyDescriptor(field, o.getClass()).getReadMethod().invoke(o);
}

public List<String> completeModel(String query) {
    
	return allTransaction.stream().filter(c -> c.getCodeFile()
            .toLowerCase().contains(query.toLowerCase()))
            .map(Files::getCodeFile)
            .collect(Collectors.toList());

	
	//List<String> result = uService.getUser1(query, Status.ACTIVER);
    //return result;
}

public void change() {
	
	System.err.println("change: "+this.selectedTransaction);
	Example<Files> example=Example.of(this.selectedTransaction);
	boolean existe =fService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("code existe");
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Code Fichier: "+this.selectedTransaction.getCodeFile()+" existe,Veuillez modifier!"));
	}
}

public void changeCode() {
	
	System.err.println("change: "+this.selectedTransaction.getCodeFile());
	Files f=new Files();
	f.setCodeFile(this.selectedTransaction.getCodeFile());
	Example<Files> example=Example.of(f);
	boolean existe =fService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("code existe");
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Code Fichier: "+this.selectedTransaction.getCodeFile()+" existe,Veuillez modifier!"));
	}
}


public void changeName() {
	
	System.err.println("change file name: "+this.selectedTransaction.getFilesname());
	Files trE=new Files();
	trE.setFilesname(this.selectedTransaction.getFilesname());
	//trE.setLibNatureDocument(this.selectedTransaction.getLibNatureDocument());;
	//Example<TransactionBanque> example=Example.of(trE);
	Example<Files> example=Example.of(trE);
	boolean existe =fService.verifierExiste(example);
	System.err.println("existe: "+existe);
	if(existe) {
		System.err.println("file name existe");
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Nom fichier: "+this.selectedTransaction.getFilesname()+" existe,Veuillez modifier!"));
	}
}


public void onDTD_SCHEMAChange() {
	System.err.println("change dtd schema");
	System.err.println("change organisme dest: " + dtd_schema);
	if(dtd_schema.equalsIgnoreCase("AUCUN")) {
		System.err.println("aucun");
		this.selectedTransaction.setControleType("n");
		this.selectedTransaction.setDtdName_schemaName("n");
		this.selectedTransaction.setDtdPath_schemaPath("n");
		display="n";
		DTD_SCHEMAs_Name=new ArrayList<DTD_SCHEMA>();
	}else {
		display="o";
		DTD_SCHEMAs_Name=new ArrayList<DTD_SCHEMA>();
	DTD_SCHEMAs_Name=DTD_SCHEMAs_Name_All.stream().filter(e->e.getDtd_schema().equalsIgnoreCase(dtd_schema)).collect(Collectors.toList());
	System.err.println("size list: "+DTD_SCHEMAs_Name.size());
	}
	
}

public void onDTD_SCHEMA_NameChange() {
	System.err.println("change dtd schema name");
	System.err.println("change dtd name : " + dtdName_schemaName);
	System.err.println("change dtd name from : " + this.selectedTransaction.getDtdName_schemaName());
	
	for(DTD_SCHEMA d:DTD_SCHEMAs_Name) {
		if(d.getDtd_schema_name().equalsIgnoreCase(dtdName_schemaName.getDtd_schema_name())) {
			System.err.println("yes d: "+d.getDtd_schema_name());
		this.selectedTransaction.setControleType(dtd_schema);
		this.selectedTransaction.setDtdName_schemaName(d.getDtd_schema_name());
		this.selectedTransaction.setDtdPath_schemaPath(d.getDtd_schema_path());
		}
	}
}


	
public void onMediaChange() {
	System.err.println("change media");
	System.err.println("change media : " + this.selectedTransaction.getMediaTypeFile().getExtention()); //mediaType.getMediaType());
	
		if(this.selectedTransaction.getMediaTypeFile().getExtention().equalsIgnoreCase("xml")) {
			System.err.println("yes xml");
			//display="display:none;";
		    show=true;
		}else {
			System.err.println("not xml"); show=false;
			this.selectedTransaction.setControleType("n");
			this.selectedTransaction.setDtdName_schemaName("n");
			this.selectedTransaction.setDtdPath_schemaPath("n");
			
		}
	
	}


public Files getTr() {
	return tr;
}
public void setTr(Files tr) {
	this.tr = tr;
}
public Files getSelectedTransaction() {
	return selectedTransaction;
}
public void setSelectedTransaction(Files selectedTransaction) {
	this.selectedTransaction = selectedTransaction;
}
public LazyDataModel<Files> getTransaBanques() {
	return transaBanques;
}
public void setTransaBanques(LazyDataModel<Files> transaBanques) {
	this.transaBanques = transaBanques;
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
public List<Files> getFilteredValue() {
	return filteredValue;
}
public void setFilteredValue(List<Files> filteredValue) {
	this.filteredValue = filteredValue;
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





public List<MediaType> getLiMediaType() {
	return liMediaType;
}





public void setLiMediaType(List<MediaType> liMediaType) {
	this.liMediaType = liMediaType;
}


public List<Direction> getLiDirection() {
	return liDirection;
}


public void setLiDirection(List<Direction> liDirection) {
	this.liDirection = liDirection;
}


public List<Nature_Document> getListNatureDocument() {
	return listNatureDocument;
}


public void setListNatureDocument(List<Nature_Document> listNatureDocument) {
	this.listNatureDocument = listNatureDocument;
}


public List<String> getDTD_SCHEMAs() {
	return DTD_SCHEMAs;
}


public void setDTD_SCHEMAs(List<String> dTD_SCHEMAs) {
	DTD_SCHEMAs = dTD_SCHEMAs;
}


public String getDtd_schema() {
	return dtd_schema;
}


public void setDtd_schema(String dtd_schema) {
	this.dtd_schema = dtd_schema;
}


public List<DTD_SCHEMA> getDTD_SCHEMAs_Name() {
	return DTD_SCHEMAs_Name;
}


public void setDTD_SCHEMAs_Name(List<DTD_SCHEMA> dTD_SCHEMAs_Name) {
	DTD_SCHEMAs_Name = dTD_SCHEMAs_Name;
}


public DTD_SCHEMA getDtdName_schemaName() {
	return dtdName_schemaName;
}


public void setDtdName_schemaName(DTD_SCHEMA dtdName_schemaName) {
	this.dtdName_schemaName = dtdName_schemaName;
}


public List<Echeancier> getEcheancierList() {
	return echeancierList;
}


public void setEcheancierList(List<Echeancier> echeancierList) {
	this.echeancierList = echeancierList;
}


public List<String> getListFunction() {
	return listFunction;
}


public void setListFunction(List<String> listFunction) {
	this.listFunction = listFunction;
}


public MediaType getMediaType() {
	return mediaType;
}


public void setMediaType(MediaType mediaType) {
	this.mediaType = mediaType;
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


public boolean isDefProv() {
	return defProv;
}


public void setDefProv(boolean defProv) {
	this.defProv = defProv;
}


public List<Organisme> getOrganismeList() {
	return organismeList;
}


public void setOrganismeList(List<Organisme> organismeList) {
	this.organismeList = organismeList;
}


public Set<Organisme> getOrganismeList1() {
	return organismeList1;
}


public void setOrganismeList1(Set<Organisme> organismeList1) {
	this.organismeList1 = organismeList1;
}



}
