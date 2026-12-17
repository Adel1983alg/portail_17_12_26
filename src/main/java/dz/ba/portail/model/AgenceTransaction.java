package dz.ba.portail.model;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Entity
//@Table(name = "agence_transaction")
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class AgenceTransaction {
    
	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy = GenerationType.IDENTITY)
	 * 
	 * @Column(name = "id") private Long id;
	 */
    
    
    
    //@Id
    //@Column(name = "code_agence", nullable = false, length = 10)
	@XmlAttribute(name = "CodeAgence")
    private String codeAgence;
    
   // @Column(name = "nom_agence", nullable = false, length = 100)
	@XmlAttribute(name = "NomAgence")
    private String nomAgence;
    
   // @ManyToOne//(fetch = FetchType.LAZY)
   // @JoinColumn(name = "declaration_id", nullable = false)
   // private TransactionDeclaration declaration;
    
   // @OneToMany(mappedBy = "agence", cascade = CascadeType.ALL, orphanRemoval = true)
   // private List<TransactionInfo> transactions = new ArrayList<>();
    
 // List of transactions for this agency
    // Maps to XML: <TransactionInfo> (multiple)
    @XmlElement(name = "TransactionInfo")
    private List<TransactionInfo> transactions = new ArrayList<>();

	public String getCodeAgence() {
		return codeAgence;
	}

	public void setCodeAgence(String codeAgence) {
		this.codeAgence = codeAgence;
	}

	public String getNomAgence() {
		return nomAgence;
	}

	public void setNomAgence(String nomAgence) {
		this.nomAgence = nomAgence;
	}

	public List<TransactionInfo> getTransactions() {
		return transactions;
	}

	public void setTransactions(List<TransactionInfo> transactions) {
		this.transactions = transactions;
	}
    

}