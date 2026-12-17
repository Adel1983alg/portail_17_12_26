package dz.ba.portail.model;

import java.util.List;

public class ApiResponse {
    private String status;       // "SUCCESS" or "ERROR"
    private String message;      // Optional message
    private List<String> failedIds; // Optional list of beneficiaries that failed
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public List<String> getFailedIds() {
		return failedIds;
	}
	public void setFailedIds(List<String> failedIds) {
		this.failedIds = failedIds;
	}

    // getters + setters
}

