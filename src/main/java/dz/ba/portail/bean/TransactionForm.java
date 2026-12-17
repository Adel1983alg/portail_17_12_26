package dz.ba.portail.bean;

import static dz.ba.portail.util.Utils.addDetailMessage;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.view.ViewScoped;
import javax.transaction.Transactional;

import org.apache.commons.collections4.ComparatorUtils;
import org.primefaces.PrimeFaces;
import org.primefaces.event.CloseEvent;
import org.primefaces.event.SelectEvent;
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
import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Envoi;
import dz.ba.portail.model.Monnaie;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.TypeTransaction;
import dz.ba.portail.model.User;
import dz.ba.portail.service.MonService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.TransactionBanqueService;
import dz.ba.portail.util.Utils;

@Component
@ViewScoped
//@Transactional
public class TransactionForm implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7690417922220929929L;
	
	@Autowired
	TransactionBanqueService tBanqService;
	@Autowired
	OrganismeService oService;
	@Autowired
	SessionMB sessionMB;
	@Autowired
	MonService monService;
	
	private TransactionBanque tr;
	private TransactionBanque selectedTransaction;
	private LazyDataModel<TransactionBanque> transaBanques;
	
	private Organisme organisme;
	private List<Organisme> organismeList;
	
	private Monnaie monnaie;
	private List<Monnaie> monnaieList;
	
	List<TransactionBanque> allTransaction;
	
	private boolean edit;
	
	private Status status;
	private List<Status> statusList;
	
	private TypeTransaction typeTransaction;
	private List<TypeTransaction> typeTransactionList;
	
	private List<TransactionBanque> filteredValue;
	
	private Long id;
	private String className;
	private String buttonName;
	private String iClass;
	
	private LocalDate dateValeur;
private String canEdit;
private boolean contain;

	
	@PostConstruct
	public void init() {
		System.err.println("init ");
		
		contain=		Utils.isUserInRole("ROLE_EDITBP");
		if(contain) {
			System.err.println("init contain role edit BP");
			canEdit="o";
		}else {
			System.err.println("init not contain role edit BP");
			canEdit="n";
		}
		LocalDate ld=LocalDate.now();
		System.err.println("id organisme: "+sessionMB.getId_organisme());
		
		List<TransactionBanque> liTRB=new ArrayList<TransactionBanque>();
		liTRB=tBanqService.getAllByOrganismeIdAndDateAndStatus(sessionMB.getId_organisme(), ld, Status.ACTIVER);
		System.err.println("new list: "+liTRB.size());
		if(liTRB.size()!=0) {
			System.err.println("litrb size before: "+liTRB.size());	
			for(TransactionBanque trb: liTRB) {
					if(trb.getDateSys().isBefore(ld)) {
						trb.setStatus(Status.DESACTIVER);
					}
				}
				tBanqService.saveAll(liTRB); //(allTransaction);
				System.err.println("litrb size after: "+liTRB.size());
		}
		//liTRB.removeIf(t->t.getStatus().toString().equalsIgnoreCase("DESACTIVER"));
	
		
		
		allTransaction= tBanqService.getAllByOrganismeId(sessionMB.getId_organisme()); //tBanqService.getAllByUsername(sessionMB.getCurrentUser());   //tBanqService.getAll();
		System.err.println("all size before remove: "+allTransaction.size());
		
		
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
		monnaieList = monService.getAllMonnaie();
		System.err.println("mon size; "+monnaieList.size());
		monnaieList.removeIf(mon->mon.getCode().contains("/"));
		System.err.println("mon size; "+monnaieList.size());
		
		
		
		transaBanques=new LazyDataModel<TransactionBanque>() {
			
			/**
			 * 
			 */
			private static final long serialVersionUID = 3435533184756982394L;

			@Override
			public String getRowKey(TransactionBanque transactionBanque) {
				System.err.println("all row key : "+allTransaction.size());  // il ya un rowKey null du dialog car il na pas encore été commited
				System.err.println("tr row key : "+transactionBanque.getDateValeur());
				System.err.println("get row key: "+transactionBanque.getIdTransactionBanque());
				//return String.valueOf(transactionBanque.getIdTransactionBanque());
				return transactionBanque.getIdTransactionBanque()!=null ?  String.valueOf(transactionBanque.getIdTransactionBanque()) :null;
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
			
			public TransactionBanque getRowData(String rowKey) {
		        System.err.println("get row data: "+rowKey+" all transac: "+allTransaction.size());
		        //allTransaction= tBanqService.getAllByOrganismeId(sessionMB.getId_organisme());
				if(rowKey!=null) {
					System.err.println("row data key not null: "+rowKey);
					for (TransactionBanque envoi : allTransaction) {
			            System.err.println("in get row data for transaction");
			        	if (envoi.getIdTransactionBanque()== Integer.parseInt(rowKey)) {
			                System.err.println("in get row data transaction found: "+envoi.getIdTransactionBanque()+" row key: "+rowKey);
			        		return envoi;
			            }
			        }
				}
		        

		        return null;
		    }
			
			@Override
			public List<TransactionBanque> load(int first, int pageSize, Map<String, SortMeta> sortBy,
					Map<String, FilterMeta> filterBy) {

				// TODO Auto-generated method stub
				/*long rowCount=0;
				if(allTransaction.size()!=0) {*/
				long	rowCount = allTransaction.stream().filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).count();	
				
				

				
				System.err.println("ds load: "+first+" size: "+pageSize);
				Pageable paging=PageRequest.of(first/pageSize, pageSize);
				System.err.println("paging offset: "+paging.getOffset()+" page number: "+paging.getPageNumber()
				+" page size: "+paging.getPageSize());
				TransactionBanque trE=new TransactionBanque();
				Organisme orga=oService.getOrganismeByUsername(sessionMB.getCurrentUser());
				trE.setOrganismeSource(orga);
				Example<TransactionBanque> example=Example.of(trE);
				// Page<TransactionBanque> pageUser=tBanqService.getAllPage(paging);
				Page<TransactionBanque> pageUser=tBanqService.getAllPageExample(example, paging);
				System.err.println("page user: "+pageUser.getSize()+" number: "+pageUser.getNumber()
				+" number element: "+pageUser.getNumberOfElements()+" total page: "+pageUser.getTotalPages());
				if(pageUser.hasContent()) {
					System.err.println("has content");
				}else {
					System.err.println("no content");
				}
					
				
				List<TransactionBanque> liTransactPage=pageUser.getContent();
				System.err.println("li user page: "+liTransactPage.size());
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

	List<String> liOrganismes = new ArrayList<String>();
	liOrganismes.add("40");	liOrganismes.add("CNMA");	liOrganismes.add("EDI");liOrganismes.add("IJAR");
	liOrganismes.add("MLA");liOrganismes.add("SNL");liOrganismes.add("SOFINANCE");liOrganismes.add("SRH");liOrganismes.add("CNEP"); 
	liOrganismes.add("25");liOrganismes.add("ALC");

		organismeList = oService.getAllOrganisme();
		System.err.println("li org b: " + organismeList.size());
		organismeList.removeIf(o->( o.getIdorganisme().equalsIgnoreCase(sessionMB.getId_organisme())  || liOrganismes.contains(o.getIdorganisme()) ) );
		System.err.println("li org after: " + organismeList.size());
		
		statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
		typeTransactionList = Arrays.asList(TypeTransaction.ACHAT, TypeTransaction.VENTE);
		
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

	public void delete() {
        //int numCars = 0;
       if(this.selectedTransaction==null) {
    	   System.err.println("delete transac  null:"); 
    	   FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement",
							"Selectionnez une Transaction pour la supprimée"));
       }else {
    	   System.err.println("delete transac not null: "+this.selectedTransaction.getIdTransactionBanque());
    	   try {
    		   tBanqService.removeById(this.selectedTransaction.getIdTransactionBanque());
		} catch (Exception e) {
			// TODO: handle exception
e.printStackTrace();
		}
    	   
    	   this.selectedTransaction=null;
           //addDetailMessage(numCars + " Transaction deleted successfully!");
           FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement",
							"Transaction supprimée avec succèe"));
       }
           
        
        //this.selectedTransaction.clear();
            
    }
	
	public boolean isNew() {
		return tr == null || tr.getIdTransactionBanque() == null;

	}
	
	
	
	public void select(SelectEvent<TransactionBanque> event) {
		System.err.println("select : "+event.getObject().getMonnaie().getCode());
		
		System.err.println("sel mon: " + this.selectedTransaction.getMonnaie() + " role: " + this.selectedTransaction.getDateValeur());
		
		if (this.selectedTransaction == null) {
			System.err.println("null select");
			this.selectedTransaction = new TransactionBanque();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			iClass="fa fa-plus pull-left";
			System.err.println("edit: " + edit);
		} else {
			System.err.println("not new select");
			edit = false;
			//  change 14/6/21  organisme=selectedTransaction.getOrganisme();
			//organismeDest=selectedEnvoi.getIdDirectionDest().getIdOrganisme();
			buttonName="Modifier";
			className="btnEdit";
			iClass="fa fa-edit pull-left";
			
			contain=		Utils.isUserInRole("ROLE_EDITBP");
			if(contain) {
				System.err.println("select contain role edit BP");
				canEdit="o";
			}else {
				System.err.println("select not contain role edit BP");
				canEdit="n";
			}
			if(this.selectedTransaction.getStatus().toString().equalsIgnoreCase("DESACTIVER")) {
				System.err.println("transaction non modifable desactiver");
				if(contain) {
					System.err.println("select transaction non modifable desactiver but role can");
					/*
					 * edit = false; //organisme=selectedTransaction.getOrganisme();
					 * //organismeDest=selectedEnvoi.getIdDirectionDest().getIdOrganisme();
					 * buttonName="Modifier"; className="btnEdit"; iClass="fa fa-edit pull-left";
					 */
				}else {
					System.err.println("select transaction non modifable desactiver even role can not");
					/*
					 * edit = true; buttonName="Ajouter"; className="btnAdd";
					 * iClass="fa fa-plus pull-left";
					 */
				}
			}else {
				System.err.println("select transaction modifable activer");
				contain=true;
			}
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			//System.err.println("edit: " + edit+" organisme: "+organisme.getOrganismename());

		}
		System.err.println("select contain: "+contain);
	}

	public void openNew() {

		if (this.selectedTransaction == null) {
			System.err.println("null new");
			this.selectedTransaction = new TransactionBanque();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			System.err.println("open new edit: " + edit);
			PrimeFaces.current().executeScript("PF('dlgLogin').show() ");
		} else {
			System.err.println("not new");
			
			edit = false;
			//organisme=selectedTransaction.getOrganisme();
			//organismeDest=selectedEnvoi.getIdDirectionDest().getIdOrganisme();
			buttonName="Modifier";
			className="btnEdit";
			iClass="fa fa-edit pull-left";
			
			contain=		Utils.isUserInRole("ROLE_EDITBP");
			if(contain) {
				System.err.println("contain role edit BP");
				canEdit="o";
			}else {
				System.err.println("not contain role edit BP");
				canEdit="n";
			}
			if(this.selectedTransaction.getStatus().toString().equalsIgnoreCase("DESACTIVER")) {
				System.err.println("transaction non modifable desactiver");
				if(contain) {
					System.err.println("transaction non modifable desactiver but role can");
					PrimeFaces.current().executeScript("PF('dlgLogin').show() ");
					// change 14/6/21 PrimeFaces.current().ajax().update("msgs","f:table");
					
				}else {
					System.err.println("transaction non modifable desactiver even role can not");
					this.selectedTransaction = new TransactionBanque();
					FacesContext.getCurrentInstance().addMessage("msgs",
							new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement",
									"Cette Transaction ne peut etre Modifier car elle est verrouiller, contacter"
									+ "Votre Interlocuteur"));
					PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
					PrimeFaces.current().ajax().update("msgs");
					
					
					
				}
			}else {
				System.err.println("transaction  modifable activer");
				contain=true;
				PrimeFaces.current().executeScript("PF('dlgLogin').show() ");
				//PrimeFaces.current().ajax().update("msgs");
			}

			
			
			
		}
		System.err.println("open contain: "+contain);
	}
	
	
	//@Transactional
	public void save() {
		String msg;
		System.err.println("ds save: "+this.selectedTransaction);
		
		//System.err.println("ds save orga: " + this.selectedTransaction.getOrganisme()+" typa transac: "+this.selectedTransaction.getTypeTransaction());
		
	//System.err.println("save mon: "+this.selectedTransaction.getMonnaie().getCode());
		
	System.err.println("verifier existance");
	
	
	/*
	 * boolean
	 * exist=tBanqService.verifierExistance(selectedTransaction.getOrganisme(),
	 * selectedTransaction.getOrganismeSource().getIdorganisme(),
	 * selectedTransaction.getMonnaie().getCode(),
	 * selectedTransaction.getTypeTransaction(),
	 * selectedTransaction.getDateValeur(), selectedTransaction.getDateSys(),
	 * selectedTransaction.getStatus());
	 */
	
	/*   verifier les champs vide
 	 * if(this.selectedTransaction==null) { System.err.println("trans null");
	 * 
	 * }else { if(this.selectedTransaction.getDateValeur()==null) {
	 * System.err.println("date null"); msg="la date Valeur est requise";
	 * 
	 * if(this.selectedTransaction.getOrganisme()==null) {
	 * System.err.println("date null organisme null");
	 * msg=msg+" la banque est requise"; }
	 * 
	 * if(this.selectedTransaction.getMonnaie()==null) {
	 * System.err.println("date null mon null"); msg=msg+" la Monnaie est requise";
	 * }
	 * 
	 * if(this.selectedTransaction.getTypeTransaction()==null) {
	 * System.err.println("date null transaction null");
	 * msg=msg+" le type de la transaction est requis"; }
	 * FacesContext.getCurrentInstance().addMessage("msgs", new
	 * FacesMessage(FacesMessage.SEVERITY_FATAL, "Error", msg)); }else {
	 * System.err.println("date not");
	 * if(this.selectedTransaction.getOrganisme()==null) {
	 * System.err.println("organisme null"); }else {
	 * System.err.println("organis not null");
	 * 
	 * if(this.selectedTransaction.getMonnaie()==null) {
	 * System.err.println("mon null"); }else { System.err.println("mon not");
	 * if(this.selectedTransaction.getTypeTransaction()==null) {
	 * System.err.println("type null"); }else { System.err.println("typ not null");
	 * } } } }
	 * 
	 * 
	 * }
	 */
	
	
	
	Example<TransactionBanque> example=Example.of(this.selectedTransaction);
	boolean exist=tBanqService.verifierExiste(example);
	
	System.err.println("exiset: "+exist);
	
	if(exist) {
		System.err.println("la transaction existe");
		PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
		// change 14/6/21 PrimeFaces.current().ajax().update("msgs","f:table");
		msg="la Transaction existe déja";
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						msg));
	}else {
		System.err.println("la transaction non");
		
		if (this.selectedTransaction.getIdTransactionBanque() == null) {
            System.err.println("save transaction new null"); 
			//envoi=new Envoi();
			tr=new TransactionBanque();
            
			tr.setStatus(Status.ACTIVER);
			tr.setCreatedBy(sessionMB.getCurrentUser());
			tr.setDateSys(LocalDate.now());
			tr.setDateSysTime(LocalDateTime.now());

			tr.setOrganisme(this.selectedTransaction.getOrganisme());
			tr.setDateValeur(this.selectedTransaction.getDateValeur());
			tr.setMonnaie(this.selectedTransaction.getMonnaie());
			tr.setTypeTransaction(this.selectedTransaction.getTypeTransaction());
			Organisme o1=oService.getOrganismeByUsername(sessionMB.getCurrentUser());
			System.err.println("o1: "+o1.getIdorganisme());
			tr.setOrganismeSource(o1);
			System.err.println("montant: "+this.selectedTransaction.getMontant());
			tr.setMontant(this.selectedTransaction.getMontant());
		//	System.err.println("before save: "+this.selectedUser.getRoleUser().size());
			
			TransactionBanque trSaved=tBanqService.saveTransaction(tr);
			System.err.println("user saved: " + trSaved.getIdTransactionBanque());
			
			msg = "Transaction created successfully";
		} else {
			System.err.println("save user not null");
			//**********uService.add(this.selectedUser);
			tBanqService.saveTransaction(this.selectedTransaction);
			msg = "Transaction  updated successfully";
		}
		
		allTransaction= tBanqService.getAllByOrganismeId(sessionMB.getId_organisme());
		System.err.println("after save all: "+allTransaction.size());
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
						msg));
	

		// change 14/6/21 addDetailMessage(msg);
		 PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
	 PrimeFaces.current().ajax().update("msgs","fTR:table");
		
		
	}
	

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

	public TransactionBanque getSelectedTransaction() {
		return selectedTransaction;
	}

	public void setSelectedTransaction(TransactionBanque selectedTransaction) {
		this.selectedTransaction = selectedTransaction;
	}

	public LazyDataModel<TransactionBanque> getTransaBanques() {
		return transaBanques;
	}

	public void setTransaBanques(LazyDataModel<TransactionBanque> transaBanques) {
		this.transaBanques = transaBanques;
	}

	public Organisme getOrganisme() {
		return organisme;
	}

	public void setOrganisme(Organisme organisme) {
		this.organisme = organisme;
	}

	public List<Organisme> getOrganismeList() {
		return organismeList;
	}

	public void setOrganismeList(List<Organisme> organismeList) {
		this.organismeList = organismeList;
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


	public TransactionBanque getTr() {
		return tr;
	}


	public void setTr(TransactionBanque tr) {
		this.tr = tr;
	}


	


	public Monnaie getMonnaie() {
		return monnaie;
	}


	public void setMonnaie(Monnaie monnaie) {
		this.monnaie = monnaie;
	}


	public List<Monnaie> getMonnaieList() {
		return monnaieList;
	}


	public void setMonnaieList(List<Monnaie> monnaieList) {
		this.monnaieList = monnaieList;
	}


	


	public LocalDate getDateValeur() {
		return dateValeur;
	}


	public void setDateValeur(LocalDate dateValeur) {
		this.dateValeur = dateValeur;
	}


	public TypeTransaction getTypeTransaction() {
		return typeTransaction;
	}


	public void setTypeTransaction(TypeTransaction typeTransaction) {
		this.typeTransaction = typeTransaction;
	}


	public List<TypeTransaction> getTypeTransactionList() {
		return typeTransactionList;
	}


	public void setTypeTransactionList(List<TypeTransaction> typeTransactionList) {
		this.typeTransactionList = typeTransactionList;
	}


	public boolean isContain() {
		return contain;
	}


	public void setContain(boolean contain) {
		this.contain = contain;
	}


	public String getCanEdit() {
		return canEdit;
	}


	public void setCanEdit(String canEdit) {
		this.canEdit = canEdit;
	}


	public List<TransactionBanque> getFilteredValue() {
		return filteredValue;
	}


	public void setFilteredValue(List<TransactionBanque> filteredValue) {
		this.filteredValue = filteredValue;
	}
	
	
	
	
}
