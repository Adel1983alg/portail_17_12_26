package dz.ba.portail.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.hibernate.annotations.GenericGenerator;

//@Embeddable
//@Table(name="transfert")
@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @XmlType(name = "", propOrder = { "bordereau", "formules" })
 */
public class Transfert implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1915759948405019759L;

	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 * 
	 * @Column(name="transfertId") private Long transfertId;
	 */
	//@EmbeddedId
	@XmlElement(required = true)
	private Bordereau bordereauPoJo;
	
	/*
	 * @OneToMany(mappedBy = "transfert",cascade = CascadeType.ALL,orphanRemoval =
	 * true)
	 * 
	 * @OrderColumn
	 */
	@XmlElement(required = true)
	private List<Formules> formulePojo=new ArrayList<Formules>();
	
	
	/*
	 * @ManyToOne private FichierXml fichierXmlpoJo;
	 */



	public Bordereau getBordereauPoJo() {
		return bordereauPoJo;
	}

	public void setBordereauPoJo(Bordereau bordereauPoJo) {
		this.bordereauPoJo = bordereauPoJo;
	}

	public List<Formules> getFormulePojo() {
		return formulePojo;
	}

	public void setFormulePojo(List<Formules> formulePojo) {
		this.formulePojo = formulePojo;
	}

	
	
	
	
}
