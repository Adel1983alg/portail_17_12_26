package dz.ba.portail.bean;
/***amel Boufermache*/

import java.io.File;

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
//  removed 22/02/2026 @Named("download") 

//@SessionScoped

//@ViewScoped

public class download implements Serializable{ 
   

/**
	 * 
	 */
	private static final long serialVersionUID = -1760440113267625864L;
int ID_FILE_DOWNLOAD;
String DESCRIPTION_FILE_DOWNLOAD;
String LABEL_FILE_DOWNLOAD;
 String NAME_FILE_DOWNLOAD;
String PATH_FILE_DOWNLOAD;
String STATUS_FILE_DOWNLOAD;
String TYPE_FILE_DOWNLOAD;
 String  CODE_NATURE_DOCUMENT;

 //private String destination = "//172.21.38.114/PortailFiles/BA/download/";//chemain repertoire Download DEV
 private String destination = "//172.16.25.164/PortailFiles/BA/DOWNLOADS/";//chemain repertoire Download TEST
private String fileName;

String LIB_NATURE_DOCUMENT;
String gender;  
ArrayList downloadList; 
private Map<String,String> Nature_list;
private Map<String,String> TypeDocument_List;
//public Map< UploadedFile,String> Mapf;
 private download d;
//**********************************************************************getter et setter***************************************
public String getDestination() {
	return destination;
}

public void setDestination(String destination) {
	this.destination = destination;
}


public String getGender() {
	return gender;
}

public void setGender(String gender) {
	this.gender = gender;
}

	public int getID_FILE_DOWNLOAD() {
        return ID_FILE_DOWNLOAD;
    }

    public void setID_FILE_DOWNLOAD(int ID_FILE_DOWNLOAD) {
        this.ID_FILE_DOWNLOAD = ID_FILE_DOWNLOAD;
    }

    public String getDESCRIPTION_FILE_DOWNLOAD() {
        return DESCRIPTION_FILE_DOWNLOAD;
    }

    public void setDESCRIPTION_FILE_DOWNLOAD(String DESCRIPTION_FILE_DOWNLOAD) {
        this.DESCRIPTION_FILE_DOWNLOAD = DESCRIPTION_FILE_DOWNLOAD;
    }

    public String getLABEL_FILE_DOWNLOAD() {
        return LABEL_FILE_DOWNLOAD;
    }

    public void setLABEL_FILE_DOWNLOAD(String LABEL_FILE_DOWNLOAD) {
        this.LABEL_FILE_DOWNLOAD = LABEL_FILE_DOWNLOAD;
    }

    public String getNAME_FILE_DOWNLOAD() {
        return NAME_FILE_DOWNLOAD;
    }

    public void setNAME_FILE_DOWNLOAD(String NAME_FILE_DOWNLOAD) {
        this.NAME_FILE_DOWNLOAD = NAME_FILE_DOWNLOAD;
    }

    public String getPATH_FILE_DOWNLOAD() {
        return PATH_FILE_DOWNLOAD;
    }

    public void setPATH_FILE_DOWNLOAD(String PATH_FILE_DOWNLOAD) {
        this.PATH_FILE_DOWNLOAD = PATH_FILE_DOWNLOAD;
    }

    public String getSTATUS_FILE_DOWNLOAD() {
        return STATUS_FILE_DOWNLOAD;
    }

    public void setSTATUS_FILE_DOWNLOAD(String STATUS_FILE_DOWNLOAD) {
        this.STATUS_FILE_DOWNLOAD = STATUS_FILE_DOWNLOAD;
    }
    

    public Map<String, String> getNature_list() {
		return Nature_list;
	}

	public void setNature_list(Map<String, String> nature_list) {
		Nature_list = nature_list;
	}
	
	
	
	

	public Map<String, String> getTypeDocument_List() {
		return TypeDocument_List;
	}

	public void setTypeDocument_List(Map<String, String> typeDocument_List) {
		TypeDocument_List = typeDocument_List;
	}

	public String getTYPE_FILE_DOWNLOAD() {
    	//if("application/vnd.ms-excel.sheet.macroenabled.12".equals(TYPE_FILE_DOWNLOAD)) {TYPE_FILE_DOWNLOAD ="excel";}
    	//if(TYPE_FILE_DOWNLOAD== null) return TYPE_FILE_DOWNLOAD;
    	//if("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(TYPE_FILE_DOWNLOAD)) TYPE_FILE_DOWNLOAD="excel";
    	//if("application/vnd.ms-excel".equals(TYPE_FILE_DOWNLOAD)) TYPE_FILE_DOWNLOAD ="excel";
    	
    	//if("application/pdf".equals(TYPE_FILE_DOWNLOAD)) TYPE_FILE_DOWNLOAD ="pdf";
       // if("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(TYPE_FILE_DOWNLOAD)) TYPE_FILE_DOWNLOAD ="xml";
      //  if("text/xml".equals(TYPE_FILE_DOWNLOAD))TYPE_FILE_DOWNLOAD="xml";
       // if("application/msword".equals(TYPE_FILE_DOWNLOAD))TYPE_FILE_DOWNLOAD="word";
    	
        return TYPE_FILE_DOWNLOAD;
    }

    public void setTYPE_FILE_DOWNLOAD(String TYPE_FILE_DOWNLOAD) {
        this.TYPE_FILE_DOWNLOAD = TYPE_FILE_DOWNLOAD;
    }

    public String getCODE_NATURE_DOCUMENT() {
        return CODE_NATURE_DOCUMENT;
    }

    public void setCODE_NATURE_DOCUMENT(String CODE_NATURE_DOCUMENT) {
        this.CODE_NATURE_DOCUMENT = CODE_NATURE_DOCUMENT;
    }
    
    
    

    public String getLIB_NATURE_DOCUMENT() {
		return LIB_NATURE_DOCUMENT;
	}

	public void setLIB_NATURE_DOCUMENT(String lIB_NATURE_DOCUMENT) {
		LIB_NATURE_DOCUMENT = lIB_NATURE_DOCUMENT;
	}

	public ArrayList getDownloadList() {
        return downloadList;
    }

    public void setDownloadList(ArrayList downloadList) {
        this.downloadList = downloadList;
    }






private Map<String,Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();  



Connection connection;  
  
  
// Used to establish connection  ************************Etablir la connexion avec la Base de Donnee**********************************
public Connection getConnection(){
	
	// String url1 = "jdbc:oracle:thin:@172.21.38.83:1521:gov";
   //  String user = "portail";
   //  String password = "portail";
	
	String url1 = "jdbc:oracle:thin:@//172.16.25.133:1521/xepdb1";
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
// Used to fetch all records  **************************Afficher les ligne de Tableau DOWNLOAD FILE****************************************
public ArrayList downloadList(){  
try{  
downloadList = new ArrayList();  
connection = getConnection();  
Statement stmt=getConnection().createStatement();    
ResultSet rs=stmt.executeQuery("select d.ID_FILE_DOWNLOAD,d.DESCRIPTION_FILE_DOWNLOAD,d.LABEL_FILE_DOWNLOAD,d.NAME_FILE_DOWNLOAD,d.PATH_FILE_DOWNLOAD,d.STATUS_FILE_DOWNLOAD,d.TYPE_FILE_DOWNLOAD,d.CODE_NATURE_DOCUMENT,n.LIB_NATURE_DOCUMENT from PORTAIL.DOWNLOAD_FILE d,PORTAIL.NATURE_DOCUMENT n where(d.CODE_NATURE_DOCUMENT=n.CODE_NATURE_DOCUMENT)");    
while(rs.next()){  
download d = new download();  
d.setID_FILE_DOWNLOAD(rs.getInt("ID_FILE_DOWNLOAD"));  
d.setDESCRIPTION_FILE_DOWNLOAD(rs.getString("DESCRIPTION_FILE_DOWNLOAD"));  
d.setLABEL_FILE_DOWNLOAD(rs.getString("LABEL_FILE_DOWNLOAD"));  
d.setNAME_FILE_DOWNLOAD(rs.getString("NAME_FILE_DOWNLOAD"));  
d.setPATH_FILE_DOWNLOAD(rs.getString("PATH_FILE_DOWNLOAD"));  
d.setSTATUS_FILE_DOWNLOAD(rs.getString("STATUS_FILE_DOWNLOAD"));  
d.setTYPE_FILE_DOWNLOAD(rs.getString("TYPE_FILE_DOWNLOAD")); 
d.setCODE_NATURE_DOCUMENT(rs.getString("CODE_NATURE_DOCUMENT")); 
d.setLIB_NATURE_DOCUMENT(rs.getString("LIB_NATURE_DOCUMENT")); 



downloadList.add(d);  
}  
connection.close();          
}catch(Exception e){  
System.out.println(e);  
}  
return downloadList;  
} 

// Used to **************************************************editer  Fichier Download********************************************************
// Used to fetch record to update  
public String edit(int ID_FILE_DOWNLOAD){  
d = null;  
//System.out.println(ID_FILE_DOWNLOAD);  
try{  
connection = getConnection();  
Statement stmt=getConnection().createStatement();    
ResultSet rs=stmt.executeQuery("select * from PORTAIL.DOWNLOAD_FILE where ID_FILE_DOWNLOAD = "+(ID_FILE_DOWNLOAD));  
rs.next();  
d = new download();  
d.setID_FILE_DOWNLOAD(rs.getInt("ID_FILE_DOWNLOAD"));  
d.setDESCRIPTION_FILE_DOWNLOAD(rs.getString("DESCRIPTION_FILE_DOWNLOAD"));  
d.setLABEL_FILE_DOWNLOAD(rs.getString("LABEL_FILE_DOWNLOAD"));  
d.setNAME_FILE_DOWNLOAD(rs.getString("NAME_FILE_DOWNLOAD"));  
d.setPATH_FILE_DOWNLOAD(rs.getString("PATH_FILE_DOWNLOAD"));  
d.setSTATUS_FILE_DOWNLOAD(rs.getString("STATUS_FILE_DOWNLOAD"));    
d.setTYPE_FILE_DOWNLOAD(rs.getString("TYPE_FILE_DOWNLOAD"));    
d.setCODE_NATURE_DOCUMENT(rs.getString("CODE_NATURE_DOCUMENT"));    
System.out.println("edit download ID:"+rs.getString("ID_FILE_DOWNLOAD")); 
sessionMap.put("editdownload",d);  
connection.close();  
}catch(Exception e){  
System.out.println(e);  
}         
return "updateDownloadFile.xhtml?faces-redirect=true";  
}  
// Used to update user record  **************************************metre a jour les Informations du fichier***************************************************
public String update(download d){  
//int result = 0; 
	System.out.println("update download ID:"+d.ID_FILE_DOWNLOAD); 	
	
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
// Used to delete user record  
public void delete(int id){  
try{  
connection = getConnection();    
PreparedStatement stmt = connection.prepareStatement("delete from PORTAIL.DOWNLOAD_FILE where ID_FILE_DOWNLOAD = "+id);    
stmt.executeUpdate();    
}catch(Exception e){  
System.out.println(e);  
}  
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
                    }connection.close();  
      } catch (Exception e) {
          System.out.println(e);
      }
           return Nature_list  ;
      
  }


public Map<String,String> get_TypeDocument() {// ********Relever lexten et le type de fichier de la base de donnee************************
    try {
    	TypeDocument_List=new HashMap<>();
    	Connection con = getConnection();  
             
        Statement stmt = con.createStatement();
        String s = "select EXTENTION, MEDIA_TYPE  from PORTAIL.MEDIA_TYPE";
        ResultSet rs = stmt.executeQuery(s);
        while (rs.next()) {
            
        	TypeDocument_List.put(rs.getString("MEDIA_TYPE"),rs.getString("EXTENTION"));
            
      
            
       
        }connection.close();  
    } catch (Exception e) {
        System.out.println(e);
    }
         return TypeDocument_List  ;
    
}








public void  upload(FileUploadEvent event) throws SQLException { // ********Charger et Copier le fichier  dans la base de donnee et dans le repertoire DOWNLOAd*******
	//Mapf=new HashMap<>();
	int result = 0;
	System.out.println("result"+result);
	
	
	
       FacesMessage msg = new FacesMessage("Success! ", event.getFile().getFileName() + " Est Charger dans le Repertoire: "+destination);
       FacesContext.getCurrentInstance().addMessage(null, msg);
       
       UploadedFile file = event.getFile();
       // Do what you want with the file
       
       
     //  Mapf.put(file,event.getFile().getFileName());
       //System.out.println("Mapfffffffffffff"+Mapf);
    
     System.out.println(DESCRIPTION_FILE_DOWNLOAD);
     System.out.println(LABEL_FILE_DOWNLOAD);
     System.out.println("STATUS_FILE_DOWNLOAD,"+STATUS_FILE_DOWNLOAD);
     System.out.println("TYPE_FILE_DOWNLOAD,"+TYPE_FILE_DOWNLOAD);
     System.out.println("CODE_NATURE_DOCUMENT"+CODE_NATURE_DOCUMENT);
 try {
	   copyFile(event.getFile().getFileName(), file.getInputStream()); 	
    	   connection = getConnection();  
    	   PreparedStatement stmt = connection.prepareStatement(  
    	   "insert into PORTAIL.DOWNLOAD_FILE(ID_FILE_DOWNLOAD,DESCRIPTION_FILE_DOWNLOAD,LABEL_FILE_DOWNLOAD,NAME_FILE_DOWNLOAD,PATH_FILE_DOWNLOAD,STATUS_FILE_DOWNLOAD,TYPE_FILE_DOWNLOAD,CODE_NATURE_DOCUMENT) values(?,?,?,?,?,?,?,?)");  
    	   stmt.setInt(1,downloadList().size()+1);
    	   stmt.setString(2, DESCRIPTION_FILE_DOWNLOAD);  
    	   stmt.setString(3, LABEL_FILE_DOWNLOAD);  
    	   stmt.setString(4, event.getFile().getFileName());  
    	   stmt.setString(5, destination);  
    	   stmt.setString(6,STATUS_FILE_DOWNLOAD);
    	   stmt.setString(7,TYPE_FILE_DOWNLOAD);
    	   stmt.setString(8,CODE_NATURE_DOCUMENT);
    	   result = stmt.executeUpdate();  
    	   connection.close(); 
    	   result=1;             
   
         //  copyFile(event.getFile().getFileName(), file.getInputStream());
           NAME_FILE_DOWNLOAD=file.getFileName();
           System.out.println("upload NAME_FILE_DOWNLOAD"+ NAME_FILE_DOWNLOAD);
 
         //  if(result !=0) {return "downloadindex.xhtml?faces-redirect=true"; }  
          // else {return "createDownloadFile.xhtml?faces-redirect=true";}     
         
       } catch (IOException e) {
           e.printStackTrace();
       }
	
	
      
   }

   public void copyFile(String fileName, InputStream in) { // ******************la fonction de copie ***********************
       try {
    	   
    	   File f = new File(destination + fileName); 
           if(f.exists()){
        	   FacesMessage msg = new FacesMessage("Fichier Existe ",fileName+ " est Remplacer dans le Repertoire"+destination);
               FacesContext.getCurrentInstance().addMessage(null, msg);
             System.out.println("Le fichier existe.");
           }else{
             System.out.println("Le fichier n'existe pas.");
           }
           

           // write the inputStream to a FileOutputStream
           OutputStream out = new FileOutputStream(new File(destination + fileName));

           int read = 0;
           byte[] bytes = new byte[1024];

           while ((read = in.read(bytes)) != -1) {
               out.write(bytes, 0, read);
           }

           in.close();
           out.flush();
           out.close();
           NAME_FILE_DOWNLOAD=fileName;
           PATH_FILE_DOWNLOAD=destination;
           TYPE_FILE_DOWNLOAD = fileName.substring(fileName.lastIndexOf('.')+1, fileName.length());//sustra exten
           System.out.println("New file uploaded: " + (destination + fileName));


         
           
           
          // TYPE_FILE_DOWNLOAD=ext;
           System.out.println("TYPE_FILE_DOWNLOAD"+TYPE_FILE_DOWNLOAD);
          // if(ext!=TYPE_FILE_DOWNLOAD) {FacesMessage msg = new FacesMessage("lextension saisie nest pas la meme");
        //   FacesContext.getCurrentInstance().addMessage(null, msg);
        //   }
           
       } catch (IOException e) {
           System.out.println(e.getMessage());
       }
	
   }

public download getD() {
	return d;
}

public void setD(download d) {
	this.d = d;
}


   













}  