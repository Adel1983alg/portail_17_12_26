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
//@Named("mailfile") 
//@ViewScoped
//@SessionScoped
/**amel Boufermache*****************/
public class Mailfile implements Serializable{

	private static final long serialVersionUID = 4216261554228275027L;
	
	/**
	 * 
	 */
	
	private int selectedValue;
	private Map<String, Integer> User_Filelist;
	private ArrayList mailFileList;
	private InputStream  filein;
	private String fk_EMAIL;  
	private Integer fk_File;
	 
	public Integer getSelectedValue() {
		return selectedValue;
	}
 
	public void setSelectedValue(Integer selectedValue) {
		this.selectedValue = selectedValue;
	}
 
	public int checkSelectedValue() {
		System.out.println("selectedValue is :"+selectedValue);
	return selectedValue;
		
	}



	
	
	Connection connection;  // ********************Connection a la base de donnee***********************
	public Connection getConnection(){
		//String url1 = "jdbc:oracle:thin:@172.21.38.83:1521:gov"; /***************** Connection BD DEV************
	  //  String user = "portail";
	  //  String password = "portail";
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
	
	

public Map<String,Integer> get_FileList() {// ********************Relever Nature document de la base de donnee***********************
    try {
    	
    	
    	User_Filelist=new HashMap<>();
  	  Connection con = getConnection();          // 2) Create statement/Query
        Statement stmt = con.createStatement();
        String s = "select IDFILES,FILESNAME  from PORTAIL.FILES";
        ResultSet rs = stmt.executeQuery(s);
        while (rs.next()) {
            
        	User_Filelist.put(rs.getString("FILESNAME"),rs.getInt("IDFILES"));
                  }connection.close();  
    } catch (Exception e) {
        System.out.println(e);
    }
         return User_Filelist  ;
    
}	
	
	
	
//***************************************************************************Upload Les Emails Utilisateurs**************************


public void  upload(FileUploadEvent event) throws SQLException, IOException { // ********Charger et Copier le fichier  dans la base de donnee MAIL-BEAN*******
	//Mapf=new HashMap<>();
	int result = 0;
	
	System.out.println("result"+result);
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
		   
    	   PreparedStatement stmt1 = connection.prepareStatement(  
    			   "insert into PORTAIL.MAIL_BEAN(EMAIL_ID,ORG,STAT,USES) values(?,?,?,?)");  
    			   stmt1.setString(1,email);
    			   stmt1.setString(2, "111");  
    			   stmt1.setString(3,"o");  
    			   stmt1.setString(4,"n");  		   
    			   result = stmt1.executeUpdate(); 
      
    	   PreparedStatement stmt = connection.prepareStatement(  
		   "insert into PORTAIL.EMAIL_FILES(FK_EMAIL,FK_FILES) values(?,?)");  
		   stmt.setString(1,email);
		   stmt.setInt(2, selectedValue);  
		   result = stmt.executeUpdate();
		   System.out.println("FK_EMAIL,FK_FILES"+email+selectedValue);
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


//*******************************************Liste Des Emails************************************************


public ArrayList downloadListEmail(){

try{  
	mailFileList = new ArrayList();  
connection = getConnection();  
Statement stmt=getConnection().createStatement();    
ResultSet rs=stmt.executeQuery("select * from PORTAIL.EMAIL_FILES");    
while(rs.next()){  
Mailfile d = new Mailfile();  
d.setFk_EMAIL(rs.getString("FK_EMAIL"));  
d.setFk_File(rs.getInt("FK_FILES"));  
mailFileList.add(d);  
System.out.println("mailFile rList  :: "+mailFileList.size() );      }  
connection.close();          
}catch(Exception e){  
System.out.println(e);  
}  
return mailFileList;  
}


//************************************************supprimer les lignes EMAIL_ORGANISMES***************************** 
public void delete(String id){  
try{  
connection = getConnection();    System.out.println(id);
PreparedStatement stmt = connection.prepareStatement("delete from PORTAIL.EMAIL_FILES where FK_EMAIL =?");
stmt.setString(1,id);
stmt.executeUpdate();  
System.out.println("l'element est suprimer Dans la table FILE EMAIL");
}catch(Exception e){  
System.out.println(e);  
}  
}



//*****************************************getter setter***********************************************************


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




public Map<String, Integer> getUser_Filelist() {
	return User_Filelist;
}

public void setUser_Filelist(Map<String, Integer> user_Filelist) {
	User_Filelist = user_Filelist;
}

public Integer getFk_File() {
	return fk_File;
}

public void setFk_File(Integer fk_File) {
	this.fk_File = fk_File;
}

public ArrayList getMailFileList() {
	return mailFileList;
}

public void setMailFileList(ArrayList mailFileList) {
	this.mailFileList = mailFileList;
}

public void setSelectedValue(int selectedValue) {
	this.selectedValue = selectedValue;
}




}  