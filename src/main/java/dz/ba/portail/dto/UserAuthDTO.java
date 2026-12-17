package dz.ba.portail.dto;


import java.util.HashSet;
import java.util.Set;

public class UserAuthDTO {
    private Long idUser;
    private String username;
    private String password;
    private String email;    // "n" ou "o"
    private String status;
    private String organismeAbbreviation;
    private Set<String> roles = new HashSet<>();

    // constructeur + getters + setters
    public UserAuthDTO(Long idUser, String username, 
                       String password, String email, String status) {
        this.idUser   = idUser;
        this.username = username;
        this.password = password;
        this.email    = email;
        this.status   = status;
    }
    
    public UserAuthDTO(Long idUser, String username, String password, String email, String status, String organismeAbbreviation) {
		this.idUser = idUser;
		this.username = username;
		this.password = password;
		this.email = email;
		this.status = status;
		this.organismeAbbreviation = organismeAbbreviation;
	}

	public Long getIdUser() {
		return idUser;
	}

	public void setIdUser(Long idUser) {
		this.idUser = idUser;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Set<String> getRoles() {
		return roles;
	}

	public void setRoles(Set<String> roles) {
		this.roles = roles;
	}

	public String getOrganismeAbbreviation() {
		return organismeAbbreviation;
	}

	public void setOrganismeAbbreviation(String organismeAbbreviation) {
		this.organismeAbbreviation = organismeAbbreviation;
	}
    
}