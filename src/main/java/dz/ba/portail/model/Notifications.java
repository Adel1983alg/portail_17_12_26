package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

//@Entity
public class Notifications implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2710183461387985359L;

	@Id
	  
	  @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	  
	  @GenericGenerator(name = "native", strategy = "native")
	private Long id;
	
	private String nameNotif;
	
	/*
	 * @ManyToOne
	 * 
	 * @JoinColumn(name="idUser_sender",referencedColumnName = "idusers") private
	 * User sender;
	 * 
	 * @ManyToOne
	 * 
	 * @JoinColumn(name="idUser_receiver" ,referencedColumnName = "idusers") private
	 * User receiver;
	 */	
	private LocalDate date_notif;
	
	private LocalDateTime time_notif;
	
	private boolean read;
	private boolean last;
	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNameNotif() {
		return nameNotif;
	}

	public void setNameNotif(String nameNotif) {
		this.nameNotif = nameNotif;
	}

	
	

	

	

	

	public boolean isLast() {
		return last;
	}

	public void setLast(boolean last) {
		this.last = last;
	}

	

	public boolean isRead() {
		return read;
	}

	public void setRead(boolean read) {
		this.read = read;
	}

	public Notifications() {
		super();
		// TODO Auto-generated constructor stub
	}

	public LocalDate getDate_notif() {
		return date_notif;
	}

	public void setDate_notif(LocalDate date_notif) {
		this.date_notif = date_notif;
	}

	public LocalDateTime getTime_notif() {
		return time_notif;
	}

	public void setTime_notif(LocalDateTime time_notif) {
		this.time_notif = time_notif;
	}

	
	

	

	

	
	
	
	
	
}
