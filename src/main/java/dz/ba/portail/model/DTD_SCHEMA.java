package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class DTD_SCHEMA implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5550236124809056346L;
	@Id
	private String id;
	private String dtd_schema;
	private String dtd_schema_name;
	private String dtd_schema_path;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getDtd_schema() {
		return dtd_schema;
	}
	public void setDtd_schema(String dtd_schema) {
		this.dtd_schema = dtd_schema;
	}
	public String getDtd_schema_name() {
		return dtd_schema_name;
	}
	public void setDtd_schema_name(String dtd_schema_name) {
		this.dtd_schema_name = dtd_schema_name;
	}
	public String getDtd_schema_path() {
		return dtd_schema_path;
	}
	public void setDtd_schema_path(String dtd_schema_path) {
		this.dtd_schema_path = dtd_schema_path;
	}
}
