package dz.ba.portail.service;

import dz.ba.portail.model.DeclarationResponse;

public class DeclarationResponseWrapper {

	private DeclarationResponse response;
    private String errorMessage;
	public DeclarationResponse getResponse() {
		return response;
	}
	public void setResponse(DeclarationResponse response) {
		this.response = response;
	}
	public String getErrorMessage() {
		return errorMessage;
	}
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}
}
