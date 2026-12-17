package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CATEGORIE_CLIENT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategorieClient implements Serializable{
    
    /**
	 * 
	 */
	private static final long serialVersionUID = 4761271526159012037L;

	@Id
    @Column(name = "code", length = 2)
    private String code;
    
    @Column(name = "libelle", nullable = false, length = 50)
    private String libelle;
    
    @Column(name = "description", length = 255)
    private String description;
    
    @Column(name = "actif")
    private Boolean actif = true;
}
