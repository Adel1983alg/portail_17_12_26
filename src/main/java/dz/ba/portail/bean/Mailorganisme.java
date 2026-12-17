package dz.ba.portail.bean;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.context.FacesContext;
import javax.inject.Named;

import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
//@Named("mailorganisme") 
//@ViewScoped
//@SessionScoped
public class Mailorganisme implements Serializable{

	/**
	 * amel Boufermache
	 */
	private static final long serialVersionUID = 8987729291835864213L;
	/**
	 * 
	 */

	/**
	 * 
	 */
	
	private String selectedValue;
	private Map<String, String> User_Orglist;
	private ArrayList mailOrgList;
	private InputStream  filein;
	private String fk_EMAIL;  
	private String fk_USER;
	 
	public String getSelectedValue() {
		return selectedValue;
	}
 
	public void setSelectedValue(String selectedValue) {
		this.selectedValue = selectedValue;
	}
 
	public String checkSelectedValue() {
		System.out.println("selectedValue is :"+selectedValue);
	return selectedValue;
		
	}



	
	
	Connection connection;  // ********************Connection a la base de donnee***********************
	public Connection getConnection(){
		//String url1 = "jdbc:oracle:thin:@172.21.38.83:1521:gov"; //***************** Connection BD DEV************
	   // String user = "portail";
	    //String password = "portail";
		String url1 = "jdbc:oracle:thin:@//172.16.25.133:1521/xepdb1"; //***************** Connection BD TEST************
	    String user = "portail_app";
	    String password = "portailapp1403";
		
	try{  
	Class.forName("com.mysql.jdbc.Driver");     
	connection = DriverManager.getConnection(url1 ,user,password);  
	}catch(Exception e){  
	System.out.println(e);  
	}  
	return connection;  
	}  
	
	

public Map<String,String> get_OrgList() {// ********************Relever Nature document de la base de donnee***********************
    try {
    	
     	User_Orglist=new HashMap<>();
  	  Connection con = getConnection();          // 2) Create statement/Query
        Statement stmt = con.createStatement();
        String s = "select CODE_NUM,ORGANISMENAME  from PORTAIL.ORGANISME ";
        ResultSet rs = stmt.executeQuery(s);
        while (rs.next()) {
            
        	User_Orglist.put(rs.getString("ORGANISMENAME"),rs.getString("CODE_NUM"));
                  }connection.close();  
    } catch (Exception e) {
        System.out.println(e);
    }
         return User_Orglist  ;
    
}	
	
	
	
//***************************************************************************Upload Les Emails Utilisateurs**************************


public void  upload(FileUploadEvent event) throws SQLException, IOException { // ********Charger et Copier le fichier  dans la base de donnee MAIL-BEAN*******
	//Mapf=new HashMap<>();
	int result1 = 0;
	int result2 = 0;
	int result3 = 0;
	
	

	checkSelectedValue();
	
	
       FacesMessage msg = new FacesMessage("Success!  Le Fichier :", event.getFile().getFileName() + " Est pris en charge "+"selectedValue is :"+selectedValue);
       FacesContext.getCurrentInstance().addMessage(null, msg);
       
      UploadedFile file = event.getFile();
       filein=file.getInputStream();
       
     
 
 Scanner in =new Scanner(filein);
 String regex = "^[a-z0-9._%+-]+@[a-z0-9.-]+.[a-z]{2,4}$";
 Pattern pattern = Pattern.compile(regex); 
 ArrayList<String> emails = new ArrayList<String>();  
 while(in.hasNext()) {
	 
	 
	 emails.add(in.nextLine());

 }
 System.out.println("email"+emails);

 for(String email : emails){  
     //Create instance of matcher   
     Matcher matcher = pattern.matcher(email);  
     System.out.println(email +" : "+ matcher.matches()+"\n");
     boolean rep=matcher.matches();
     
      if(rep==true) {
    
    	  System.out.println("email est correct ");
     	 //insertion des Emails dans la base  
     	  
     	   connection = getConnection();  
     	   System.out.println("DEBUT INSERTION MAIL-BEAN");
     	   PreparedStatement stmt1 = connection.prepareStatement(  
     			   "insert into PORTAIL.MAIL_BEAN(EMAIL_ID,ORG,STAT,USES) values(?,?,?,?)");  
     			   stmt1.setString(1,email);
     			   stmt1.setString(2, "111");  
     			   stmt1.setString(3,"o");  
     			   stmt1.setString(4,"n");  		   
     			   result1 = stmt1.executeUpdate(); 
     			   
     			  /*	 System.out.println("DEBUT INSERTION MAIL-USER");
     	   PreparedStatement stmt = connection.prepareStatement(  
 		   "insert into EMAIL_USER(FK_EMAIL,FK_USER) values(?,?)");  
 		   stmt.setString(1,email);
 		   stmt.setInt(2, selectedValue);  
 		   result2 = stmt.executeUpdate();
 		   System.out.println("FK_EMAIL,FK_USER"+email+selectedValue);
 		   connection.close(); */
 		 
 		  System.out.println("DEBUT INSERTION MAIL-ORGANISME"+selectedValue); 
 		  PreparedStatement stmt3 = connection.prepareStatement(  
 		 		   "insert into PORTAIL.EMAIL_ORGANISMES(FK_EMAIL,FK_ORGANISMES) values(?,?)");  
 		 		   stmt3.setString(1,email);
 		 		   stmt3.setString(2, selectedValue);  
 		 		   result3 = stmt3.executeUpdate();
 		 		   System.out.println("FK_EMAIL,FK_ORGANISMES"+email+selectedValue);
 		 		   connection.close(); 
 		 		  
 		   
 		   
 		   
 		   
 		   
     	       }
       
       
       if(rep==false) {
     	  System.out.println("email NNNN'est pas correct ");
     	  FacesMessage msge = new FacesMessage(email,": Email N'est Pas Correct ! " );
           FacesContext.getCurrentInstance().addMessage(null, msge);
     	  
     	  
     	  }
        
         
    	  
    	  
    	  
    	  
    	  
    	  
    	  
    	  
    	  
    	  
          
      }          
 }
      
   


//*******************************************Liste Des Emails************************************************


public ArrayList downloadListEmail(){

try{  
	mailOrgList = new ArrayList();  
connection = getConnection();  
Statement stmt=getConnection().createStatement();    
ResultSet rs=stmt.executeQuery("select * from PORTAIL.EMAIL_ORGANISMES");    
while(rs.next()){  
Mailorganisme d = new Mailorganisme();  
d.setFk_EMAIL(rs.getString("FK_EMAIL"));  
d.setFk_USER(rs.getString("FK_ORGANISMES"));  
mailOrgList.add(d);  
System.out.println("mailOrgList  :: "+mailOrgList.size() );      }  
connection.close();          
}catch(Exception e){  
System.out.println(e);  
}  
return mailOrgList;  
} 

//************************************************supprimer les lignes EMAIL_ORGANISMES***************************** 
public void delete(String id){  
try{  
connection = getConnection();    System.out.println(id);
PreparedStatement stmt = connection.prepareStatement("delete from PORTAIL.EMAIL_ORGANISMES where FK_EMAIL =?");
stmt.setString(1,id);
stmt.executeUpdate();  
System.out.println("l'element est suprimer");
}catch(Exception e){  
System.out.println(e);  
}  
}



















//********************************getter setter****************************************


public InputStream getFilein() {
	return filein;
}

public void setFilein(InputStream filein) {
	this.filein = filein;
}

public String getFk_EMAIL() {
	return fk_EMAIL;
}


public void setFk_EMAIL(String fk_EMAIL) {
	this.fk_EMAIL = fk_EMAIL;
}

public String getFk_USER() {
	return fk_USER;
}

public void setFk_USER(String fk_USER) {
	this.fk_USER = fk_USER;
}








public Map<String, String> getUser_Orglist() {
	return User_Orglist;
}

public void setUser_Orglist(Map<String, String> user_Orglist) {
	User_Orglist = user_Orglist;
}

public ArrayList getMailOrgList() {
	return mailOrgList;
}

public void setMailOrgList(ArrayList mailOrgList) {
	this.mailOrgList = mailOrgList;
}
















	
	
	
	

}  