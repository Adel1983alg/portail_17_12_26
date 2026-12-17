package dz.ba.portail.bean;

import static com.github.adminfaces.template.util.Assert.has;
import static dz.ba.portail.util.Utils.addDetailMessage;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

import org.apache.commons.collections4.ComparatorUtils;
import org.omnifaces.util.Faces;
import org.primefaces.PrimeFaces;
import org.primefaces.event.SelectEvent;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.filter.FilterConstraint;
import org.primefaces.util.LocaleUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import dz.ba.portail.infra.model.Filter;
import dz.ba.portail.infra.model.LazySorter;
import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Echeancier;
import dz.ba.portail.model.Envoi;
import dz.ba.portail.model.Files;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Roles;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.service.EnvoiService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.RoleService;
import dz.ba.portail.service.UserSercvice;

//@Component
//@ViewScoped
//@Transactional
public class EnvoisForm implements Serializable{



	/**
	 * 
	 */
	private static final long serialVersionUID = 996449097864501955L;
	private Long id;
	private User user;

	

	

	private Organisme organisme;
	private List<Organisme> organismeList;
	
	private Organisme organismeDest;
	

	private Direction direction;
	private List<Direction> directionList;
	
	private Direction directionDest;
	private List<Direction> directionListDest;
	
	private List<Files> filesList;
	
	private List<Echeancier> echeancierList;

	private String orgSelected;
	private String dirSelected;

	private Envoi selectedEnvoi;

	private String password;
	private String username;

	private String email;
	private boolean edit;

	private Status status;
	private List<Status> statusList;

	@Autowired
	EnvoiService enService;
	
	@Autowired
	UserSercvice uService;

	@Autowired
	RoleService rService;

	@Autowired
	OrganismeService oService;

	@Autowired
	BCryptPasswordEncoder passEncoder;

	private LazyDataModel<Envoi> envois;
	List<Envoi> allEnvoi;
	private Filter<User> filter = new Filter<User>(new User());
	
	private String className;
	private String buttonName;
	private String iClass;

	@Inject
	SessionMB sessionMB;
	private Envoi envoi;

	@PostConstruct
	public void init() {
		/*
		 * if(Faces.isAjaxRequest()){ return; } if (has(id)) { user =
		 * uService.getUser(id);//carService.findById(id); } else { user = new User(); }
		 */
		// user=new User();

		//allEnvoi = enService.getAllEnvoi();
		buttonName="Ajouter";
		className="btnAdd";
		iClass="fa fa-plus pull-left";
	
		/*
		 * Set<User> allSetUser= allUser.stream().map(u -> new
		 * User(u.getIdUser(),u.getUsername(),u.getPassword()
		 * ,u.getUserupload(),u.getStatus(),u.getIdDirection(),u.getEmail(),u.
		 * getDateCreation() ,u.getCreatedBy())) .collect(Collectors.toSet());
		 */
		System.err.println("init");

		envois = new LazyDataModel<Envoi>() {

			/**
			* 
			*/
			private static final long serialVersionUID = -1678368041821796366L;
			/*
			 * @Override public List<User> load(int first, int pageSize, String sortField,
			 * org.primefaces.model.SortOrder sortOrder, Map<String, Object> filters) {
			 * dz.ba.portail.infra.model.SortOrder order = null; if
			 * (sortOrder != null) { order = sortOrder.equals(SortOrder.ASCENDING) ?
			 * dz.ba.portail.infra.model.SortOrder.ASCENDING :
			 * sortOrder.equals(SortOrder.DESCENDING) ?
			 * dz.ba.portail.infra.model.SortOrder.DESCENDING :
			 * dz.ba.portail.infra.model.SortOrder.UNSORTED; }
			 * filter.setFirst(first).setPageSize(pageSize)
			 * .setSortField(sortField).setSortOrder(order) .setParams(filters); List<User>
			 * list = paginate(filter); setRowCount((int) count(filter)); return list; }
			 */

			@Override
			public String getRowKey(Envoi envoi) {
				return String.valueOf(envoi.getIdenvoi());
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
			
			public Envoi getRowData(String rowKey) {
		        for (Envoi envoi : allEnvoi) {
		            System.err.println("in get row data for user");
		        	if (envoi.getIdenvoi()== Integer.parseInt(rowKey)) {
		                System.err.println("in get row data user found");
		        		return envoi;
		            }
		        }

		        return null;
		    }

			@Override
			public List<Envoi> load(int first, int pageSize, Map<String, SortMeta> sortBy,
					Map<String, FilterMeta> filterBy) {
				// TODO Auto-generated method stub
				long rowCount = allEnvoi.stream()
						.filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o)).count();
System.err.println("ds load: "+first+" size: "+pageSize);
				Pageable paging=PageRequest.of(first/pageSize, pageSize);
				System.err.println("paging offset: "+paging.getOffset()+" page number: "+paging.getPageNumber()
				+" page size: "+paging.getPageSize());
				Page<Envoi> pageUser;
				// =enService.getAllEnvoiPage(paging);
				//}
					
				
		//		List<Envoi> liEnvoiPage=pageUser.getContent();
			//	System.err.println("li user page: "+liEnvoiPage.size());
				long rowCountPage=0;
						//pageUser.getTotalElements();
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
				return allEnvoi;

				// List<User> list = paginate(filter);

				// rowCount
				// setRowCount((int) count(filter));
			//	setRowCount((int) rowCount);
			//	return liEnvoiPage;

			}

		};

	/*
	 * organismeList = oService.getAllOrganisme(); System.err.println("li org: " +
	 * organismeList.size());
	 * 
	 * 
	 * statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
	 */
	}

	public void remove() throws IOException {
		if (has(user) && has(user.getIdUser())) {
			uService.remove(user);
			addDetailMessage("User " + user.getUsername() + " removed successfully");
			Faces.getFlash().setKeepMessages(true);
			Faces.redirect("listUsers.jsf");
		}
	}

	public void select(SelectEvent<Envoi> event) {
		System.err.println("select");
	//	System.err.println("sel: " + selectedEnvoi.getIdDirectionDest() + " role: " + selectedEnvoi.getIdDirectionSource());
		
		if (this.selectedEnvoi == null) {
			System.err.println("null select");
			this.selectedEnvoi = new Envoi();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			iClass="fa fa-plus pull-left";
			System.err.println("edit: " + edit);
		} else {
			System.err.println("not new select");
			edit = false;
		//	organisme=selectedEnvoi.getIdDirectionSource().getIdOrganisme();
		//	organismeDest=selectedEnvoi.getIdDirectionDest().getIdOrganisme();
			buttonName="Modifier";
			className="btnEdit";
			iClass="fa fa-edit pull-left";
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			//System.err.println("edit: " + edit+" organisme: "+organisme.getOrganismename());

		}
	}

	public void openNew() {

		if (this.selectedEnvoi == null) {
			System.err.println("null new");
			this.selectedEnvoi = new Envoi();
			edit = true;
			buttonName="Ajouter";
			className="btnAdd";
			System.err.println("edit: " + edit);
		} else {
			System.err.println("not new");
			edit = false;
	//		organisme=selectedEnvoi.getIdDirectionSource().getIdOrganisme();
	//		organismeDest=selectedEnvoi.getIdDirectionDest().getIdOrganisme();
			buttonName="Modifier";
			className="btnEdit";
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			System.err.println("edit: " + edit+" organisme: "+organisme.getOrganismename());

		}
	}

	@Transactional
	public void save() {
		String msg;
		System.err.println("ds save");
		
		System.err.println("ds save orga: " + organisme);
		System.err.println("ds save dire: " + direction);
		
		

		// List<Roles> li=rService.getAllRolesByIDs(selectedRoles);

		// user.setRoleUser(selectedSetRoles);
		
		if (this.selectedEnvoi.getIdenvoi() == null) {
             envoi=new Envoi();
			
			user.setStatus(Status.ACTIVER);
			user.setCreatedBy(sessionMB.getCurrentUser());
			user.setDateCreation(LocalDate.now());
			

			if (direction == null) {
				System.err.println("direction null");
				direction = new Direction();
				direction.setIddirection(organisme.getOrganismeAbreviation());
				direction.setIdOrganisme(organisme);
				user.setIdDirection(direction);
			} else {
				System.err.println("direction not null");
				user.setIdDirection(direction);
			}
			user.setUserupload(null);
		//	System.err.println("before save: "+this.selectedUser.getRoleUser().size());
			User userSaved = uService.add(user);
			System.err.println("user saved: " + userSaved.getIdUser());
			System.err.println("user saved: " + userSaved.getRoleUser().size());
			// userSaved.setRoleUser(selectedSetRoles);

		//**********	userSaved.getRoleUser().addAll( this.selectedUser.getRoleUser());//selectedSetRoles);

			uService.add(userSaved);
			
			/*
			 * for(Roles r:selectedSetRoles) { System.err.println("r user: "+r);
			 * System.err.println("user saved id: "+userSaved.getIdUser());
			 * System.err.println("user saved created by: "+userSaved.getCreatedBy()); //
			 * //userSaved.getRoleUser().add(r); r.addUser(userSaved);
			 * //userSaved.addRoles(r); }
			 */

//			msg = "Envoi from " + this.selectedEnvoi.getIdDirectionSource().getDirectionname() + " To "+ this.selectedEnvoi.getIdDirectionDest().getDirectionname() + " created successfully";
		} else {
			System.err.println("save user not null");
			//**********uService.add(this.selectedUser);
//			msg = "Envoi from " + this.selectedEnvoi.getIdDirectionSource().getDirectionname() + " To "+ this.selectedEnvoi.getIdDirectionDest().getDirectionname() + " updated successfully";
		}

		/*
		 * if (user.getIdUser() == null) { System.err.println("save user null");
		 * 
		 * user=new User();
		 * 
		 * user.setUsername(username); String newPass= passEncoder.encode(password);
		 * System.err.println("new pass: "+newPass); user.setPassword(newPass);
		 * user.setStatus(Status.ACTIVER);
		 * user.setCreatedBy(sessionMB.getCurrentUser());
		 * user.setDateCreation(LocalDate.now());
		 * System.err.println("user form email: "+email); user.setEmail("");
		 * if(direction==null) { System.err.println("direction null"); direction=new
		 * Direction(); direction.setIddirection(organisme.getOrganismeAbreviation());
		 * direction.setIdOrganisme(organisme); user.setIdDirection(direction); }else {
		 * System.err.println("direction not null"); user.setIdDirection(direction); }
		 * user.setUserupload(null); User userSaved=uService.add(user);
		 * System.err.println("user saved: "+userSaved.getIdUser());
		 * //userSaved.setRoleUser(selectedSetRoles);
		 * 
		 * userSaved.getRoleUser().addAll(selectedSetRoles);
		 * 
		 * uService.add(userSaved);
		 * 
		 * for(Roles r:selectedSetRoles) { System.err.println("r user: "+r);
		 * System.err.println("user saved id: "+userSaved.getIdUser());
		 * System.err.println("user saved created by: "+userSaved.getCreatedBy()); //
		 * //userSaved.getRoleUser().add(r); r.addUser(userSaved);
		 * //userSaved.addRoles(r); }
		 * 
		 * 
		 * msg = "User " + user.getUsername() + " created successfully"; } else {
		 * System.err.println("save user not null"); uService.add(user); msg = "User " +
		 * user.getUsername() + " updated successfully"; }
		 */

	//	addDetailMessage(msg);
		PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
		PrimeFaces.current().ajax().update("msgs","table");
	}

	public void clear() {
		user = new User();
		id = null;
	}

	public boolean isNew() {
		return user == null || user.getIdUser() == null;

	}

	public void handlevalueChange() {
		System.err.println("change");
		System.err.println("change organisme: " + organisme);
		directionList = (List<Direction>) oService.getDirectionByOrganismeId(organisme.getIdorganisme())
				.getDirectionCollection();
		// directionList=(List<Direction>) organisme.getDirectionCollection();

		System.err.println("direction list: " + directionList.size());
	}
	
	public void handlevalueChangeDest() {
		System.err.println("change");
		System.err.println("change organisme dest: " + organismeDest);
		directionListDest = (List<Direction>) oService.getDirectionByOrganismeId(organismeDest.getIdorganisme())
				.getDirectionCollection();
		// directionList=(List<Direction>) organisme.getDirectionCollection();

		System.err.println("direction list dest: " + directionListDest.size());
	}
	
	public void handlevalueChangeDirection() {
		System.err.println("change direction");
		System.err.println("change organisme dest: " + direction);
		filesList=(List<Files>) direction.getFilesCollection();
		// directionList=(List<Direction>) organisme.getDirectionCollection();

		System.err.println("direction list file: " + filesList.size());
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

	

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	

	public Filter<User> getFilter() {
		return filter;
	}

	public void setFilter(Filter<User> filter) {
		this.filter = filter;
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

	public LazyDataModel<Envoi> getEnvois() {
		return envois;
	}

	public void setEnvois(LazyDataModel<Envoi> envois) {
		this.envois = envois;
	}

	public Organisme getOrganismeDest() {
		return organismeDest;
	}

	public void setOrganismeDest(Organisme organismeDest) {
		this.organismeDest = organismeDest;
	}

	public Envoi getSelectedEnvoi() {
		return selectedEnvoi;
	}

	public void setSelectedEnvoi(Envoi selectedEnvoi) {
		this.selectedEnvoi = selectedEnvoi;
	}

	public Envoi getEnvoi() {
		return envoi;
	}

	public void setEnvoi(Envoi envoi) {
		this.envoi = envoi;
	}

	public Direction getDirectionDest() {
		return directionDest;
	}

	public void setDirectionDest(Direction directionDest) {
		this.directionDest = directionDest;
	}

	public List<Direction> getDirectionListDest() {
		return directionListDest;
	}

	public void setDirectionListDest(List<Direction> directionListDest) {
		this.directionListDest = directionListDest;
	}

	public List<Files> getFilesList() {
		return filesList;
	}

	public void setFilesList(List<Files> filesList) {
		this.filesList = filesList;
	}

	public List<Echeancier> getEcheancierList() {
		return echeancierList;
	}

	public void setEcheancierList(List<Echeancier> echeancierList) {
		this.echeancierList = echeancierList;
	}


}
