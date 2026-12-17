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
import javax.faces.application.FacesMessage;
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
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.github.adminfaces.template.exception.BusinessException;

import dz.ba.portail.infra.model.Filter;
import dz.ba.portail.infra.model.LazySorter;
import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Roles;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.service.DirectionService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.RoleService;
import dz.ba.portail.service.UserSercvice;

@Component
@ViewScoped
@Transactional
//@RequestScoped

public class UsersBank implements Serializable{


	/**
	 * 
	 */
	private static final long serialVersionUID = -7076531388130696201L;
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
	private List<Direction> directionList;

	private String orgSelected;
	private String dirSelected;

	private User selectedUser;
	private User filteredValue;
	
	private List<User> filteredValue1;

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
	BCryptPasswordEncoder passEncoder1;
	
	@Autowired
	PasswordEncoder passEncoder;
	
	@Autowired
	DirectionService dService;

	private LazyDataModel<User> users;
	private List<User> allUser;
	private Filter<User> filter = new Filter<User>(new User());
	
	private String className;
	private String buttonName;
	private String iClass;
	
	private String name;

	@Inject
	SessionMB sessionMB;

	@PostConstruct
	public void init() {
		/*
		 * if(Faces.isAjaxRequest()){ return; } if (has(id)) { user =
		 * uService.getUser(id);//carService.findById(id); } else { user = new User(); }
		 */
		// user=new User();

		//allUser = uService.getUsers();
		allUser = uService.getAllByIdOrg(sessionMB.getId_organisme());
		buttonName="Modifier";
		//className="btnAdd";
		//iClass="fa fa-plus pull-left";
		
		className="btnEdit";
		iClass="fa fa-edit pull-left";
			
		liRoles = rService.getAllRoles();
		// Set<Integer> targetSet = new HashSet<>(sourceList);
		selectedSetRoles = liRoles.stream().map(r -> new Roles(r.getRoleId(), r.getRoleName()))
				.collect(Collectors.toSet());
		System.err.println("li rol: " + liRoles.size());
		System.err.println("set rol: " + selectedSetRoles.size());
		roles = new ArrayList<String>();
		for (Roles r : liRoles) {
			if (!(roles.contains(r.getRoleId()))) {
				System.err.println("rol id: " + r.getRoleId());
				roles.add(r.getRoleId());
			}
		}
		System.err.println("li roles: " + roles.size());
		statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
	
	    //name =sessionMB.getCurrentUser();
	}

	public void select(SelectEvent<User> event) {
		System.err.println("select");
		//System.err.println("sel: " + selectedUser.getUsername() + " role: " + selectedUser.getRoleUser());
		/*
		 * System.err.println("sel direct: " + selectedUser.getIdDirection() +
		 * " dir name: " + selectedUser.getIdDirection().getDirectionname());
		 */
		// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
		
		System.err.println("sel direct: " + event.getObject().getUsername());
		if (this.selectedUser == null) {
			System.err.println("null select");
			
			System.err.println("edit: " + edit);
		} else {
			System.err.println("not new select");
			edit = false;
			organisme=selectedUser.getIdDirection().getIdOrganisme();
			buttonName="Modifier";
			className="btnEdit";
			iClass="fa fa-edit pull-left";
			// selectedSetRoles.addAll(this.selectedUser.getRoleUser());
			//System.err.println("edit: " + edit+" organisme: "+organisme.getOrganismename());

		}
	}

	public void openNew() {

		if (this.selectedUser == null) {
			System.err.println("null new");
			
		} else {
			System.err.println("not new");
			edit = false;
			organisme=selectedUser.getIdDirection().getIdOrganisme();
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
		System.err.println("ds save userna: " + username);
		System.err.println("ds save pass: " + password);
		System.err.println("ds save li role: " + liRoles);
		System.err.println("ds save orga: " + organisme);
		System.err.println("ds save dire: " + direction);
		
		System.err.println("ds save set role: " + selectedSetRoles);

		// List<Roles> li=rService.getAllRolesByIDs(selectedRoles);

		// user.setRoleUser(selectedSetRoles);
		
		if (this.selectedUser.getIdUser() == null) {
user=new User();
			String newPass = passEncoder.encode(this.selectedUser.getPassword());
			System.err.println("new pass: " + newPass);
			user.setUsername(this.selectedUser.getUsername());
			user.setPassword(newPass);
			user.setStatus(Status.ACTIVER);
			user.setCreatedBy(sessionMB.getCurrentUser());
			user.setDateCreation(LocalDate.now());
			user.setEmail("o");

			if (direction == null) {
				System.err.println("direction null");
				direction = new Direction();
				direction.setIddirection(organisme.getOrganismeAbreviation());
				direction.setIdOrganisme(organisme);
				
				Direction d=dService.findOne(direction.getIddirection());
				if(d==null) {
					System.err.println("direction null but not find one -->create direction");
				     Direction d1=	dService.saveDirection(direction);
				     if(d1!=null) {
				    	 System.err.println("create direction success");
				    	 user.setIdDirection(direction);
				     }
				}else {
					System.err.println("direction null but existe -->not create direction");
					user.setIdDirection(direction);
				}
				//user.setIdDirection(direction);
			} else {
				System.err.println("direction not null");
				user.setIdDirection(direction);
			}
			user.setUserupload("n"); // user pass is default
			System.err.println("before save: "+this.selectedUser.getRoleUser().size());
			User userSaved = uService.add(user);
			System.err.println("user saved: " + userSaved.getIdUser());
			System.err.println("user saved: " + userSaved.getRoleUser().size());
			// userSaved.setRoleUser(selectedSetRoles);

			userSaved.getRoleUser().addAll( this.selectedUser.getRoleUser());//selectedSetRoles);

			uService.add(userSaved);
			
			/*
			 * for(Roles r:selectedSetRoles) { System.err.println("r user: "+r);
			 * System.err.println("user saved id: "+userSaved.getIdUser());
			 * System.err.println("user saved created by: "+userSaved.getCreatedBy()); //
			 * //userSaved.getRoleUser().add(r); r.addUser(userSaved);
			 * //userSaved.addRoles(r); }
			 */

			msg = "User " + this.selectedUser.getUsername() + " created successfully";
		} else {
			System.err.println("save user not null: "+this.selectedUser.getPassword()+" new: "+password);
			this.selectedUser.setEmail("o");
			String newPass = passEncoder.encode(password);
			System.err.println("new pass: " + newPass);
			System.err.println("bcrypt: "+passEncoder1.encode(password));
			this.selectedUser.setPassword(newPass);
			this.selectedUser.setUserupload("n");
			uService.add(this.selectedUser);
			msg = "User " + this.selectedUser.getUsername() + " updated successfully";
		}

	

		//addDetailMessage(msg);
		FacesContext.getCurrentInstance().addMessage("msgs",
				new FacesMessage(FacesMessage.SEVERITY_INFO, "SUCCESS",
						msg));
		PrimeFaces.current().executeScript("PF('dlgLogin').hide() ");
		//PrimeFaces.current().ajax().update("msgs","fU:table");
	}

	public void clear() {
		user = new User();
		id = null;
	}

	public boolean isNew() {
		return user == null || user.getIdUser() == null;

	}

	public void findUserByName(String username) {
		 if (username == null) {
	            throw new BusinessException("Provide User name to load");
	        }
	    System.err.println("ds find user");    
		selectedUser=uService.getUserByUsername(username);
		if(selectedUser!=null) {
			System.err.println("find select: "+selectedUser.getUsername());
		}
		
		name=selectedUser.getUsername();
		
		
	}
	
	 public List<User> completeModel(String query) {
	        List<User> result = getModels(query);
	        return result;
	    }
	
	
	 public List<User> getModels(String query) {
	        return allUser.stream().filter(c -> c.getUsername()
	                .toLowerCase().contains(query.toLowerCase()))
	                //.map(User::getUsername)
	                .collect(Collectors.toList());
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

	public List<User> getAllUser() {
		return allUser;
	}

	public void setAllUser(List<User> allUser) {
		this.allUser = allUser;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public User getFilteredValue() {
		return filteredValue;
	}

	public void setFilteredValue(User filteredValue) {
		this.filteredValue = filteredValue;
	}

	public List<User> getFilteredValue1() {
		return filteredValue1;
	}

	public void setFilteredValue1(List<User> filteredValue1) {
		this.filteredValue1 = filteredValue1;
	}


}
