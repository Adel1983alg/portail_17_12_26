package dz.ba.portail.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

import org.apache.commons.collections4.ComparatorUtils;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.filter.FilterConstraint;
import org.primefaces.util.LocaleUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.github.adminfaces.template.exception.BusinessException;

import dz.ba.portail.infra.model.Filter;
import dz.ba.portail.infra.model.LazySorter;
import dz.ba.portail.infra.model.SortOrder1;
import dz.ba.portail.model.Direction;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.model.User;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.service.RoleService;
import dz.ba.portail.service.UserSercvice;

import static com.github.adminfaces.template.util.Assert.has;
import static dz.ba.portail.util.Utils.addDetailMessage;

@Component
@ViewScoped
public class UsersList implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5938656471302017749L;

	@Autowired
	UserSercvice uService;
	
	@Inject
	SessionMB sessionMB;
	
	
    
    @Autowired
    RoleService rService;
    
    @Autowired
    OrganismeService oService;
    
    @Autowired
    BCryptPasswordEncoder passEncoder;
	
	private Filter<User> filter=new Filter<User>(new User());
	private  LazyDataModel<User> users;
	private List<User> selectedUsers; //users selected in checkbox column
private User selectedUser;
	private List<User> filteredValue;// datatable filteredValue attribute (column filters)
    
	private Long id;
    List<User> allUser;
    private String im=null;
    
    private List<Organisme> organismeList;
    private List<Direction> directionList;
    private Organisme	 organisme;

	private Direction direction;
    
	@PostConstruct
	public void init() {
		allUser=uService.getUsers();
		System.err.println("init");
	
		
		users=new LazyDataModel<User>() {
			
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
			    public String getRowKey(User user) {
			        return String.valueOf(user.getIdUser());
			    }
			  @Override 
			  public int getRowCount() { 
				  return super.getRowCount(); 
				  }
			  
			  @Override 
			  public User getRowData(String key) {
				  return uService.getUser(new  Long(key)); 
				  }

			  @Override
				public List<User> load(int first, int pageSize, Map<String, SortMeta> sortBy,
						Map<String, FilterMeta> filterBy) {
					// TODO Auto-generated method stub
				  long rowCount = allUser.stream()
			                .filter(o -> filter(FacesContext.getCurrentInstance(), filterBy.values(), o))
			                .count();
				  
				  List<User> liUse=allUser.stream().
							skip(first).filter(o->filter(FacesContext.getCurrentInstance(),filterBy.values(),o)).
							limit(pageSize).
							collect(Collectors.toList());
				  
				 
					 // sort
	                if (!sortBy.isEmpty()) {
	                    List<Comparator<User>> comparators = sortBy.values().stream()
	                            .map(o -> new LazySorter(o.getField(), o.getOrder()))
	                            .collect(Collectors.toList());
	                    Comparator<User> cp = ComparatorUtils.chainedComparator(comparators); // from apache
	                    liUse.sort(cp);
	                }
					
	                //List<User> list = paginate(filter); 
	                
	             // rowCount
	                //setRowCount((int) count(filter));
	                setRowCount((int) rowCount);
	                return liUse;
	                
	                
	            
					
				}
			
			 
			  
		  

		
		
		};
	}
	
    
		
	public void handlevalueChange() {
    	System.err.println("change");
    	System.err.println("change organisme: "+organisme);
    	directionList=(List<Direction>) oService.getDirectionByOrganismeId(organisme.getIdorganisme()).getDirectionCollection();
    	//directionList=(List<Direction>) organisme.getDirectionCollection();
    	
    	System.err.println("direction list: "+directionList.size());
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
	
	
	
	public long count(Filter<User> filter) {
        return allUser.stream()
                .filter(configFilter(filter).stream()
                        .reduce(Predicate::or).orElse(t -> true))
                .count();
    }
	
	
	private List<Predicate<User>> configFilter(Filter<User> filter) {
        List<Predicate<User>> predicates = new ArrayList<>();
        if (filter.hasParam("id")) {
            Predicate<User> idPredicate = (User c) -> c.getIdUser().equals(filter.getParam("id"));
            predicates.add(idPredicate);
        }

        

        if (has(filter.getEntity())) {
            User filterEntity = filter.getEntity();
            
        }
        return predicates;
    }
	
	
	
	
	
    public void delete() {
        int numCars = 0;
        for (User selectedUser : selectedUsers) {
            numCars++;
            uService.remove(selectedUser);
        }
        selectedUsers.clear();
        addDetailMessage(numCars + " Users deleted successfully!");
    }
    
    public void findUserById(Long id) {
        if (id == null) {
            throw new BusinessException("Provide User ID to load");
        }
        selectedUsers.add(uService.getUser(id));
    }
    
    public void clear() {
        filter = new Filter<User>(new User());
    }

    
	/*
	 * public List<User> paginate(Filter<User> filter) { List<User> pagedCars = new
	 * ArrayList<>(); if(has(filter.getSortOrder()) && !
	 * dz.ba.portail.infra.model.SortOrder1.UNSORTED.equals(filter.
	 * getSortOrder())) { System.err.println("has filter get sorted"); pagedCars =
	 * allUser.stream(). sorted((c1, c2) -> { if
	 * (filter.getSortOrder().isAscending()) { return
	 * c1.getIdUser().compareTo(c2.getIdUser()); } else { return
	 * c2.getIdUser().compareTo(c1.getIdUser()); } }) .collect(Collectors.toList());
	 * }else { pagedCars=allUser; } System.err.println("first: "+filter.getFirst());
	 * System.err.println("page size: "+filter.getPageSize()); int page =
	 * filter.getFirst() + filter.getPageSize(); System.err.println("page: "+page);
	 * if (filter.getParams().isEmpty()) { System.err.println("get param vide");
	 * System.err.println("first: "+allUser.size());
	 * System.err.println("paged : "+pagedCars.size());
	 * 
	 * //pagedCars = pagedCars.subList(filter.getFirst(), page > allUser.size() ?
	 * allUser.size() : page); if (allUser.size() > page) { try {
	 * System.err.println("all sup"); return pagedCars.subList(filter.getFirst(),
	 * page); } catch (IndexOutOfBoundsException e) { System.err.println("error");
	 * return pagedCars.subList(filter.getFirst(), filter.getFirst() +
	 * (allUser.size() % page)); } } else { System.err.println("end else"); return
	 * pagedCars; }
	 * 
	 * 
	 * //return pagedCars; } List<Predicate<User>> predicates =
	 * configFilter(filter);
	 * 
	 * List<User> pagedList = allUser.stream().filter(predicates
	 * .stream().reduce(Predicate::or).orElse(t -> true))
	 * .collect(Collectors.toList());
	 * 
	 * if (page < pagedList.size()) { pagedList =
	 * pagedList.subList(filter.getFirst(), page); }
	 * 
	 * 
	 * if (has(filter.getSortField())) { pagedList = pagedList.stream(). sorted((c1,
	 * c2) -> { boolean asc = SortOrder1.ASCENDING.equals(filter.getSortOrder()); if
	 * (asc) { return c1.getIdUser().compareTo(c2.getIdUser()); } else { return
	 * c2.getIdUser().compareTo(c1.getIdUser()); } }) .collect(Collectors.toList());
	 * } return pagedList; }
	 */

  
    public List<String> completeModel(String query) {
        
    	return allUser.stream().filter(c -> c.getUsername()
                .toLowerCase().contains(query.toLowerCase()))
                .map(User::getUsername)
                .collect(Collectors.toList());

    	
    	//List<String> result = uService.getUser1(query, Status.ACTIVER);
        //return result;
    }
    
    
	public LazyDataModel<User> getUsers() {
		return users;
	}

	public void setUsers(LazyDataModel<User> users) {
		this.users = users;
	}

	public List<User> getSelectedUsers() {
		return selectedUsers;
	}

	public void setSelectedUsers(List<User> selectedUsers) {
		this.selectedUsers = selectedUsers;
	}

	public List<User> getFilteredValue() {
		return filteredValue;
	}

	public void setFilteredValue(List<User> filteredValue) {
		this.filteredValue = filteredValue;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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


	public String getIm() {
		return im;
	}


	public void setIm(String im) {
		this.im = im;
	}
}
