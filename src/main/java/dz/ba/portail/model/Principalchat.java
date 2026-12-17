package dz.ba.portail.model;

import java.security.Principal;

public class Principalchat implements Principal{

	private String name;
	private String org;
	 
    public Principalchat(String name) {
        this.name = name;
    }
	
    public String getOrg() {
    	return org;
    }
    
	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return name;
	}

	



	public Principalchat(String name, String org) {
		super();
		this.name = name;
		this.org = org;
	}

	public void setOrg(String org) {
		this.org = org;
	}

}
