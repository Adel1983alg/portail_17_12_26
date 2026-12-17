package dz.ba.portail.model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;



@Entity
public class Mail_Bean implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 8069208730696698657L;
	
	@Id
	private String emailId;
	private String org;
	private String stat;
	private String uses;
	
	@ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "email_files", 
            joinColumns = { @JoinColumn(name = "fk_email") }, 
            inverseJoinColumns = { @JoinColumn(name = "fk_files") })
	private Set<Files> setFiles = new HashSet<Files>();
	
	@ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "email_user", 
            joinColumns = { @JoinColumn(name = "fk_email") }, 
            inverseJoinColumns = { @JoinColumn(name = "fk_user") })
	private Set<User> setUsers = new HashSet<User>();
	
	@ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "email_organismes", 
            joinColumns = { @JoinColumn(name = "fk_email") }, 
            inverseJoinColumns = { @JoinColumn(name = "fk_organismes") })
	private Set<Organisme> setOrganismes = new HashSet<Organisme>();
	
	public Set<Files> getSetFiles() {
		return setFiles;
	}
	public void setSetFiles(Set<Files> setFiles) {
		this.setFiles = setFiles;
	}
	public Set<User> getSetUsers() {
		return setUsers;
	}
	public void setSetUsers(Set<User> setUsers) {
		this.setUsers = setUsers;
	}
	public Set<Organisme> getSetOrganismes() {
		return setOrganismes;
	}
	public void setSetOrganismes(Set<Organisme> setOrganismes) {
		this.setOrganismes = setOrganismes;
	}
	public String getUses() {
		return uses;
	}
	public void setUses(String uses) {
		this.uses = uses;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getOrg() {
		return org;
	}
	public void setOrg(String org) {
		this.org = org;
	}
	public String getStat() {
		return stat;
	}
	public void setStat(String stat) {
		this.stat = stat;
	}
}
