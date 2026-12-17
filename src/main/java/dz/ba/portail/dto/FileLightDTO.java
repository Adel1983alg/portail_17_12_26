package dz.ba.portail.dto;

public class FileLightDTO {
    private String codeFile;
    private String filesname;
    private String calendarType;
    private String libNatureDocument;
    private String codeNatureDocument;
    private String descriptionNatureDocument;

    public FileLightDTO(String codeFile, String filesname, String calendarType,
                        String libNatureDocument, String codeNatureDocument,
                        String descriptionNatureDocument) {
        this.codeFile = codeFile;
        this.filesname = filesname;
        this.calendarType = calendarType;
        this.libNatureDocument = libNatureDocument;
        this.codeNatureDocument = codeNatureDocument;
        this.descriptionNatureDocument = descriptionNatureDocument;
    }

	public String getCodeFile() {
		return codeFile;
	}

	public void setCodeFile(String codeFile) {
		this.codeFile = codeFile;
	}

	public String getFilesname() {
		return filesname;
	}

	public void setFilesname(String filesname) {
		this.filesname = filesname;
	}

	public String getCalendarType() {
		return calendarType;
	}

	public void setCalendarType(String calendarType) {
		this.calendarType = calendarType;
	}

	public String getLibNatureDocument() {
		return libNatureDocument;
	}

	public void setLibNatureDocument(String libNatureDocument) {
		this.libNatureDocument = libNatureDocument;
	}

	public String getCodeNatureDocument() {
		return codeNatureDocument;
	}

	public void setCodeNatureDocument(String codeNatureDocument) {
		this.codeNatureDocument = codeNatureDocument;
	}

	public String getDescriptionNatureDocument() {
		return descriptionNatureDocument;
	}

	public void setDescriptionNatureDocument(String descriptionNatureDocument) {
		this.descriptionNatureDocument = descriptionNatureDocument;
	}
}
