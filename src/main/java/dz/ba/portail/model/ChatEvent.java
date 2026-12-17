package dz.ba.portail.model;

import java.io.Serializable;
//import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
//import java.util.Collections;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;

import javax.persistence.CascadeType;
//import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

//import org.apache.commons.collections4.map.HashedMap;
import org.hibernate.annotations.GenericGenerator;

@Entity
public class ChatEvent implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1294626126215961646L;
	
	@Id
	  
	  @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	  
	  @GenericGenerator(name = "native", strategy = "native")
	private Long id;
	
	private String nameEvent;

    private String userCreator;

	/*
	 * @ElementCollection //private List<String> userList=new ArrayList<String>();
	 * private Collection<String> userList=new HashSet<String>();
	 */
	
    
    @OneToMany(mappedBy = "idEvent",orphanRemoval = true,cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    private Collection<UsersEvents> UsersEventsList=new ArrayList<UsersEvents>();
    
    private int nbrUserConnected;
    private int nbrUserInvitation;
    
	
	private LocalDateTime dateEventStart;
	private LocalDateTime dateEventEnd;
	
	private String active;
private String description;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNameEvent() {
		return nameEvent;
	}

	public void setNameEvent(String nameEvent) {
		this.nameEvent = nameEvent;
	}

	public String getUserCreator() {
		return userCreator;
	}

	public void setUserCreator(String userCreator) {
		this.userCreator = userCreator;
	}

	

	public int getNbrUserConnected() {
		return nbrUserConnected;
	}

	public void setNbrUserConnected(int nbrUserConnected) {
		this.nbrUserConnected = nbrUserConnected;
	}

	public LocalDateTime getDateEventStart() {
		return dateEventStart;
	}

	public void setDateEventStart(LocalDateTime dateEventStart) {
		this.dateEventStart = dateEventStart;
	}

	public LocalDateTime getDateEventEnd() {
		return dateEventEnd;
	}

	public void setDateEventEnd(LocalDateTime dateEventEnd) {
		this.dateEventEnd = dateEventEnd;
	}

	public String getActive() {
		return active;
	}

	public void setActive(String active) {
		this.active = active;
	}

	

	public ChatEvent() {
		super();
		// TODO Auto-generated constructor stub
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	
	

	

	public int getNbrUserInvitation() {
		return nbrUserInvitation;
	}

	public void setNbrUserInvitation(int nbrUserInvitation) {
		this.nbrUserInvitation = nbrUserInvitation;
	}

	

	public Collection<UsersEvents> getUsersEventsList() {
		return UsersEventsList;
	}

	public void setUsersEventsList(Collection<UsersEvents> usersEventsList) {
		UsersEventsList = usersEventsList;
	}

	public ChatEvent(String nameEvent, String userCreator, Collection<UsersEvents> usersEventsList,
			int nbrUserConnected, int nbrUserInvitation, LocalDateTime dateEventStart, LocalDateTime dateEventEnd,
			String active, String description) {
		super();
		this.nameEvent = nameEvent;
		this.userCreator = userCreator;
		UsersEventsList = usersEventsList;
		this.nbrUserConnected = nbrUserConnected;
		this.nbrUserInvitation = nbrUserInvitation;
		this.dateEventStart = dateEventStart;
		this.dateEventEnd = dateEventEnd;
		this.active = active;
		this.description = description;
	}
	
	
	public void addUserEvents(UsersEvents usEvent) {
		this.UsersEventsList.add(usEvent);
		usEvent.setIdEvent(this);
	}
	
	public void RemoveUserEvents(UsersEvents usEvent) {
		this.UsersEventsList.remove(usEvent);
		usEvent.setIdEvent(null);
	}
	
	
}
