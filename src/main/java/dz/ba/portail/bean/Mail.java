package dz.ba.portail.bean;
/**
*****amel Boufermache*****/

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.sql.Connection;  
import java.sql.DriverManager;  
import java.sql.PreparedStatement;  
import java.sql.Statement;  
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.springframework.stereotype.Component;

import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;  
//@Named("mail") 
//@ViewScoped
//@SessionScoped

public class Mail implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = -2922545143239420789L;
	private String EMAIL_ID;
	private String 	ORG;
	private String STAT;
	private String USES;
	private InputStream  filein;
	private int i;
	private String userMail;
	private String userMailmsg;
	private Map<String,String> User_list;
	ArrayList mailList; 
	

Connection connection;  
public Connection getConnection(){
	//String url1 = "jdbc:oracle:thin:@172.21.38.83:1521:gov"; //**************************Connection BD dev**********
 //   String user = "portail";
 //   String password = "portail";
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


public ArrayList downloadList(){
	i=0;
try{  
mailList = new ArrayList();  
connection = getConnection();  
Statement stmt=getConnection().createStatement();    
ResultSet rs=stmt.executeQuery("select * from PORTAIL.MAIL_BEAN");    
while(rs.next()){  
Mail d = new Mail();  
d.setEMAIL_ID(rs.getString("EMAIL_ID"));  
d.setORG(rs.getString("ORG"));  
d.setSTAT(rs.getString("STAT"));  
d.setUSES(rs.getString("USES"));  
mailList.add(d);  
}  
connection.close();          
}catch(Exception e){  
System.out.println(e);  
}  
return mailList;  
} 






	
	
	
	
public void  upload(FileUploadEvent event) throws SQLException, IOException { // ********Charger et Copier le fichier  dans la base de donnee MAIL-BEAN*******
	//Mapf=new HashMap<>();
	int result = 0;
	
	System.out.println("result"+result);
	
	
	
       FacesMessage msg = new FacesMessage("Success!  Le Fichier :", event.getFile().getFileName() + " Est pris en charge ");
       FacesContext.getCurrentInstance().addMessage(null, msg);
       
       UploadedFile file = event.getFile();
       filein=file.getInputStream();
       
     
 //FileInputStream fis= new FileInputStream(filein.);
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
		   PreparedStatement stmt = connection.prepareStatement(  
		   "insert into PORTAIL.MAIL_BEAN(EMAIL_ID,ORG,STAT,USES) values(?,?,?,?)");  
		   stmt.setString(1,email);
		   stmt.setString(2, "111");  
		   stmt.setString(3,"o");  
		   stmt.setString(4,"n");  		   
		   result = stmt.executeUpdate();
		  // System.out.println("EMAIL_ID+ORG+STAT+USES"+EMAIL_ID+ORG+STAT+USES);
		   connection.close(); 
		   result=1;  
    	  
    	       }
      if(rep==false) {
    	  System.out.println("email NNNN'est pas correct ");
    	  FacesMessage msge = new FacesMessage(email,": Email N'est Pas Correct ! " );
          FacesContext.getCurrentInstance().addMessage(null, msge);
    	  
    	  
    	  }
      
      
      
      
 }
      
   }



public Map<String,String> get_UserList() {// ********************Relever Nature document de la base de donnee***********************
    try {
  	  User_list=new HashMap<>();
  	  Connection con = getConnection();          // 2) Create statement/Query
        Statement stmt = con.createStatement();
        String s = "select IDUSERS,USERNAME  from PORTAIL.USERS where STATUS='ACTIVER'";
        ResultSet rs = stmt.executeQuery(s);
        while (rs.next()) {
            
        	User_list.put(rs.getString("USERNAME"),rs.getString("IDUSERS"));
                  }connection.close();  
    } catch (Exception e) {
        System.out.println(e);
    }
         return User_list  ;
    
}





public void  uploadUser(FileUploadEvent event) throws SQLException, IOException { // ********Charger et Copier le fichier  dans la base de donnee MAIL-BEAN*******
//Mapf=new HashMap<>();
int result = 0;

System.err.println("user in upload user hash"+ userMail);


/*
   FacesMessage msg = new FacesMessage("Success!  Le Fichier :", event.getFile().getFileName() + " Est pris en charge ");
   FacesContext.getCurrentInstance().addMessage(null, msg);
   
   UploadedFile file = event.getFile();
   filein=file.getInputStream();*/
   
 /*
//FileInputStream fis= new FileInputStream(filein.);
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
	   PreparedStatement stmt = connection.prepareStatement(  
	   "insert into EMAIL_USER(FK_EMAIL,FK_USER) values(?,?,?,?)");  
	   stmt.setString(1,email);
	   stmt.setString(2, "123");  
	   	   
	   result = stmt.executeUpdate();
	  // System.out.println("EMAIL_ID+ORG+STAT+USES"+EMAIL_ID+ORG+STAT+USES);
	   connection.close(); 
	   result=1;  
	  
	       }
  if(rep==false) {
	  System.out.println("email NNNN'est pas correct ");
	  FacesMessage msge = new FacesMessage(email,": Email N'est Pas Correct ! " );
      FacesContext.getCurrentInstance().addMessage(null, msge);
	  
	  
	  }
  
  
  
  
}  */





 











}




//**********************************getter setter**********************************************



public String getEMAIL_ID() {
	return EMAIL_ID;
}






public void setEMAIL_ID(String eMAIL_ID) {
	EMAIL_ID = eMAIL_ID;
}






public String getORG() {
	return ORG;
}






public void setORG(String oRG) {
	ORG = oRG;
}






public String getSTAT() {
	return STAT;
}






public void setSTAT(String sTAT) {
	STAT = sTAT;
}






public String getUSES() {
	return USES;
}






public void setUSES(String uSES) {
	USES = uSES;
}






public InputStream getFilein() {
	return filein;
}






public void setFilein(InputStream filein) {
	this.filein = filein;
}


public int getI() {
	return i;
}


public void setI(int i) {
	this.i = i;
}



public Map<String, String> getUser_list() {
	return User_list;
}


public void setUser_list(Map<String, String> user_list) {
	User_list = user_list;
}


public String getUserMail() {
	return userMail;
}


public void setUserMail(String userMail) {
	this.userMail = userMail;
}




	
	
	
	
	





}  