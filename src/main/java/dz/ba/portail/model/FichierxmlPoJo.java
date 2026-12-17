package dz.ba.portail.model;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

/*@Entity
@Table(name="fichierXml")*/
public class FichierxmlPoJo implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1800312910034936880L;

	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 * 
	 * @Column(name="fichierXmlId")
	 */
	private Long fichierXmlId;
	
	//@OneToMany(mappedBy = "fichierXmlpoJo",cascade = CascadeType.ALL,orphanRemoval = true)
	private List<Transfert> transfert;

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("FichierxmlPoJo [fichierXmlId=");
		builder.append(fichierXmlId);
		builder.append(", transfert=");
		builder.append(transfert);
		builder.append("]");
		return builder.toString();
	}

	public FichierxmlPoJo(List<Transfert> transfert) {
		super();
		
		this.transfert = transfert;
	}

	public FichierxmlPoJo() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Long getFichierXmlId() {
		return fichierXmlId;
	}

	public void setFichierXmlId(Long fichierXmlId) {
		this.fichierXmlId = fichierXmlId;
	}

	public List<Transfert> getTransfert() {
		return transfert;
	}

	public void setTransfert(List<Transfert> transfert) {
		this.transfert = transfert;
	}
	
	
}
