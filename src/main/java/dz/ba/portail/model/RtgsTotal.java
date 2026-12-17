package dz.ba.portail.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

//import org.hibernate.annotations.GenericGenerator;
//import org.hibernate.annotations.Parameter;

@Entity
@Table(name = "RTGS_TOTAL")
public class RtgsTotal implements Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -4863641177522167374L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	/*
	 * @GeneratedValue(strategy = GenerationType.AUTO, generator = "rtgs_seq")
	 * 
	 * @GenericGenerator( name = "rtgs_seq", strategy = "native", parameters = {
	 * 
	 * @Parameter(name = "sequence_name", value = "RtgsTotal_SEQ") } )
	 */
	    private Long id;

	    private LocalDate dateDeclaration;
	    private LocalDateTime dateTimeDeclaration;
	    private LocalDateTime processedAt;
	    private BigDecimal totalAmount;
	    private String bankCode;
	    
	    private String description;

	    private String processed;
	    
	    private String relatedDeclarationIds;
	    private String status;
	    private LocalDate dateDeclarationReal;
	    //@Column(name = "date_real_flag")
	    private String dateRealFlag;
	    
	    public boolean isProcessed() {
	        return "o".equalsIgnoreCase(processed);
	    }

	    public void markAsProcessed() {
	        this.processed = "o";
	    }
	    
		public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public LocalDate getDateDeclaration() {
			return dateDeclaration;
		}
		public void setDateDeclaration(LocalDate dateDeclaration) {
			this.dateDeclaration = dateDeclaration;
		}
		public LocalDateTime getDateTimeDeclaration() {
			return dateTimeDeclaration;
		}
		public void setDateTimeDeclaration(LocalDateTime dateTimeDeclaration) {
			this.dateTimeDeclaration = dateTimeDeclaration;
		}
		public LocalDateTime getProcessedAt() {
			return processedAt;
		}
		public void setProcessedAt(LocalDateTime processedAt) {
			this.processedAt = processedAt;
		}
		public BigDecimal getTotalAmount() {
			return totalAmount;
		}
		public void setTotalAmount(BigDecimal totalAmount) {
			this.totalAmount = totalAmount;
		}
		public String getBankCode() {
			return bankCode;
		}
		public void setBankCode(String bankCode) {
			this.bankCode = bankCode;
		}
		public String getDescription() {
			return description;
		}
		public void setDescription(String description) {
			this.description = description;
		}
		public String getProcessed() {
			return processed;
		}
		public void setProcessed(String processed) {
			this.processed = processed;
		}

		public String getRelatedDeclarationIds() {
			return relatedDeclarationIds;
		}

		public void setRelatedDeclarationIds(String relatedDeclarationIds) {
			this.relatedDeclarationIds = relatedDeclarationIds;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public LocalDate getDateDeclarationReal() {
			return dateDeclarationReal;
		}

		public void setDateDeclarationReal(LocalDate dateDeclarationReal) {
			this.dateDeclarationReal = dateDeclarationReal;
		}

		public String getDateRealFlag() {
			return dateRealFlag;
		}

		public void setDateRealFlag(String dateRealFlag) {
			this.dateRealFlag = dateRealFlag;
		}
		
	    
	    
	}

