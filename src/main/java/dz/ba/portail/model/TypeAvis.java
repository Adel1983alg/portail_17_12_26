package dz.ba.portail.model;

public enum TypeAvis {
       BUGS ("Constat de bugs"),
       COMMENT ("Commentaires"),
       IMPROVED ("suggestions")
       
       
;
    
    private String label;

	TypeAvis(String label) {
	// TODO Auto-generated constructor stub
	this.label=label;
    }

	public String getLabel() {
		return label;
	}
}
