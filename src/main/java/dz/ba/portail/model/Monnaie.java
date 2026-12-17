package dz.ba.portail.model;

import java.io.Serializable;
import java.util.Collection;

import javax.persistence.*;


/**
 * The persistent class for the monnaie database table.
 * 
 */
@Entity

public class Monnaie implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	private String code;

	private String designation;
	
	@OneToMany(cascade = CascadeType.ALL, mappedBy = "monnaie")
    private Collection<TransactionBanque> transactionCollection;

	public Monnaie() {
	}

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDesignation() {
		return this.designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public Collection<TransactionBanque> getTransactionCollection() {
		return transactionCollection;
	}

	public void setTransactionCollection(Collection<TransactionBanque> transactionCollection) {
		this.transactionCollection = transactionCollection;
	}

	public Monnaie(String code, String designation) {
		super();
		this.code = code;
		this.designation = designation;
	}

}