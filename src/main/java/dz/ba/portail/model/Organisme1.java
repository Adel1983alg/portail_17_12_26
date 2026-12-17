package dz.ba.portail.model;

public class Organisme1 {

	private String id;
	private String description;
	
	
	
	public Organisme1() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Organisme1(String id, String description) {
		super();
		this.id = id;
		this.description = description;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	
}
