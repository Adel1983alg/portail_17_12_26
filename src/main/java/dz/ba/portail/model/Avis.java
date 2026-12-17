package dz.ba.portail.model;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class Avis {

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private Long id_avis;
	
	private String content_avis;
	
	private LocalDate date_avis;
	
	@Enumerated(EnumType.STRING)
	private TypeAvis type_avis;
	
	private String username;
	
	private String organisme;
    @Enumerated(EnumType.STRING)
	private Status status;
    private String color;
    
	public Long getId_avis() {
		return id_avis;
	}

	public void setId_avis(Long id_avis) {
		this.id_avis = id_avis;
	}

	public String getContent_avis() {
		return content_avis;
	}

	public void setContent_avis(String content_avis) {
		this.content_avis = content_avis;
	}

	public LocalDate getDate_avis() {
		return date_avis;
	}

	public void setDate_avis(LocalDate date_avis) {
		this.date_avis = date_avis;
	}

	
	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setType_avis(TypeAvis type_avis) {
		this.type_avis = type_avis;
	}

	public String getOrganisme() {
		return organisme;
	}

	public void setOrganisme(String organisme) {
		this.organisme = organisme;
	}

	public TypeAvis getType_avis() {
		return type_avis;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}
}
