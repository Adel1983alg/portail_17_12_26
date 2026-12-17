package dz.ba.portail.bean;

import static com.github.adminfaces.template.util.Assert.has;
import static dz.ba.portail.util.Utils.addDetailMessage;

import java.beans.IntrospectionException;
import java.beans.PropertyDescriptor;
import java.io.IOException;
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
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

import org.apache.commons.collections4.ComparatorUtils;
import org.omnifaces.util.Faces;
import org.primefaces.PrimeFaces;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import dz.ba.portail.infra.model.Filter;
import dz.ba.portail.infra.model.LazySorter;
import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Roles;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.TransactionBanque;
import dz.ba.portail.model.User;
import dz.ba.portail.service.DirectionService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.RoleService;
import dz.ba.portail.service.UserSercvice;

@Component
@ViewScoped
@Transactional
public class BankManager implements Serializable{

	

	/**
	 * 
	 */
	private static final long serialVersionUID = 5511789716528995507L;
	private Long id;
	private User user;

	private String[] selectedRoles;
	private List<String> roles;

	private Roles selectedroles;
	private List<Roles> liRoles;
	private List<Roles> selectedLiRoles;
	private Set<Roles> selectedSetRoles;

	private Organisme organisme;
	private List<Organisme> organismeList;

	private Direction direction;
	private List<Direction> directionList=new ArrayList<Direction>();
	
	private Files files;
	//private Set<Files> filesList;
	
	private DualListModel<Files> filesList;

	private String orgSelected;
	private String dirSelected;

	private User selectedUser;

	private String password;
	private String username;

	private String email;
	private boolean edit;

	private Status status;
	private List<Status> statusList;

	@Autowired
	UserSercvice uService;

	@Autowired
	RoleService rService;

	@Autowired
	OrganismeService oService;

	
	
	@Autowired
	PasswordEncoder passEncoder;
	
	

	private LazyDataModel<User> users;
	List<User> allUser;
	private Filter<User> filter = new Filter<User>(new User());
	
	private String className;
	private String buttonName;
	private String iClass;

	@Inject
	SessionMB sessionMB;
	private List<Files> listFilesSource;
	private List<Files>liSourceNotInTarget;
	private boolean defProv;
	private String passwordReset;
	private String show;
	private List<User> filteredValue;
	List<Files> listFilesTarget=new ArrayList<Files>();

	@PostConstruct
	public void init() {
		

		allUser = uService.getAllByIdOrg(sessionMB.getCode_organisme());
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
	
		
		System.err.println("init bank manager user: "+allUser.size());

		users = new LazyDataModel<User>() {

			/**
			* 
			*/
			private static final long serialVersionUID = -1678368041821796366L;
			

			@Override
			public String getRowKey(User user) {
				return String.valueOf(user.getIdUser());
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
			
			public User getRowData(String rowKey) {
		        for (User user : allUser) {
		           // System.err.println("in get row data for user");
		        	if (user.getIdUser()== Long.parseLong(rowKey)) {
		              //  System.err.println("in get row data user found");
		        		return user;
		            }
		        }

		        return null;
		    }

			@Override
			public List<User> load(int first, int pageSize, Map<String, SortMeta> sortBy,
					Map<String, FilterMeta> filterBy) {
				// TODO Auto-generated method stub
				List<User> liUsePage=new ArrayList<User>();
				long rowCount = allUser.stream()
						.filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).count();
//System.err.println("ds load: "+first+" size: "+pageSize);
				Pageable paging=PageRequest.of(first/pageSize, pageSize);
				//System.err.println("paging offset: "+paging.getOffset()+" page number: "+paging.getPageNumber() +" page size: "+paging.getPageSize());
				//Page<User> pageUser=uService.getPageableAll(paging);
				
				if(filterBy.size()!=0) {
					//System.err.println("not all users: "+allUser.size());
					liUsePage = allUser.stream().skip(first)
							.filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).limit(pageSize)
							.collect(Collectors.toList());
	System.err.println("li use page: "+liUsePage.size());
	//rowCountPage=liUsePage.size();
	setRowCount(liUsePage.size());
				
				}else {
					//System.err.println("filter 0");
					
					
					
					User trE=new User();
					//Organisme orga=oService.getOrganismeByUsername(sessionMB.getCurrentUser());
					trE.setOrganisme(organisme);
					Example<User> example=Example.of(trE);
					Page<User> pageUser=uService.getAllPageableByExampleAndIdOrg(example, paging);				
					
					liUsePage=pageUser.getContent();
					setRowCount((int) pageUser.getTotalElements());
					
				}
				
				
				
				
				//System.err.println("li user page: "+liUsePage.size());
				//long rowCountPage=pageUser.getTotalElements();
				//System.err.println("row count page : "+rowCountPage);
				//System.err.println("row count : "+rowCount);
				

				// sort
				if (!sortBy.isEmpty()) {
					List<Comparator<User>> comparators = sortBy.values().stream()
							.map(o -> new LazySorter(o.getField(), o.getOrder())).collect(Collectors.toList());
					Comparator<User> cp = ComparatorUtils.chainedComparator(comparators); // from apache
					liUsePage.sort(cp);
				}

				
				return liUsePage;

			}

		};

		organisme=oService.getOrganismeByUsernameNew(sessionMB.getCurrentUser());
		//System.err.println("organisme: "+organisme.getOrganismeAbreviation());
		liRoles= rService.getAllRoles();
		// Set<Integer> targetSet = new HashSet<>(sourceList);
		liRoles.removeIf(r-> r.getRoleId().equalsIgnoreCase("add_bp") || r.getRoleId().equalsIgnoreCase("add_events") || r.getRoleId().equalsIgnoreCase("admin")
				|| r.getRoleId().equalsIgnoreCase("bank_manager") || r.getRoleId().equalsIgnoreCase("bigboss") || r.getRoleId().equalsIgnoreCase("complement")
				|| r.getRoleId().equalsIgnoreCase("consultbp") || r.getRoleId().equalsIgnoreCase("edit_bp") || r.getRoleId().equalsIgnoreCase("user")
				|| r.getRoleId().equalsIgnoreCase("valider_files") || r.getRoleId().equalsIgnoreCase("consult"))
				;
		
				/*
				 * selectedSetRoles = liRoles.stream().map(r -> new Roles(r.getRoleId(),
				 * r.getRoleName())) .collect(Collectors.toSet());
				 */
		//System.err.println("list object rol: " + liRoles.size());
		
			statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
		
		 	        
	        Set<Files> setFileSource=organisme.getSetFilesOrg();
			//List<Files> listFilesSource=setFileSource.stream().map(mapper)
			
	        
	        listFilesSource= new ArrayList<Files>(setFileSource);
			listFilesTarget=new ArrayList<Files>();
				
			filesList=new DualListModel<Files>(listFilesSource, listFilesTarget);
			//filesList=organisme.getSetFilesOrg();
			//System.err.println("files list after change organisme: "+filesList.size());
			
			directionList=new ArrayList<Direction>();
					directionList = (List<Direction>) oService.getDirectionByOrganismeId(organisme.getCodeNum())    //sessionMB.getCode_organisme())  //organisme.getIdorganisme())
							.getDirectionCollection();
					
			
			// directionList=(List<Direction>) organisme.getDirectionCollection();

			//System.err.println("direction list: " + directionList.size());

	}

	public void remove() throws IOException {
		if (has(user) && has(user.getIdUser())) {
			uService.remove(user);
			addDetailMessage("User " + user.getUsername() + " removed successfully");
			Faces.getFlash().setKeepMessages(true);
			Faces.redirect("listUsers.jsf");
		}
	}

	public void select(SelectEvent<User> event) {
		//System.err.println("select");
		
		
		System.err.println("sel direct: " + event.getObject().getUsername());
		if (this.selectedUser == null) {
			System.err.println("null select");
			this.selectedUser = new User();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			iClass="fa fa-plus pull-left";
			System.err.println("edit: " + edit);
		} else {
			System.err.println("not new select");
			edit = false;
			
			User user2=uService.getUserByUsername(this.selectedUser.getUsername());
			//User	user1 = uService.getUserFilesByUsername(this.selectedUser.getUsername());
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
		System.err.println("role new: "+user2.getRoleUser().size());
		this.selectedUser.setRoleUser(user2.getRoleUser());   // added 24/12/21	
		
		User	user1 = uService.getUserFilesByUsername(this.selectedUser.getUsername());
		
		if(user1!=null) {
			Set<Files>	liNatureDocUser=user1.getSetFiles();
			//System.err.println("list user edit size: "+liNatureDocUser.size());
				listFilesTarget=new ArrayList<Files>(liNatureDocUser);
				
				
				if(listFilesTarget.size()!=0) {
					//System.err.println("user alredy has file --> stream");
					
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
			
		}else {
			liSourceNotInTarget=listFilesSource;
		}
		
			filesList=new DualListModel<Files>(liSourceNotInTarget, listFilesTarget);
			
			buttonName="Modifier";
			className="btnEdit";
			iClass="fa fa-edit pull-left";
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			//System.err.println("edit: " + edit+" organisme: "+organisme.getOrganismename());

		}
	}

	public void openNew() {
//System.err.println("open new");
		if (this.selectedUser == null) {
			//System.err.println("null ----> new");
			this.selectedUser = new User();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			
			
			//System.err.println("edit: " + edit);
		} else {
			//System.err.println("not null ----> not new ---> edit user: "+this.selectedUser.getUsername());
			edit = false;
			organisme=selectedUser.getOrganisme();
			buttonName="Modifier";
			className="btnEdit";
		
			/*
			 * User user2=uService.getUserByUsername(this.selectedUser.getUsername()); User
			 * user1 = uService.getUserFilesByUsername(this.selectedUser.getUsername()); //
			 * selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			 * System.err.println("role new: "+user2.getRoleUser().size());
			 * this.selectedUser.setRoleUser(user2.getRoleUser()); // added 24/12/21
			 */		
		
		
			
 			// removed 23_12_21  filesList=new DualListModel<Files>(listFilesSource, listFilesTarget);
			
			
		}
	}

	@Transactional
	public void save() {
		String msg = null;
		//System.err.println("ds save email: "+this.selectedUser.getEmail1());
		//System.err.println(this.selectedUser.getEmail1().length());

	
		
		if (this.selectedUser.getIdUser() == null) {
user=new User();
			
String ret=null;
	user.setUsername(this.selectedUser.getUsername());
			
			Example<User> example=Example.of(user);
			boolean exist=uService.verifierExiste(example);
			
			if(exist) {
				//System.err.println("user existe");
				PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
				// change 14/6/21 PrimeFaces.current().ajax().update("msgs","f:table");
				msg="l'utilisateur existe déja";
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
								msg));
			}else {
				if(this.selectedUser.getEmail1().length()!=0) {
					ret=validMail(this.selectedUser.getEmail1());
						if(ret.equalsIgnoreCase("n")) {
							//System.err.println("mail non valid");
							FacesContext.getCurrentInstance().addMessage("msgs",
									new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
											"l'address mail "+this.selectedUser.getEmail1()+" n'est pas valide, veuillez modifier!"));
						}else {
							//System.err.println("mail valid");
							String newPass = passEncoder.encode(this.selectedUser.getPassword());
							//System.err.println("new pass: " + newPass);
							user.setUsername(this.selectedUser.getUsername());
							user.setPassword(newPass);
							user.setStatus(Status.ACTIVER);
							user.setCreatedBy(sessionMB.getCurrentUser());
							user.setDateCreation(LocalDate.now());
							user.setEmail("o");
						
							
							user.setUserupload("n"); // user pass is default
							System.err.println("before save: "+this.selectedUser.getRoleUser().size());
							user.setOrganisme(organisme);
							user.setIdDirection(this.selectedUser.getIdDirection());//direction);
							user.setEmail1(this.selectedUser.getEmail1());
							
							User userSaved = uService.add(user);
							//System.err.println("user saved: " + userSaved.getIdUser());
							//System.err.println("user saved: " + userSaved.getRoleUser().size());
							// userSaved.setRoleUser(selectedSetRoles);
						
							userSaved.getRoleUser().addAll( this.selectedUser.getRoleUser());//selectedSetRoles);
						
							User userSaved1=uService.add(userSaved);
							System.err.println("before save user files: "+filesList.getTarget().size());
							userSaved1.getSetFiles().addAll(filesList.getTarget());
							
						User userSaved10=	uService.add(userSaved1);
							
						    this.selectedUser.setIdUser(userSaved10.getIdUser());
							msg = "User " + this.selectedUser.getUsername() + " created successfully";
							FacesContext.getCurrentInstance().addMessage("msgs",new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",	msg));
							allUser = uService.getUsers();
							PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
							PrimeFaces.current().ajax().update("msgs","fTR:table");
						}
				
				
				}else {
					//System.err.println("mail vide");
					String newPass = passEncoder.encode(this.selectedUser.getPassword());
					//System.err.println("new pass: " + newPass);
					user.setUsername(this.selectedUser.getUsername());
					user.setPassword(newPass);
					user.setStatus(Status.ACTIVER);
					user.setCreatedBy(sessionMB.getCurrentUser());
					user.setDateCreation(LocalDate.now());
					user.setEmail("o");
				
					
					user.setUserupload("n"); // user pass is default
					//System.err.println("before save: "+this.selectedUser.getRoleUser().size());
					user.setOrganisme(organisme);
					user.setIdDirection(this.selectedUser.getIdDirection());//direction);
					user.setEmail1(this.selectedUser.getEmail1());
					
					User userSaved = uService.add(user);
					//System.err.println("user saved: " + userSaved.getIdUser());
					//System.err.println("user saved: " + userSaved.getRoleUser().size());
					// userSaved.setRoleUser(selectedSetRoles);
				
					userSaved.getRoleUser().addAll( this.selectedUser.getRoleUser());//selectedSetRoles);
				
					User userSaved1=uService.add(userSaved);
					System.err.println("before save user files: "+filesList.getTarget().size());
					userSaved1.getSetFiles().addAll(filesList.getTarget());
					
				User userSaved10=	uService.add(userSaved1);
					
				    this.selectedUser.setIdUser(userSaved10.getIdUser());
					msg = "User " + this.selectedUser.getUsername() + " created successfully";
					FacesContext.getCurrentInstance().addMessage("msgs",new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",	msg));
					allUser = uService.getUsers();
					PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
					PrimeFaces.current().ajax().update("msgs","fTR:table");
				}
				
				
				
				
			}
			
			
	} else {
		String ret=null;
		if(this.selectedUser.getEmail1().length()!=0) {
			ret=validMail(this.selectedUser.getEmail1());
				if(ret.equalsIgnoreCase("n")) {
					//System.err.println("mail non valid");
					FacesContext.getCurrentInstance().addMessage("msgs",
							new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
									"l'address mail "+this.selectedUser.getEmail1()+" n'est pas valide, veuillez modifier!"));
				}else {
					this.selectedUser.setSetFiles(new HashSet<Files>(filesList.getTarget()));
					if(defProv) {
		                   //System.err.println("pass rest not null");
		                   String newPass = passEncoder.encode(passwordReset);
		                   this.selectedUser.setPassword(newPass);
		                   this.selectedUser.setUserupload("n"); this.selectedUser.setEmail("o");// pass modified by pass encoder
					}
					
					
					
					
					
					uService.add(this.selectedUser);
					msg = "User " + this.selectedUser.getUsername() + " updated successfully";
					FacesContext.getCurrentInstance().addMessage("msgs",new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",	msg));
					allUser = uService.getUsers();
					PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
					PrimeFaces.current().ajax().update("msgs","fTR:table");
				}
		
		
		}else {
			this.selectedUser.setSetFiles(new HashSet<Files>(filesList.getTarget()));
			if(defProv) {
                   //System.err.println("pass rest not null");
                   String newPass = passEncoder.encode(passwordReset);
                   this.selectedUser.setPassword(newPass);
                   this.selectedUser.setUserupload("n"); this.selectedUser.setEmail("o");// pass modified by pass encoder
			}
			
			
			
			
			
			uService.add(this.selectedUser);
			msg = "User " + this.selectedUser.getUsername() + " updated successfully";
			FacesContext.getCurrentInstance().addMessage("msgs",new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",	msg));
			allUser = uService.getUsers();
			PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
			PrimeFaces.current().ajax().update("msgs","fTR:table");
		}
	}

		
		//FacesContext.getCurrentInstance().addMessage("msgs",new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",	msg));
		
		//allUser = uService.getAllByIdOrg(sessionMB.getCode_organisme());
		//PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
		//PrimeFaces.current().ajax().update("msgs","fTR:table");
	}

	public void clear() {
		user = new User();
		id = null;
	}

	public boolean isNew() {
		return user == null || user.getIdUser() == null;

	}


	
	public void onTransfer(TransferEvent event) {
        //System.err.println("before transfert size: "+filesList.getTarget().size());
		StringBuilder builder = new StringBuilder();
        for (Object item : event.getItems()) {
            builder.append(((Files) item).getFilesname()).append("<br />");
            //System.err.println("file: "+ ((Files) item).getCodeFile());
            filesList.getTarget().add(((Files) item));
            
        }
List<Files> li=(List<Files>) event.getItems();
//System.err.println("li size: "+li.size());

//System.err.println("after transfert size: "+filesList.getTarget().size());
        FacesMessage msg = new FacesMessage();
        msg.setSeverity(FacesMessage.SEVERITY_INFO);
        msg.setSummary("Items Transferred");
        msg.setDetail(builder.toString());

        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

public void change() {
		
		//System.err.println("change: "+this.selectedUser);
		Example<User> example=Example.of(this.selectedUser);
		boolean existe =uService.verifierExiste(example);
		//System.err.println("existe: "+existe);
		if(existe) {
			//System.err.println("user existe");
			show="n";
			
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
							"Utilisateur "+this.selectedUser.getUsername()+" existe,Veuillez modifier!"));
		}else {
			//System.err.println("user not existe");
			show="o";
		}
	}

public void changeU(AjaxBehaviorEvent a) {
	//System.err.println("OnBlur Action");
	Example<User> example=Example.of(this.selectedUser);
	boolean existe =uService.verifierExiste(example);
	//System.err.println("existe: "+existe);
	if(existe) {
		//System.err.println("user existe");
		show="n";
		PrimeFaces.current().ajax().update("panelBtn");
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
						"Utilisateur "+this.selectedUser.getUsername()+" existe,Veuillez modifier!"));
	}else {
		//System.err.println("user not existe");
		show="o";
		PrimeFaces.current().ajax().update("panelBtn");
	}
}


public void changeMail(AjaxBehaviorEvent a) {
	//System.err.println("On mail : "+this.selectedUser.getEmail1());
	String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
            + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
	
	Pattern pattern=Pattern.compile(EMAIL_PATTERN);
	if(this.selectedUser.getEmail1().contains(";")) {
		String[] im=this.selectedUser.getEmail1().split(";");
		
		for(int i=0;i<im.length;i++) {
			if(!(pattern.matcher(im[i]).matches()) ) {
				//System.err.println("mail not valide");
				show="n";
				PrimeFaces.current().ajax().update("panelBtn");
				FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
								"l'address mail "+im[i]+" n'est pas valide, veuillez modifier!"));
			}
		}
	}else {
		//System.err.println("mail hav not ;");
		if(!(pattern.matcher(this.selectedUser.getEmail1()).matches()) ) {
			//System.err.println("mail not valide");
			show="n";
			PrimeFaces.current().ajax().update("panelBtn");
			FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
							"l'address mail "+this.selectedUser.getEmail1()+" n'est pas valide, veuillez modifier!"));
		}
	}
	
	
	
}


public String validMail(String s) {
	//System.err.println("validate mail : "+s);
	String ret="o";
	String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
            + "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
	
	Pattern pattern=Pattern.compile(EMAIL_PATTERN);
	if(s.contains(";")) {
		String[] im=s.split(";");
		
		for(int i=0;i<im.length;i++) {
			if(!(pattern.matcher(im[i]).matches()) ) {
				//System.err.println("mail not valide");
				ret="n";
				//PrimeFaces.current().ajax().update("panelBtn");
				
			}
		}
	}else {
		//System.err.println("mail hav not ;");
		if(!(pattern.matcher(s).matches()) ) {
			System.err.println("mail not valide");
			ret="n";
			//PrimeFaces.current().ajax().update("panelBtn");
			
		}
	}
	
	return ret;
	
}
public void valideUser() {
	
	System.err.println("valide");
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
	
	public void addMessage() {
		// System.err.println("ds ajax bool! : "+defProv);
		 String def="le mot de passe sera réinitialisé";
		 String prov="le mot de passe ne sera pas réinitialisé";
		 		 
	        String summary = defProv ? def : prov;
	        FacesContext.getCurrentInstance().addMessage("msgs", new FacesMessage(summary));
	    }
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String[] getSelectedRoles() {
		return selectedRoles;
	}

	public void setSelectedRoles(String[] selectedRoles) {
		this.selectedRoles = selectedRoles;
	}

	public List<String> getRoles() {
		return roles;
	}

	public void setRoles(List<String> roles) {
		this.roles = roles;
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

	public List<Direction> getDirectionList() {
		return directionList;
	}

	public void setDirectionList(List<Direction> directionList) {
		this.directionList = directionList;
	}

	public Direction getDirection() {
		return direction;
	}

	public void setDirection(Direction direction) {
		this.direction = direction;
	}

	public String getOrgSelected() {
		return orgSelected;
	}

	public void setOrgSelected(String orgSelected) {
		this.orgSelected = orgSelected;
	}

	public String getDirSelected() {
		return dirSelected;
	}

	public void setDirSelected(String dirSelected) {
		this.dirSelected = dirSelected;
	}

	public Roles getSelectedroles() {
		return selectedroles;
	}

	public void setSelectedroles(Roles selectedroles) {
		this.selectedroles = selectedroles;
	}

	public List<Roles> getLiRoles() {
		return liRoles;
	}

	public void setLiRoles(List<Roles> liRoles) {
		this.liRoles = liRoles;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public List<Roles> getSelectedLiRoles() {
		return selectedLiRoles;
	}

	public void setSelectedLiRoles(List<Roles> selectedLiRoles) {
		this.selectedLiRoles = selectedLiRoles;
	}

	public Set<Roles> getSelectedSetRoles() {
		return selectedSetRoles;
	}

	public void setSelectedSetRoles(Set<Roles> selectedSetRoles) {
		this.selectedSetRoles = selectedSetRoles;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public LazyDataModel<User> getUsers() {
		return users;
	}

	public void setUsers(LazyDataModel<User> users) {
		this.users = users;
	}

	public Filter<User> getFilter() {
		return filter;
	}

	public void setFilter(Filter<User> filter) {
		this.filter = filter;
	}

	public User getSelectedUser() {
		return selectedUser;
	}

	public void setSelectedUser(User selectedUser) {
		this.selectedUser = selectedUser;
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

	public Files getFiles() {
		return files;
	}

	public void setFiles(Files files) {
		this.files = files;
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

	public List<Files> getLiSourceNotInTarget() {
		return liSourceNotInTarget;
	}

	public void setLiSourceNotInTarget(List<Files> liSourceNotInTarget) {
		this.liSourceNotInTarget = liSourceNotInTarget;
	}

	public boolean isDefProv() {
		return defProv;
	}

	public void setDefProv(boolean defProv) {
		this.defProv = defProv;
	}

	public String getPasswordReset() {
		return passwordReset;
	}

	public void setPasswordReset(String passwordReset) {
		this.passwordReset = passwordReset;
	}

	public String getShow() {
		return show;
	}

	public void setShow(String show) {
		this.show = show;
	}

	public List<User> getFilteredValue() {
		return filteredValue;
	}

	public void setFilteredValue(List<User> filteredValue) {
		this.filteredValue = filteredValue;
	}

	

	

}
