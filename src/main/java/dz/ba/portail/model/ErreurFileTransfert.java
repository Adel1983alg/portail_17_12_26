package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class ErreurFileTransfert implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 5627324819228954097L;

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private int fileListErrorId;
	
	private int transfertOrder;
	
	private int bordereauOrder;
	
	private int formuleOrder;
	
	private String fieldName;
	
	private String errorFound;
	
	//private LocalDate bordereauDate;
	private String bordereauDate;	
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "fileID")
	private ErreurFile erreurFile;
	
	private String directionORD;
	private String directionDEST;

	public int getFileListErrorId() {
		return fileListErrorId;
	}

	public void setFileListErrorId(int fileListErrorId) {
		this.fileListErrorId = fileListErrorId;
	}

	public int getTransfertOrder() {
		return transfertOrder;
	}

	public void setTransfertOrder(int transfertOrder) {
		this.transfertOrder = transfertOrder;
	}

	public int getBordereauOrder() {
		return bordereauOrder;
	}

	public void setBordereauOrder(int bordereauOrder) {
		this.bordereauOrder = bordereauOrder;
	}

	public int getFormuleOrder() {
		return formuleOrder;
	}

	public void setFormuleOrder(int formuleOrder) {
		this.formuleOrder = formuleOrder;
	}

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

	
	public ErreurFile getErreurFile() {
		return erreurFile;
	}

	public void setErreurFile(ErreurFile erreurFile) {
		this.erreurFile = erreurFile;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ErreurFileTransfert [fileListErrorId=");
		builder.append(fileListErrorId);
		builder.append(", transfertOrder=");
		builder.append(transfertOrder);
		builder.append(", bordereauOrder=");
		builder.append(bordereauOrder);
		builder.append(", formuleOrder=");
		builder.append(formuleOrder);
		builder.append(", fieldName=");
		builder.append(fieldName);
		builder.append(", errorFound=");
		builder.append(errorFound);
		builder.append(", bordereauDate=");
		builder.append(bordereauDate);
		builder.append(", erreurFile=");
		builder.append(erreurFile);
		builder.append("]");
		return builder.toString();
	}

	public ErreurFileTransfert(int transfertOrder, int bordereauOrder, int formuleOrder, String fieldName,
			String errorFound, String bordereauDate, ErreurFile erreurFile) {
		super();
		this.transfertOrder = transfertOrder;
		this.bordereauOrder = bordereauOrder;
		this.formuleOrder = formuleOrder;
		this.fieldName = fieldName;
		this.errorFound = errorFound;
		this.bordereauDate = bordereauDate;
		this.erreurFile = erreurFile;
	}

	
	

	public ErreurFileTransfert(int transfertOrder, int bordereauOrder, int formuleOrder, String fieldName,
			String errorFound, String bordereauDate, ErreurFile erreurFile, String directionORD, String directionDEST) {
		super();
		this.transfertOrder = transfertOrder;
		this.bordereauOrder = bordereauOrder;
		this.formuleOrder = formuleOrder;
		this.fieldName = fieldName;
		this.errorFound = errorFound;
		this.bordereauDate = bordereauDate;
		this.erreurFile = erreurFile;
		this.directionORD = directionORD;
		this.directionDEST = directionDEST;
	}

	public ErreurFileTransfert() {
		super();
		// TODO Auto-generated constructor stub
	}

	

	public void setBordereauDate(String bordereauDate) {
		this.bordereauDate = bordereauDate;
	}

	public String getDirectionORD() {
		return directionORD;
	}

	public void setDirectionORD(String directionORD) {
		this.directionORD = directionORD;
	}

	public String getDirectionDEST() {
		return directionDEST;
	}

	public void setDirectionDEST(String directionDEST) {
		this.directionDEST = directionDEST;
	}

	public String getBordereauDate() {
		return bordereauDate;
	}
	
	
}
