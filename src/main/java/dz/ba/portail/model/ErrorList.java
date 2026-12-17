package dz.ba.portail.model;

import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class ErrorList implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -7963924082349759022L;

	/*
	 * @Id
	 * 
	 * @GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	 * 
	 * @GenericGenerator(name = "native", strategy = "native")
	 */
	private int fileIdEr;
	
    private String fieldName;
	
	private String errorFound;

	/*
	 * @ManyToOne //(optional = false)
	 * 
	 * @JoinColumn(name = "bordereauIdError")
	 */
	private BordereauError bordereauError;
	
	/*
	 * @ManyToOne //(optional = false)
	 * 
	 * @JoinColumn(name = "formuleIdError")
	 */
	private FormuleError formuleError;

	public String getFieldName() {
		return fieldName;
	}

	public void setFieldName(String fieldName) {
		this.fieldName = fieldName;
	}

	public String getErrorFound() {
		return errorFound;
	}

	public void setErrorFound(String errorFound) {
		this.errorFound = errorFound;
	}

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	public int getFileIdEr() {
		return fileIdEr;
	}

	public void setFileIdEr(int fileIdEr) {
		this.fileIdEr = fileIdEr;
	}

	public ErrorList() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ErrorList(String fieldName, String errorFound) {
		super();
		this.fieldName = fieldName;
		this.errorFound = errorFound;
	}

	

	public ErrorList(String fieldName, String errorFound, BordereauError bordereauError, FormuleError formuleError) {
		super();
		this.fieldName = fieldName;
		this.errorFound = errorFound;
		this.bordereauError = bordereauError;
		this.formuleError = formuleError;
	}

	@ManyToOne //(optional = false)
	@JoinColumn(name = "bordereauIdError")
	public BordereauError getBordereauError() {
		return bordereauError;
	}

	public void setBordereauError(BordereauError bordereauError) {
		this.bordereauError = bordereauError;
	}

	@ManyToOne //(optional = false)
	@JoinColumn(name = "formuleIdError")
	public FormuleError getFormuleError() {
		return formuleError;
	}

	public void setFormuleError(FormuleError formuleError) {
		this.formuleError = formuleError;
	}
	
	
}
