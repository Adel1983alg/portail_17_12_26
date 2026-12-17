package dz.ba.portail.repo;

public interface IEntiteTransaction {
	Integer getTypeEntite();
    String getNin();
    String getNif();
    String getNom();
    String getPrenom();
    String getRaisonSociale();
    String getCodeNationalite();
    String getCodePaysResidence();
}
