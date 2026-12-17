package dz.ba.portail.model;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import javax.mail.search.SearchTerm;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class Roles implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6942564449378537510L;
	@Id
	/*
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 */
	private String roleId;
	private String roleName;
	@ManyToMany(mappedBy = "roleUser")
	//@JoinColumn(name = "idUser")
	private Set<User>  user=new HashSet<User>();
	
	public void addUser(User user) {
		this.user.add(user);
		user.getRoleUser().add(this);
	}
	
	public void removeUser(User user) {
		this.user.remove(user);
		user.getRoleUser().remove(this);
	}
	
	public String getRoleId() {
		return roleId;
	}
	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}
	public String getRoleName() {
		return roleName;
	}
	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}
	public Roles(String roleId, String roleName) {
		super();
		this.roleId = roleId;
		this.roleName = roleName;
	}
	public Roles() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Set<User> getUser() {
		return user;
	}
	public void setUser(Set<User> user) {
		this.user = user;
	}

	public Roles(String roleId, String roleName, Set<User> user) {
		super();
		this.roleId = roleId;
		this.roleName = roleName;
		this.user = user;
	}

	@Override
	public int hashCode() {
		return Objects.hash(roleId, roleName);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Roles other = (Roles) obj;
		return Objects.equals(roleId, other.roleId) && Objects.equals(roleName, other.roleName)
				;
	}
	
}
