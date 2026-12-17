package dz.ba.portail.model;



import java.io.Serializable;
import java.time.LocalDate;

import javax.persistence.*;
//import javax.validation.constraints.Email;

import org.hibernate.annotations.GenericGenerator;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Collection;
//import java.util.Date;
import java.util.HashSet;
//import java.util.List;
import java.util.Objects;
import java.util.Set;


/**
 * The persistent class for the USERS database table.
 * 
 */
@Entity
@Table(name="USERS")
//@NamedQuery(name="User.findAll", query="SELECT u FROM User u")
public class User implements Serializable , UserDetails{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	@Column(name="idusers")
	private Long idUser;

	/*
	 * @Temporal(TemporalType.DATE)
	 * 
	 * @Column(name="DATE_CREATION_USER") private Date dateCreationUser;
	 */

	/*
	 * @Column(name="EMAIL_USER") private String emailUser;
	 * 
	 * @Column(name="ETAT_USER") private String etatUser;
	 * 
	 * private String organisme;
	 */
	@Column(name="userpass")
	private String password;

	@Column(name="userrole")
	/*
	 * @OneToMany(mappedBy ="user",orphanRemoval = true,cascade =
	 * CascadeType.ALL,fetch = FetchType.EAGER )
	 */
	@ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "user_roles", 
            joinColumns = { @JoinColumn(name = "fk_user") }, 
            inverseJoinColumns = { @JoinColumn(name = "fk_roles") })
	private Set<Roles> roleUser = new HashSet<Roles>();

	private String username;
	
	private String userupload;
	
	private String createdBy;
	private LocalDate dateCreation;
	@Enumerated(EnumType.STRING)
	private Status status;
	
	
	@JoinColumn(name = "id_direction", referencedColumnName = "iddirection")
    @ManyToOne(optional = true)  // changed to true 8/12/21
	private Direction idDirection;
	
	@JoinColumn(name = "code_organisme", referencedColumnName = "code_Num")
    @ManyToOne(optional = false)  // changed to true 8/12/21
	private Organisme organisme;

	private String email;
	
	@ManyToMany(cascade = {
		    CascadeType.PERSIST,
		    CascadeType.MERGE,CascadeType.DETACH,CascadeType.REFRESH
		})
    @JoinTable(name = "user_files", 
            joinColumns = { @JoinColumn(name = "fk_user") }, 
            inverseJoinColumns = { @JoinColumn(name = "fk_files") })
	private Set<Files> setFiles = new HashSet<Files>();
	
	 @ManyToMany(mappedBy = "setUsers")
	 private Set<Mail_Bean> setEmail=new HashSet<Mail_Bean>();
	
	public Set<Mail_Bean> getSetEmail() {
		return setEmail;
	}

	public void setSetEmail(Set<Mail_Bean> setEmail) {
		this.setEmail = setEmail;
	}

	private String email1;
	
	

	public User() {
	}

	public void addRoles(Roles roles) {
		this.roleUser.add(roles);
		roles.getUser().add(this);
	}
	
	public void removeRoles(Roles roles) {
		this.roleUser.remove(roles);
		roles.getUser().remove(this);
	}
	
	public void addFiles(Files files) {
		this.setFiles.add(files);
		files.getSetUser().add(this);
	}
	
	public void removeFiles(Files files) {
		this.setFiles.remove(files);
		files.getSetUser().remove(this);
	}
	
	public Long getIdUser() {
		return this.idUser;
	}

	public void setIdUser(Long idUser) {
		this.idUser = idUser;
	}

	

	

	public String getPassword() {
		return this.password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	

	public String getUsername() {
		return this.username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getUserupload() {
		return userupload;
	}

	public void setUserupload(String userupload) {
		this.userupload = userupload;
	}


	public User(String password, Set<Roles> roleUser, String username, String userupload) {
		super();
		this.password = password;
		this.roleUser = roleUser;
		this.username = username;
		this.userupload = userupload;
	}


	public User(Long idUser, String password, Set<Roles> roleUser, String username, String userupload) {
		super();
		this.idUser = idUser;
		this.password = password;
		this.roleUser = roleUser;
		this.username = username;
		this.userupload = userupload;
	}


	public String getCreatedBy() {
		return createdBy;
	}


	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}


	public LocalDate getDateCreation() {
		return dateCreation;
	}


	public void setDateCreation(LocalDate dateCreation) {
		this.dateCreation = dateCreation;
	}


	

	public Set<Roles> getRoleUser() {
		return roleUser;
	}


	public void setRoleUser(Set<Roles> roleUser) {
		this.roleUser = roleUser;
	}


	

	public Direction getIdDirection() {
		return idDirection;
	}


	public void setIdDirection(Direction idDirection) {
		this.idDirection = idDirection;
	}


	@Override
	public int hashCode() {
		return Objects.hash(username);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		User other = (User) obj;
		System.err.println("other: "+other.username);
		System.err.println("user: "+username);
		return Objects.equals(username, other.username);
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isAccountNonExpired() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public boolean isEnabled() {
		// TODO Auto-generated method stub
		return true;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}


	

	public Set<Files> getSetFiles() {
		return setFiles;
	}

	public void setSetFiles(Set<Files> setFiles) {
		this.setFiles = setFiles;
	}

	public String getEmail1() {
		return email1;
	}

	public void setEmail1(String email1) {
		this.email1 = email1;
	}

	public User(String password, Set<Roles> roleUser, String username, String userupload, String createdBy,
			LocalDate dateCreation, Status status, Direction idDirection, String email, Set<Files> setFiles,
			String email1) {
		super();
		this.password = password;
		this.roleUser = roleUser;
		this.username = username;
		this.userupload = userupload;
		this.createdBy = createdBy;
		this.dateCreation = dateCreation;
		this.status = status;
		this.idDirection = idDirection;
		this.email = email;
		this.setFiles = setFiles;
		this.email1 = email1;
	}

	public Organisme getOrganisme() {
		return organisme;
	}

	public void setOrganisme(Organisme organisme) {
		this.organisme = organisme;
	}

	public User(String username) {
		super();
		this.username = username;
	}

	

	

	


	


	


	

}