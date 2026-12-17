package dz.ba.portail.model;

import java.io.Serializable;
import javax.persistence.*;


/**
 * The persistent class for the bank database table.
 * 
 */
@Entity
//@NamedQuery(name="Bank.findAll", query="SELECT b FROM Bank b")
public class Bank implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="code_num_bank")
	private String codeNumBank;

	@Column(name="ABREVIATION_BANK")
	private String abreviation_bank;

	@Column(name="ancien_code_num_bank")
	private String ancienCodeNumBank;

	@Column(name="designation_bank")
	private String designation_bank;

	public Bank() {
	}

	public String getCodeNumBank() {
		return this.codeNumBank;
	}

	public void setCodeNumBank(String codeNumBank) {
		this.codeNumBank = codeNumBank;
	}

	public String getAbreviation_bank() {
		return this.abreviation_bank;
	}

	public void setAbreviation_bank(String abreviation_bank) {
		this.abreviation_bank = abreviation_bank;
	}

	public String getAncienCodeNumBank() {
		return this.ancienCodeNumBank;
	}

	public void setAncienCodeNumBank(String ancienCodeNumBank) {
		this.ancienCodeNumBank = ancienCodeNumBank;
	}

	public String getDesignation_bank() {
		return this.designation_bank;
	}

	public void setDesignation_bank(String designation_bank) {
		this.designation_bank = designation_bank;
	}

}