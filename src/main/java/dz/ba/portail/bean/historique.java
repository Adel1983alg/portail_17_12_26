package dz.ba.portail.bean;
/**
*
* @author amel.boufermache

*/

import java.io.Serializable;
import java.sql.Connection;  
import java.sql.DriverManager;  
import java.sql.PreparedStatement;  
import java.sql.Statement;  
import java.sql.ResultSet;  
import java.sql.SQLException;
import java.util.ArrayList;  
import java.util.Date;
import java.util.List;
import java.util.Map;  
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

import dz.ba.portail.bean.*;  

@Named 
@ViewScoped

public class historique implements Serializable{ 
   

        /**
	 * 
	 */
	private static final long serialVersionUID = 696382718124712136L;
		private String FILENAME;
        private String BANK; //Num la banque   
        private String ORGANISMENAME;   //Nom de la banque      
        private String USERNAME;
        private String NEW_FILENAME;
        private String FILETYPE;
        private Date DATE_UPLOAD;
        private Date TIME_UPLOAD;
        private String DESCRIPTION;
        private String ORG_DESTINATAIRE;
        private String SERVICE_ERROR;
        private String SERVICE_ERROR_DESCRIPTION;
        private String ETAT_UPLOAD;
        List<historique> histoList;
        private historique historiqueSelected;
        List<historique> histoListfilterd;
         private Date dateDebut = new Date();
         private Date dateFin = new Date();
         private String user1; 
         private String newfileName;
         private String user;
         private String codeNum;
         private String Abreviation;
         private String banque;
         private String typeF;
         private List<Object[]> historiqueList;
         private List<String> banque_list = new ArrayList<>();
         




private Map<String,Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();  
Connection connection;  

    public String getFILENAME() {
        return FILENAME;
    }

    public void setFILENAME(String FILENAME) {
        this.FILENAME = FILENAME;
    }

    public String getBANK() {
        return BANK;
    }

    public void setBANK(String BANK) {
        this.BANK = BANK;
    }

    public String getORGANISMENAME() {
        return ORGANISMENAME;
    }

    public void setORGANISMENAME(String ORGANISMENAME) {
        this.ORGANISMENAME = ORGANISMENAME;
    } 

    public String getUSERNAME() {
        return USERNAME;
    }

    public void setUSERNAME(String USERNAME) {
        this.USERNAME = USERNAME;
    }

    public String getNEW_FILENAME() {
        return NEW_FILENAME;
    }

    public void setNEW_FILENAME(String NEW_FILENAME) {
        this.NEW_FILENAME = NEW_FILENAME;
    }

    public String getFILETYPE() {
    /*	if(FILETYPE == null) return FILETYPE;
        if("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(FILETYPE)) FILETYPE="excel";
        if("application/vnd.ms-excel".equals(FILETYPE)) FILETYPE="excel";
        if("application/vnd.ms-excel.sheet.macroEnabled.12".equals(FILETYPE)) FILETYPE="excel";
        if("application/pdf".equals(FILETYPE)) FILETYPE="pdf";
        if("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(FILETYPE)) FILETYPE="xml";
        if("text/xml".equals(FILETYPE))FILETYPE="xml";
        if("application/msword".equals(FILETYPE)) FILETYPE="word";*/
       
       
         return FILETYPE;
    }

    public void setFILETYPE(String FILETYPE) {
        this.FILETYPE = FILETYPE;
    }

    public Date getDATE_UPLOAD() {
        return DATE_UPLOAD;
    }

    public void setDATE_UPLOAD(Date DATE_UPLOAD) {
        this.DATE_UPLOAD = DATE_UPLOAD;
    }

    public Date getTIME_UPLOAD() {
        return TIME_UPLOAD;
    }

    public void setTIME_UPLOAD(Date TIME_UPLOAD) {
        this.TIME_UPLOAD = TIME_UPLOAD;
    }

    public String getDESCRIPTION() {
        return DESCRIPTION;
    }

    public void setDESCRIPTION(String DESCRIPTION) {
        this.DESCRIPTION = DESCRIPTION;
    }

    public String getORG_DESTINATAIRE() {
        return ORG_DESTINATAIRE;
    }

    public void setORG_DESTINATAIRE(String ORG_DESTINATAIRE) {
        this.ORG_DESTINATAIRE = ORG_DESTINATAIRE;
    }

    public String getETAT_UPLOAD() {
        return ETAT_UPLOAD;
    }

    public void setETAT_UPLOAD(String ETAT_UPLOAD) {
        this.ETAT_UPLOAD = ETAT_UPLOAD;
    }

    public List<historique> getHistoList() {
        return histoList;
    }

    public void setHistoList(List<historique> histoList) {
        this.histoList = histoList;
    }

    

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }

    public void setDateFin(Date dateFin) {
        this.dateFin = dateFin;
    }

    public String getUser1() {
        return user1;
    }

    public void setUser1(String user1) {
        this.user1 = user1;
    }
    
    
    
    
    

    public String getCodeNum() {
        return codeNum;
    }

    public void setCodeNum(String codeNum) {
        this.codeNum = codeNum;
    }

    public String getAbreviation() {
        return Abreviation;
    }

    public void setAbreviation(String Abreviation) {
        this.Abreviation = Abreviation;
    }

    public String getBanque() {
        return banque;
    }

    public void setBanque(String banque) {
        this.banque = banque;
    }

    public String getTypeF() {
        return typeF;
    }

    public void setTypeF(String typeF) {
        this.typeF = typeF;
    }

    public List<String> getBanque_list() {
        return banque_list;
    }

    public void setBanque_list(List<String> banque_list) {
        this.banque_list = banque_list;
    }
  

  
// Used to establish connection  
public Connection getConnection(){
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


 public void FiltredData(Date dateD, Date dateF) {

        try {

           histoList = new ArrayList();  
           connection = getConnection();       // 2) Create statement/Query
            System.out.println("Conexion base de donnee");

          
            PreparedStatement stmt = connection.prepareStatement("select v.FILENAME, v.BANK,b.ORGANISMENAME, v.USERNAME, v.NEW_FILENAME, v.FILETYPE, v.DATE_UPLOAD,v.TIME_UPLOAD, v.DESCRIPTION, v.ETAT_UPLOAD, v.SERVICE_ERROR,v.SERVICE_ERROR_DESCRIPTION from PORTAIL.TABLE_UPLOADS v, PORTAIL.ORGANISME b where ((v.DATE_UPLOAD  between ? and ?)and(v.BANK=b.CODE_NUM)) order by v.DATE_UPLOAD");
         
           //select v.FILENAME, v.BANK,b.ORGANISMENAME, v.USERNAME, v.NEW_FILENAME, v.FILETYPE, v.DATE_UPLOAD,v.TIME_UPLOAD, v.DESCRIPTION, v.ETAT_UPLOAD, v.SERVICE_ERROR,v.SERVICE_ERROR_DESCRIPTION from PORTAIL.TABLE_UPLOADS v, PORTAIL.ORGANISME b where ((DATE_UPLOAD between '01/12/2021' and '31/12/2021')and(v.BANK=b.CODE_NUM)) order by v.DATE_UPLOAD

 
            
            // PreparedStatement stmt = connection.prepareStatement("select * from TABLE_UPLOADS where (date_upload between ? and ?)");
             stmt.setDate(1, new java.sql.Date(dateDebut.getTime()));
            
            stmt.setDate(2, new java.sql.Date(dateFin.getTime()));
            System.out.println("Statment    :" + stmt);
            System.out.println("Date Debut" + dateDebut.getTime());
            System.out.println("Date Fin" + dateFin.getTime());

         
                

            System.out.println("Date Debut apres conversion" + dateDebut);
            System.out.println("Date Fin apres conversion" + dateFin);

              ResultSet rs = stmt.executeQuery();

            while (rs.next()) {                 
historique h = new historique();  

h.setBANK(rs.getString("BANK"));
h.setORGANISMENAME(rs.getString("ORGANISMENAME"));
h.setFILENAME(rs.getString("FILENAME"));   
h.setNEW_FILENAME(rs.getString("NEW_FILENAME"));  
h.setUSERNAME(rs.getString("USERNAME"));  
h.setFILETYPE(rs.getString("FILETYPE"));  
h.setDATE_UPLOAD(rs.getDate("DATE_UPLOAD")); 
h.setDATE_UPLOAD(rs.getDate("TIME_UPLOAD")); 
h.setDESCRIPTION(rs.getString("DESCRIPTION"));
h.setETAT_UPLOAD(rs.getString("ETAT_UPLOAD"));
h.setSERVICE_ERROR(rs.getString("SERVICE_ERROR"));
h.setSERVICE_ERROR_DESCRIPTION(rs.getString("SERVICE_ERROR_DESCRIPTION"));



histoList.add(h);     
               
               }
            
            System.out.println("histoList after connexion"+histoList.size());            


            
            
            

System.err.println("a: "+banque);
System.err.println("b: "+user1);
System.err.println("c:   "+newfileName);

if (banque != null || !"".equals(user1)|| !"".equals(newfileName)) {
    if (banque != "") {
    	histoList = histoList.stream().filter(e -> e.getORGANISMENAME().equals(banque)).collect(Collectors.toList());
        System.out.println("banque != null 1");
    }
    if (!"".equals(user1)) {
    	histoList = histoList.stream().filter(e -> e.getUSERNAME().equals(user1)).collect(Collectors.toList());
        System.out.println("2");
    }
   
    if (!"".equals( newfileName)) {
    	histoList = histoList.stream().filter(e -> e.getNEW_FILENAME().startsWith(newfileName)).collect(Collectors.toList());
        System.out.println("3");
    }
    
   }

System.out.println("histoList after filter"+histoList.size());            

            
            
            
             
            
            
            
            
            
            
            
            
            
           

connection.close();   




       } catch (SQLException ex) {
                Logger.getLogger(historique.class.getName()).log(Level.SEVERE, null, ex);
            }    
                
                
        
       
       
       
       
       
       
       
       
       
       
       
       
       
       
                
                
            }
 

        

       
     

 
 
 
 
 public List<String> get_banque_name() {
     try {

    	 connection = getConnection();       // 2) Create statement/Query
         Statement stmt = connection.createStatement();
         String s = "select CODE_NUM,ORGANISMENAME  from PORTAIL.ORGANISME";
         ResultSet rs = stmt.executeQuery(s);
         while (rs.next()) {
             banque_list.add(rs.getString("ORGANISMENAME"));
         }connection.close();  
     } catch (Exception e) {
         System.out.println(e);
     }
     return banque_list;
 }


    
 public String couleurStatus(Object status){
     
     String Couleur="";
     if(status == null) return Couleur;
    String s = (status.toString());
     if("green".equals(s)) Couleur="#97c898";
    if("red".equals(s)) Couleur="#ff9e8c";
     if("blue".equals(s)) Couleur="#83daed";
   
     return Couleur;  
 }
 
public String couleurService(Object service){

String Couleur="";
if(service == null) return Couleur;
String s = (service.toString());
if("1".equals(s)) { Couleur="#97c898";}
else Couleur="#ff9e8c";

return Couleur;  
}
 
 
 
 
 
 
 
 
 
 
 
 
 
 

public String getSERVICE_ERROR() {
	return SERVICE_ERROR;
}

public void setSERVICE_ERROR(String sERVICE_ERROR) {
	SERVICE_ERROR = sERVICE_ERROR;
}

public String getSERVICE_ERROR_DESCRIPTION() {
	return SERVICE_ERROR_DESCRIPTION;
}

public void setSERVICE_ERROR_DESCRIPTION(String sERVICE_ERROR_DESCRIPTION) {
	SERVICE_ERROR_DESCRIPTION = sERVICE_ERROR_DESCRIPTION;
}

public String getNewfileName() {
	return newfileName;
}

public void setNewfileName(String newfileName) {
	this.newfileName = newfileName;
}

public historique getHistoriqueSelected() {
	return historiqueSelected;
}

public void setHistoriqueSelected(historique historiqueSelected) {
	this.historiqueSelected = historiqueSelected;
}




public void show1(historique h) {
	System.err.println("ligne h :"+h.SERVICE_ERROR_DESCRIPTION);
	
historiqueSelected=h;	
	
}







}




























// Used to save user record  
 
// Used to fetch record to update  
  
// Used to update user record  
/*public String update(historique d){  
//int result = 0;  
try{  
connection = getConnection();    
PreparedStatement stmt=connection.prepareStatement(  
"update table_uploads set DESCRIPTION_FILE_DOWNLOAD=?,LABEL_FILE_DOWNLOAD=?,NAME_FILE_DOWNLOAD=?,PATH_FILE_DOWNLOAD=?,STATUS_FILE_DOWNLOAD=?,TYPE_FILE_DOWNLOAD=?,CODE_NATURE_DOCUMENT=? where ID_FILE_DOWNLOAD=?");    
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
return "/index.xhtml?faces-redirect=true";        
} */ 
// Used to delete user record  
  
// Used to set user gender  
