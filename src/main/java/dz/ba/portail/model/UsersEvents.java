package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;


@Entity
public class UsersEvents implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -1600015153465074495L;
	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
    //@Basic(optional = false)
    //@NotNull
    //@Size(min = 1, max = 45)
    //@Column(name = "idfiles")
    private Long idUserEvents;
	
	
	private String userEventName;
	
	private String userConnectedToEvent;
	
	private String userReceivedEvent;
	
	@JoinColumn(name = "id_Event", referencedColumnName = "id")
    @ManyToOne
    private ChatEvent idEvent;

	public Long getIdUserEvents() {
		return idUserEvents;
	}

	public void setIdUserEvents(Long idUserEvents) {
		this.idUserEvents = idUserEvents;
	}

	public String getUserEventName() {
		return userEventName;
	}

	public void setUserEventName(String userEventName) {
		this.userEventName = userEventName;
	}

	public String getUserConnectedToEvent() {
		return userConnectedToEvent;
	}

	public void setUserConnectedToEvent(String userConnectedToEvent) {
		this.userConnectedToEvent = userConnectedToEvent;
	}

	public String getUserReceivedEvent() {
		return userReceivedEvent;
	}

	public void setUserReceivedEvent(String userReceivedEvent) {
		this.userReceivedEvent = userReceivedEvent;
	}

	public ChatEvent getIdEvent() {
		return idEvent;
	}

	public void setIdEvent(ChatEvent idEvent) {
		this.idEvent = idEvent;
	}

	public UsersEvents() {
		super();
		// TODO Auto-generated constructor stub
	}

	public UsersEvents(String userEventName, String userConnectedToEvent, String userReceivedEvent, ChatEvent idEvent) {
		super();
		this.userEventName = userEventName;
		this.userConnectedToEvent = userConnectedToEvent;
		this.userReceivedEvent = userReceivedEvent;
		this.idEvent = idEvent;
	}

	public UsersEvents(String userEventName, String userConnectedToEvent, String userReceivedEvent) {
		super();
		
		this.userEventName = userEventName;
		this.userConnectedToEvent = userConnectedToEvent;
		this.userReceivedEvent = userReceivedEvent;
	}

}
