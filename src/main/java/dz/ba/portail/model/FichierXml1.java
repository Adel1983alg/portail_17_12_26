//
// Ce fichier a �t� g�n�r� par l'impl�mentation de r�f�rence JavaTM Architecture for XML Binding (JAXB), v2.2.8-b130911.1802 
// Voir <a href="http://java.sun.com/xml/jaxb">http://java.sun.com/xml/jaxb</a> 
// Toute modification apport�e � ce fichier sera perdue lors de la recompilation du sch�ma source. 
// G�n�r� le : 2020.08.25 � 11:18:13 PM WAT 
//


package dz.ba.portail.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

import org.hibernate.annotations.GenericGenerator;



//@Entity
//@Table(name="fichierxml")
@XmlAccessorType(XmlAccessType.FIELD)
/*
 * @XmlType(name = "", propOrder = { "transfert" })
 */
@XmlRootElement(name = "fichier_xml")
public class FichierXml1 implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 5343810752861752763L;

	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 * 
	 * @Column(name="fichierXmlId") private Long fichierXmlId;
	 */
	
	//@OneToMany(mappedBy = "fichierXmlpoJo",cascade = CascadeType.ALL,orphanRemoval = true)
	/*
	 * @EmbeddedId
	 * 
	 * @XmlElement(required = true)
	 * 
	 * @OrderColumn
	 */
    protected List<Transfert> transfert=new ArrayList<Transfert>();

   
    public List<Transfert> getTransfert() {
		/*
		 * if (transfert == null) { transfert = new ArrayList<Transfert>(); }
		 */
        return this.transfert;
    }


	


	public void setTransfert(List<Transfert> transfert) {
		this.transfert = transfert;
	}


	


	public FichierXml1() {
		super();
		// TODO Auto-generated constructor stub
	}





	public FichierXml1(List<Transfert> transfert) {
		super();
		this.transfert = transfert;
	}


	

}
    

      
        

        

       // }

    //}

//}
