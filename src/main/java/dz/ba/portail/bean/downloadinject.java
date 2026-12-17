package dz.ba.portail.bean;


import java.io.File;



import java.io.Serializable;
import java.sql.Connection;  
import java.sql.DriverManager;  
import java.sql.PreparedStatement;  
import java.sql.Statement;  
import java.sql.ResultSet;

import java.util.HashMap;

import java.util.Map;






/*@Named    removed 01/03/26
 * 
@ViewScoped*/

//***********************Classe injcted por edit Download*******************************
public class downloadinject implements Serializable { 
   
	

/**
	 * 
	 */
	private static final long serialVersionUID = -3801016244331918985L;
/**
	 * 
	 */
	
	// removed 01/03/26 @ManagedProperty(value="#{download}")
	private download downloadinjected;
	private int ID_FILE_DOWNLOAD2;
	private String DESCRIPTION_FILE_DOWNLOAD2;
	private String LABEL_FILE_DOWNLOAD2;
	private String NAME_FILE_DOWNLOAD2;
	private String PATH_FILE_DOWNLOAD2;
	private String STATUS_FILE_DOWNLOAD2;
	private String TYPE_FILE_DOWNLOAD2;
	private String  CODE_NATURE_DOCUMENT2;
	//private String destination2 = "//172.21.38.114/PortailFiles/BA/download/";//chemain repertoire Download
	 private String destination2 = "//172.16.25.164/PortailFiles/BA/DOWNLOADS/";//chemain repertoire Download TEST
	private Map<String,String> Nature_list;
	private String LIB_NATURE_DOCUMENT2;	
	
	
Connection connection;  
public Connection getConnection(){
	//********************************Connection a la BD*******************************************
	//String url1 = "jdbc:oracle:thin:@172.21.38.83:1521:gov"; Connction Dev
   // String user = "portail";
   // String password = "portail";
	
	String url1 = "jdbc:oracle:thin:@//172.16.25.133:1521/xepdb1"; // Connection test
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

//******************************Metre a jour edit Download*******************************
public String update2(download d){  
	//int result = 0; 
		System.out.println("update download ID:"+d.ID_FILE_DOWNLOAD); 
		System.out.println("DESCRIPTION_FILE_DOWNLOAD : "+d.DESCRIPTION_FILE_DOWNLOAD);
		System.out.println("NAME_FILE_DOWNLOAD :"+d.NAME_FILE_DOWNLOAD);
		System.out.println("LABEL_FILE_DOWNLOAD"+d.LABEL_FILE_DOWNLOAD);
		System.out.println("STATUS_FILE_DOWNLOAD"+d.STATUS_FILE_DOWNLOAD);
		System.out.println("CODE_NATURE_DOCUMENT"+d.CODE_NATURE_DOCUMENT);
		System.out.println("LIB_NATURE_DOCUMENT"+d.LIB_NATURE_DOCUMENT);
		System.out.println("TYPE_FILE_DOWNLOAD"+d.TYPE_FILE_DOWNLOAD);
		System.out.println("PATH_FILE_DOWNLOAD"+d.PATH_FILE_DOWNLOAD);
		
	try{  
	connection = getConnection();    
	PreparedStatement stmt=connection.prepareStatement(  
	"update PORTAIL.DOWNLOAD_FILE set DESCRIPTION_FILE_DOWNLOAD=?,LABEL_FILE_DOWNLOAD=?,NAME_FILE_DOWNLOAD=?,PATH_FILE_DOWNLOAD=?,STATUS_FILE_DOWNLOAD=?,TYPE_FILE_DOWNLOAD=?,CODE_NATURE_DOCUMENT=? where ID_FILE_DOWNLOAD=?");    
	stmt.setString(1,d.getDESCRIPTION_FILE_DOWNLOAD());    
	stmt.setString(2,d.getLABEL_FILE_DOWNLOAD());    
	stmt.setString(3,d.getNAME_FILE_DOWNLOAD());    
	stmt.setString(4,d.getPATH_FILE_DOWNLOAD());    
	stmt.setString(5,d.getSTATUS_FILE_DOWNLOAD()); 
	stmt.setString(6,d.getTYPE_FILE_DOWNLOAD());    
	stmt.setString(7,d.getCODE_NATURE_DOCUMENT()); 
	stmt.setInt(8,d.getID_FILE_DOWNLOAD());
	stmt.executeUpdate();  
	connection.close();  
	}catch(Exception e){  
	System.out.println();  
	}  
	return "/downloadindex.xhtml?faces-redirect=true";        
	}  
	// *********************************************Used to delete user record*********************  
	public void delete(int id){  
	try{  
	connection = getConnection();    
	PreparedStatement stmt = connection.prepareStatement("delete from PORTAIL.DOWNLOAD_FILE where ID_FILE_DOWNLOAD = "+id);    
	stmt.executeUpdate();    
	}catch(Exception e){  
	System.out.println(e);  	}  
	}

	public Map<String,String> get_Nature_Document() {// ********************Relever Nature document de la base de donnee***********************
	      try {
	    	  Nature_list=new HashMap<>();
	    	  Connection con = getConnection();          // 2) Create statement/Query
	          Statement stmt = con.createStatement();
	          String s = "select CODE_NATURE_DOCUMENT,LIB_NATURE_DOCUMENT  from PORTAIL.NATURE_DOCUMENT";
	          ResultSet rs = stmt.executeQuery(s);
	          while (rs.next()) {
	              
	        	  Nature_list.put(rs.getString("LIB_NATURE_DOCUMENT"),rs.getString("CODE_NATURE_DOCUMENT"));
	                    }
	      } catch (Exception e) {
	          System.out.println(e);
	      }
	           return Nature_list  ;
	      
	  }
	
	
//******************************getter and setter****************************************	
	
	
	
public download getDownloadinjected() {
	return downloadinjected.getD();
}
public void setDownloadinjected(download downloadinjected) {
	this.downloadinjected = downloadinjected;
}


public int getID_FILE_DOWNLOAD2() {
	return downloadinjected.getID_FILE_DOWNLOAD();
}


public void setID_FILE_DOWNLOAD2(int iD_FILE_DOWNLOAD2) {
	ID_FILE_DOWNLOAD2 = iD_FILE_DOWNLOAD2;
}


public String getDESCRIPTION_FILE_DOWNLOAD2() {
	return downloadinjected.getDESCRIPTION_FILE_DOWNLOAD();
}


public void setDESCRIPTION_FILE_DOWNLOAD2(String dESCRIPTION_FILE_DOWNLOAD2) {
	DESCRIPTION_FILE_DOWNLOAD2 = dESCRIPTION_FILE_DOWNLOAD2;
}


public String getLABEL_FILE_DOWNLOAD2() {
	return downloadinjected.getLABEL_FILE_DOWNLOAD();
}


public void setLABEL_FILE_DOWNLOAD2(String lABEL_FILE_DOWNLOAD2) {
	LABEL_FILE_DOWNLOAD2 = lABEL_FILE_DOWNLOAD2;
}


public String getNAME_FILE_DOWNLOAD2() {
	return downloadinjected.getNAME_FILE_DOWNLOAD();
}


public void setNAME_FILE_DOWNLOAD2(String nAME_FILE_DOWNLOAD2) {
	NAME_FILE_DOWNLOAD2 = nAME_FILE_DOWNLOAD2;
}


public String getPATH_FILE_DOWNLOAD2() {
	return downloadinjected.getPATH_FILE_DOWNLOAD();
}


public void setPATH_FILE_DOWNLOAD2(String pATH_FILE_DOWNLOAD2) {
	PATH_FILE_DOWNLOAD2 = pATH_FILE_DOWNLOAD2;
}


public String getSTATUS_FILE_DOWNLOAD2() {
	return downloadinjected.getSTATUS_FILE_DOWNLOAD();
}


public void setSTATUS_FILE_DOWNLOAD2(String sTATUS_FILE_DOWNLOAD2) {
	STATUS_FILE_DOWNLOAD2 = sTATUS_FILE_DOWNLOAD2;
}


public String getTYPE_FILE_DOWNLOAD2() {
	return downloadinjected.getTYPE_FILE_DOWNLOAD();
}


public void setTYPE_FILE_DOWNLOAD2(String tYPE_FILE_DOWNLOAD2) {
	TYPE_FILE_DOWNLOAD2 = tYPE_FILE_DOWNLOAD2;
}


public String getCODE_NATURE_DOCUMENT2() {
	return downloadinjected.getCODE_NATURE_DOCUMENT();
}


public void setCODE_NATURE_DOCUMENT2(String cODE_NATURE_DOCUMENT2) {
	CODE_NATURE_DOCUMENT2 = cODE_NATURE_DOCUMENT2;
}


public String getDestination2() {
	return destination2;
}


public void setDestination2(String destination2) {
	this.destination2 = destination2;
}


public String getLIB_NATURE_DOCUMENT2() {
	return downloadinjected.getLIB_NATURE_DOCUMENT();
}


public void setLIB_NATURE_DOCUMENT2(String lIB_NATURE_DOCUMENT2) {
	LIB_NATURE_DOCUMENT2 = lIB_NATURE_DOCUMENT2;
}
	































}  