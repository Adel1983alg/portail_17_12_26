package dz.ba.portail.model;

import java.io.Serializable;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class FormuleError implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -6655377036996731997L;
	
	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 */
	private Long formuleIdError;
	private int formuleOrder;
	
	
	
	//@OneToMany(mappedBy = "formuleError",cascade = CascadeType.ALL,orphanRemoval =true,fetch = FetchType.LAZY)
	List<ErrorList> errorListF;

	/*
	 * @ManyToOne //(optional = false)
	 * 
	 * @JoinColumn(name = "bordereauIdError")
	 */
	private BordereauError bordereauError;
	
	private int errorListFcount;
	
	private String formuleInfo;
	
	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	public Long getFormuleIdError() {
		return formuleIdError;
	}

	public void setFormuleIdError(Long formuleIdError) {
		this.formuleIdError = formuleIdError;
	}

	public int getFormuleOrder() {
		return formuleOrder;
	}

	public void setFormuleOrder(int formuleOrder) {
		this.formuleOrder = formuleOrder;
	}

	@OneToMany(mappedBy = "formuleError",cascade = CascadeType.ALL,orphanRemoval =true,fetch = FetchType.LAZY)
	public List<ErrorList> getErrorListF() {
		return errorListF;
	}

	public void setErrorListF(List<ErrorList> errorListF) {
		this.errorListF = errorListF;
	}

	public FormuleError() {
		super();
		// TODO Auto-generated constructor stub
	}

	public FormuleError(int formuleOrder, List<ErrorList> errorListF) {
		super();
		this.formuleOrder = formuleOrder;
		this.errorListF = errorListF;
	}

	@ManyToOne //(optional = false)
	@JoinColumn(name = "bordereauIdError")
	public BordereauError getBordereauError() {
		return bordereauError;
	}

	public void setBordereauError(BordereauError bordereauError) {
		this.bordereauError = bordereauError;
	}

	public FormuleError(int formuleOrder, List<ErrorList> errorListF, BordereauError bordereauError) {
		super();
		this.formuleOrder = formuleOrder;
		this.errorListF = errorListF;
		this.bordereauError = bordereauError;
	}

	public int getErrorListFcount() {
		return errorListFcount;
	}

	public void setErrorListFcount(int errorListFcount) {
		this.errorListFcount = errorListFcount;
	}

	public String getFormuleInfo() {
		return formuleInfo;
	}

	public void setFormuleInfo(String formuleInfo) {
		this.formuleInfo = formuleInfo;
	}

	public FormuleError(int formuleOrder, List<ErrorList> errorListF, BordereauError bordereauError,
			int errorListFcount, String formuleInfo) {
		super();
		this.formuleOrder = formuleOrder;
		this.errorListF = errorListF;
		this.bordereauError = bordereauError;
		this.errorListFcount = errorListFcount;
		this.formuleInfo = formuleInfo;
	}
	

}
