package dz.ba.portail.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class ErreurFile implements Serializable{

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1571970571105962782L;

	@Id
	@GeneratedValue(strategy=GenerationType.AUTO,generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	private int fileID;
	
	private String fileName;
	
	private int FileUploadedOrder;
	
	private LocalDate dateSys;
	
	private LocalDateTime dateSysTime;
	
	@OneToMany(mappedBy = "erreurFile",cascade = CascadeType.ALL,orphanRemoval =true,fetch = FetchType.LAZY)
	private List<ErreurFileTransfert> errorFound;

	public int getFileID() {
		return fileID;
	}

	public void setFileID(int fileID) {
		this.fileID = fileID;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public int getFileUploadedOrder() {
		return FileUploadedOrder;
	}

	public void setFileUploadedOrder(int fileUploadedOrder) {
		FileUploadedOrder = fileUploadedOrder;
	}

	public LocalDate getDateSys() {
		return dateSys;
	}

	public void setDateSys(LocalDate dateSys) {
		this.dateSys = dateSys;
	}

	
	public LocalDateTime getDateSysTime() {
		return dateSysTime;
	}

	public void setDateSysTime(LocalDateTime dateSysTime) {
		this.dateSysTime = dateSysTime;
	}

	public ErreurFile() {
		super();
		// TODO Auto-generated constructor stub
	}

	public List<ErreurFileTransfert> getErrorFound() {
		return errorFound;
	}

	public void setErrorFound(List<ErreurFileTransfert> errorFound) {
		this.errorFound = errorFound;
	}

	public ErreurFile(String fileName, int fileUploadedOrder, LocalDate dateSys, LocalDateTime dateSysTime,
			List<ErreurFileTransfert> errorFound) {
		super();
		this.fileName = fileName;
		FileUploadedOrder = fileUploadedOrder;
		this.dateSys = dateSys;
		this.dateSysTime = dateSysTime;
		this.errorFound = errorFound;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ErreurFile [fileID=");
		builder.append(fileID);
		builder.append(", fileName=");
		builder.append(fileName);
		builder.append(", FileUploadedOrder=");
		builder.append(FileUploadedOrder);
		builder.append(", dateSys=");
		builder.append(dateSys);
		builder.append(", dateSysTime=");
		builder.append(dateSysTime);
		builder.append(", errorFound=");
		builder.append(errorFound);
		builder.append("]");
		return builder.toString();
	}

	
	
	
}
