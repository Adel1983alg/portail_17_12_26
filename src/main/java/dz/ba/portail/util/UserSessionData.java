package dz.ba.portail.util;

import java.io.Serializable;


/**
 * DTO de session — chargé une fois au login par UserSessionService.
 *
 * AJOUTS 15/04/26 :
 *  • idUser           : Long — nécessaire pour la requête COUNT user_downfile
 *  • nbrFileToDownUser: int  — nb fichiers téléchargeables affectés à l'utilisateur
 *                              (0 tant que la table USER_DOWNFILE n'existe pas)
 *  • nbrFileToDown    : int  — nb fichiers téléchargeables affectés à l'organisme
 *                              (logique prod existante, inchangée)
 */

public class UserSessionData implements Serializable {

	private String currentUser;
    private String image_small;
    private String image_large;
    private String id_organisme;
    private String code_organisme;
    private String org_abreviation;
    private String passDefault;
    private String userDirection;
    private String userDirectionId;
    private String emailUser;
    private int nbrFileToDown;
    private int nbrFileToDownUser;  // NOUVEAU  — par utilisateur
    private Long idUser;            // NOUVEAU — clé technique user
	public String getCurrentUser() {
		return currentUser;
	}
	public void setCurrentUser(String currentUser) {
		this.currentUser = currentUser;
	}
	public String getImage_small() {
		return image_small;
	}
	public void setImage_small(String image_small) {
		this.image_small = image_small;
	}
	public String getImage_large() {
		return image_large;
	}
	public void setImage_large(String image_large) {
		this.image_large = image_large;
	}
	public String getId_organisme() {
		return id_organisme;
	}
	public void setId_organisme(String id_organisme) {
		this.id_organisme = id_organisme;
	}
	public String getCode_organisme() {
		return code_organisme;
	}
	public void setCode_organisme(String code_organisme) {
		this.code_organisme = code_organisme;
	}
	public String getOrg_abreviation() {
		return org_abreviation;
	}
	public void setOrg_abreviation(String org_abreviation) {
		this.org_abreviation = org_abreviation;
	}
	public String getPassDefault() {
		return passDefault;
	}
	public void setPassDefault(String passDefault) {
		this.passDefault = passDefault;
	}
	public String getUserDirection() {
		return userDirection;
	}
	public void setUserDirection(String userDirection) {
		this.userDirection = userDirection;
	}
	public String getEmailUser() {
		return emailUser;
	}
	public void setEmailUser(String emailUser) {
		this.emailUser = emailUser;
	}
	public int getNbrFileToDown() {
		return nbrFileToDown;
	}
	public void setNbrFileToDown(int nbrFileToDown) {
		this.nbrFileToDown = nbrFileToDown;
	}
	
	public String getUserDirectionId() {
		return userDirectionId;
	}
	public void setUserDirectionId(String userDirectionId) {
		this.userDirectionId = userDirectionId;
	}
	public int getNbrFileToDownUser() {
		return nbrFileToDownUser;
	}
	public void setNbrFileToDownUser(int nbrFileToDownUser) {
		this.nbrFileToDownUser = nbrFileToDownUser;
	}
	public Long getIdUser() {
		return idUser;
	}
	public void setIdUser(Long idUser) {
		this.idUser = idUser;
	}
	
    
}
