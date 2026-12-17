package dz.ba.portail.util;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.primefaces.model.file.UploadedFile;

import dz.ba.portail.model.Beneficiaire;
import dz.ba.portail.model.Declaration;

public class BeneficiaireMatchResult {

	private Beneficiaire xmlBeneficiaire;
    private List<Beneficiaire> dbMatches;
    private List<String> reasons;
    
    private Beneficiaire selectedMatchB; // allows UI selection  removed 12/5/25
    private String matchSummary; // auto-selected or needs confirmation
    private Integer selectedMatchIndex; // Index of user choice (nullable)
    private Long selectedMatchId;
    private boolean newBeneficiaire = false;
    private boolean userConfirmedNew = false;
    
 //  Nouveau champ : est-ce qu’il y a mismatch Déclaration ?
    private boolean declarationMismatch = false;

    //  Optionnel : la Déclaration DB trouvée
    private Declaration declarationDB; 
    //private UploadedFile justificatif; // PrimeFaces UploadedFile (for per-benef upload)
    
    private String justificatifRenamed; // le nom de fichier final après upload
    private Long justificatifUploadId;  // l’ID TableUpload
    private String justificatifOriginalName;

   

    public BeneficiaireMatchResult(Beneficiaire xmlBeneficiaire, List<Beneficiaire> dbMatches) {
        this.xmlBeneficiaire = xmlBeneficiaire;
        this.dbMatches = dbMatches;
        this.reasons = dbMatches.stream()
                .map(db -> BeneficiaireMatcher.explainMatchReason(xmlBeneficiaire, db))
                .collect(Collectors.toList());
        
        if (dbMatches != null && dbMatches.size() == 1) {
            System.err.println("db match not null or size is 1");
        	this.selectedMatchB = dbMatches.get(0); // auto-select
            this.matchSummary = "Sélection automatique : un seul résultat trouvé.";
            this.selectedMatchId = dbMatches.get(0).getIdBenef(); // auto-select using ID
        } else if (dbMatches != null && dbMatches.size() > 1) {
        	System.err.println("db match not null or size > 1");
        	this.matchSummary = "Plusieurs correspondances trouvées — veuillez choisir";
        } else {
        	System.err.println("no match");
        	this.matchSummary = "Aucun bénéficiaire correspondant trouvé.";
        	this.newBeneficiaire=true;
        }
    }
    
    public boolean isAutoSelected() {
        return dbMatches.size() == 1;
    }

    public Beneficiaire getSelectedMatch() {
        System.err.println("inside get selected, auto select: "+isAutoSelected());
    	if (isAutoSelected()) {
            System.err.println("inside auto selec");
    		return dbMatches.get(0);
        } else if (selectedMatchIndex != null && selectedMatchIndex >= 0 && selectedMatchIndex < dbMatches.size()) {
            System.err.println("inside >");
        	return dbMatches.get(selectedMatchIndex);
        }
        return null;
    }

    public boolean isSelectionRequired() {
        return dbMatches.size() > 1;
    }

    public boolean isMatchSelected() {
        return getSelectedMatch() != null;
    }

	public Beneficiaire getXmlBeneficiaire() {
		return xmlBeneficiaire;
	}

	public void setXmlBeneficiaire(Beneficiaire xmlBeneficiaire) {
		this.xmlBeneficiaire = xmlBeneficiaire;
	}

	public List<Beneficiaire> getDbMatches() {
		return dbMatches;
	}

	public void setDbMatches(List<Beneficiaire> dbMatches) {
		this.dbMatches = dbMatches;
	}

	public List<String> getReasons() {
		return reasons;
	}

	public void setReasons(List<String> reasons) {
		this.reasons = reasons;
	}

	/*
	 * public Beneficiaire getSelectedMatch() { return selectedMatch; }
	 * 
	 * public void setSelectedMatch(Beneficiaire selectedMatch) {
	 * System.out.println("Setting selectedMatch: " + selectedMatch);
	 * this.selectedMatch = selectedMatch; //this.selectedMatch = selectedMatch; }
	 */

	public String getMatchSummary() {
		return matchSummary;
	}

	public void setMatchSummary(String matchSummary) {
		this.matchSummary = matchSummary;
	}

	public Integer getSelectedMatchIndex() {
		return selectedMatchIndex;
	}

	public void setSelectedMatchIndex(Integer selectedMatchIndex) {
		this.selectedMatchIndex = selectedMatchIndex;
	}

	public Beneficiaire getSelectedMatchB() {
		return selectedMatchB;
		/*
		 * if (selectedMatchId == null || dbMatches == null) {
		 * System.err.println("get match B selcted id or db match null"); return null; }
		 * 
		 * // Find the matching beneficiary by ID for (Beneficiaire match : dbMatches) {
		 * if (match.getIdBenef().equals(selectedMatchId)) { return match; } } return
		 * null;
		 */
	}

	public void setSelectedMatchB(Beneficiaire selectedMatchB) {
		System.out.println("Setting selectedMatchB: " + selectedMatchB);
		this.selectedMatchB = selectedMatchB;
	}

	public Long getSelectedMatchId() {
		return selectedMatchId;
	}

	public void setSelectedMatchId(Long selectedMatchId) {
		System.err.println("setSelectedMatchId: " + selectedMatchId);
		this.selectedMatchId = selectedMatchId;
	}

	public boolean isNewBeneficiaire() {
		return newBeneficiaire;
	}

	public void setNewBeneficiaire(boolean newBeneficiaire) {
		this.newBeneficiaire = newBeneficiaire;
	}

	public boolean isUserConfirmedNew() {
		return userConfirmedNew;
	}

	public void setUserConfirmedNew(boolean userConfirmedNew) {
		this.userConfirmedNew = userConfirmedNew;
	}

	public boolean isDeclarationMismatch() {
		return declarationMismatch;
	}

	public void setDeclarationMismatch(boolean declarationMismatch) {
		this.declarationMismatch = declarationMismatch;
	}

	public Declaration getDeclarationDB() {
		return declarationDB;
	}

	public void setDeclarationDB(Declaration declarationDB) {
		this.declarationDB = declarationDB;
	}


	public String getJustificatifRenamed() {
		return justificatifRenamed;
	}

	public void setJustificatifRenamed(String justificatifRenamed) {
		this.justificatifRenamed = justificatifRenamed;
	}

	public Long getJustificatifUploadId() {
		return justificatifUploadId;
	}

	public void setJustificatifUploadId(Long justificatifUploadId) {
		this.justificatifUploadId = justificatifUploadId;
	}

	public String getJustificatifOriginalName() {
		return justificatifOriginalName;
	}

	public void setJustificatifOriginalName(String justificatifOriginalName) {
		this.justificatifOriginalName = justificatifOriginalName;
	}
}
