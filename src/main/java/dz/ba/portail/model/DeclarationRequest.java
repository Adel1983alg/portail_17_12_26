package dz.ba.portail.model;

import org.springframework.stereotype.Component;

//@Component
public class DeclarationRequest {

	private String filePath;
    private String declarationType;
	public String getFilePath() {
		return filePath;
	}
	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}
	public String getDeclarationType() {
		return declarationType;
	}
	public void setDeclarationType(String declarationType) {
		this.declarationType = declarationType;
	}
}
