package dz.ba.portail.bean;

//import java.io.ByteArrayInputStream;
//import java.io.ByteArrayOutputStream;
import java.io.File;
//import java.io.FileInputStream;
import java.io.IOException;
//import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
//import java.nio.file.LinkOption;
//import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
//import java.util.Set;
//import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
//import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
//import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;

//import org.apache.commons.collections4.map.HashedMap;
//import org.apache.commons.io.FileUtils;
import org.omnifaces.util.Faces;
//import org.primefaces.PrimeFaces;
import org.primefaces.component.tabview.Tab;
import org.primefaces.event.CloseEvent;
import org.primefaces.event.TabChangeEvent;
import org.primefaces.event.ToggleEvent;
//import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.DefaultTreeNode;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.TreeNode;
//import org.primefaces.model.menu.DefaultMenuItem;
//import org.primefaces.model.menu.DefaultMenuModel;
//import org.primefaces.model.menu.DefaultSubMenu;
import org.primefaces.model.menu.MenuModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.DownloadFile;
import dz.ba.portail.model.Nature_Document;
//import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.service.FileDownloadService;
import dz.ba.portail.service.OrganismeService;
import dz.ba.portail.util.EmailParameterCache;

@Component
//@RequestScoped
@ViewScoped
public class DownloadFiles implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 120674097125262543L;

	
	@Autowired
	SessionMB sessionMB;
	@Autowired
	OrganismeService oService;
	
	@Autowired
	FileDownloadService fdService;
	
	private List<DownloadFile> liDownFiles=new ArrayList<DownloadFile>();
	private StreamedContent file;
	
	private MenuModel model;
	private List<Nature_Document> liNature=new ArrayList<Nature_Document>();
	private List<DownloadFile> liDownByTab=new ArrayList<DownloadFile>();
	
	private DownloadFile downloadF; 
	
	private TreeNode root;

    private TreeNode selectedNode;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    String pathAll=null, path_in_dest=null;
    private String destinationPath;
    
   
    @Autowired
    private EmailParameterCache emailParameterCache;
	
	@PostConstruct
	public void init() {
		//System.err.println("ds init");
		//model=new DefaultMenuModel();
		    // change 26/7/21 Organisme o=oService.getOrganismeByUsername(sessionMB.getCurrentUser());
		//Organisme o=sessionMB.getO();
		//System.err.println("org by user: "+o);
		liDownFiles=  fdService.getDownloadFiles(sessionMB.getCode_organisme(), Status.ACTIVER);      //getId_organisme(), Status.ACTIVER);    //  change 26/7/21 (List<DownloadFile>) o.getDownloadFile();
		System.err.println("li down size: "+liDownFiles.size());
		
		
		
		String natureDoc=null;
		if(liDownFiles.size()==0) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement","Aucun fichier à télécharger"));
		}else {
			//System.err.println("li down not 0");
		
		//	for(DownloadFile d:liDownFiles) {
				//System.err.println("d: "+d.getLabelFileDownload()+" d: "+d.getNatureDocument().getLibNatureDocument());
		//	}
			
		 liNature=liDownFiles.stream().map(DownloadFile::getNatureDocument).distinct().collect(Collectors.toList());
			//System.err.println("nature list: "+liNature.size());
		Nature_Document doc=liNature.get(0);
		//System.err.println("nature doc 0: "+doc.getLibNatureDocument());
		liDownByTab=liDownFiles.stream().filter(e-> e.getNatureDocument().getCodeNatureDocument().equalsIgnoreCase(doc.getCodeNatureDocument())).collect(Collectors.toList());
		//System.err.println("li down by tab: "+liDownByTab.size());
			
			
		}
		
		root=new DefaultTreeNode(new DownloadFile(null, natureDoc, natureDoc, natureDoc, natureDoc, natureDoc), null);
		String code_nature=null; TreeNode t=null; TreeNode t1=null;
		
		for(Nature_Document nf: liNature) {
			//System.err.println("nature: "+nf.getLibNatureDocument());
			
			//TreeNode n=new DefaultTreeNode(new Nature_Document(nf.getLibNatureDocument()), root);
			List<DownloadFile>	liDownByTab2=liDownFiles.stream().filter(e-> e.getNatureDocument().getCodeNatureDocument().equalsIgnoreCase(nf.getCodeNatureDocument())).collect(Collectors.toList());
			
			for(DownloadFile df: liDownByTab2) {
				
				//TreeNode n1= DefaultTreeNode(new Nature_Document(df.getLabelFileDownload()), n);
			}
			
		}
		
		for(DownloadFile df: liDownFiles) {
			//System.err.println("df: "+df.getNatureDocument().getAbreviation());
			
			if(code_nature==null || !(code_nature.equalsIgnoreCase(df.getNatureDocument().getCodeNatureDocument()))) {
				code_nature=df.getNatureDocument().getCodeNatureDocument();
				//System.err.println("nu or not eq --> create node");
			//	 t=new DefaultTreeNode(new DownloadFile(df.getNatureDocument().getLibNatureDocument(),df.getNameFileDownload(), df.getLabelFileDownload(), df.getTypeFileDownload(), df.getPathFileDownload() ), root);
			}else {
				//System.err.println("not null or not eq --> create child");
				
				//t1=new  DefaultTreeNode(new DownloadFile(df.getNameFileDownload(), df.getLabelFileDownload(), df.getTypeFileDownload(), df.getPathFileDownload(), null), t);
			}
			
		}
		// removed 21/04/26 destinationPath = computeDestinationPath();
		destinationPath = emailParameterCache.get("path");
		System.err.println("download destination: "+destinationPath);
		
	}
	//action="#{downloadFiles.action(link)}"
	
	public void handlevalueChange() throws IOException {
		//System.err.println("handle change : "+downloadF.getLabelFileDownload()+" name: "+downloadF.getNameFileDownload());
		FacesContext context = FacesContext.getCurrentInstance();
		String link = context.getExternalContext().getRequestParameterMap().get("lin");
			//System.err.println("link: "+link);
			String type = context.getExternalContext().getRequestParameterMap().get("type");
			//System.err.println("type: "+type);
			String name = context.getExternalContext().getRequestParameterMap().get("name");
		//System.err.println("name: "+name);
		Faces.sendFile(new File(downloadF.getPathFileDownload()+downloadF.getNameFileDownload()), true);
		
	}
	
	  public void onTabChange(TabChangeEvent event) { 
		  Tab activeTab = event.getTab();
	  
	  System.err.println("tab change: "+activeTab.getTitle());
	  liDownByTab=liDownFiles.stream().filter(e->
	  e.getNatureDocument().getLibNatureDocument().equalsIgnoreCase(activeTab.
	  getTitle())).collect(Collectors.toList());
	  //System.err.println("li down by tab change: "+liDownByTab.size());
	  
	  
	  }
	 

	public void onClose(CloseEvent event) {
        FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, "Panel Closed",
                "Closed panel id:'" + event.getComponent().getId() + "'");
        FacesContext.getCurrentInstance().addMessage(null, message);
    }

    public void onToggle(ToggleEvent event) {
        FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_INFO, event.getComponent().getId() + " toggled",
                "Status:" + event.getVisibility().name());
        FacesContext.getCurrentInstance().addMessage(null, message);
    }
	
	
	
	public void download() throws IOException {
		System.err.println("faces");
		FacesContext context = FacesContext.getCurrentInstance();
		String link = context.getExternalContext().getRequestParameterMap().get("lin");
			System.err.println("link: "+link);
			// Compute base path (already initialized in @PostConstruct)
		    if (destinationPath == null) {
		        System.err.println("download destination path is null");
		    	destinationPath = computeDestinationPath();
		    	System.err.println("download destination path is null");
		    }
			//String type = context.getExternalContext().getRequestParameterMap().get("type");
			//System.err.println("type: "+type);
			String name = context.getExternalContext().getRequestParameterMap().get("name");
			System.err.println("name: "+name);
			System.err.println("link+name: "+link+name);
		// removed 29/10/25 Faces.sendFile(new File(link+name), true);
		
		// Build full path
	    
			// removed 19/05/26 String fullPath = destinationPath + File.separator + "download" + File.separator + name;
	   String fullPath=link+name;
			System.err.println("Full file path: " + fullPath);

	    File target = new File(fullPath);

	    if (!target.exists()) {
	        FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_WARN,
	                "Fichier introuvable",
	                "Le fichier demandé n'existe pas sur le serveur");
	        FacesContext.getCurrentInstance().addMessage(null, msg);
	        return;
	    }

	    // Stream the file
	    Faces.sendFile(target, true);
	}


	
	public void writePDFToResponse() {
		try {
		
			FacesContext context = FacesContext.getCurrentInstance();
			String link = context.getExternalContext().getRequestParameterMap().get("lin");
			//System.err.println("link: "+link);
			String type = context.getExternalContext().getRequestParameterMap().get("type");
			//System.err.println("type: "+type);
			String name = context.getExternalContext().getRequestParameterMap().get("name");
			//System.err.println("name: "+name);
		
			File file = new File(downloadF.getPathFileDownload()+downloadF.getNameFileDownload());
			context.getExternalContext().responseReset();
			context.getExternalContext().setResponseContentType(type);
			context.getExternalContext().setResponseHeader("Expires", "0");
			context.getExternalContext().setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			context.getExternalContext().setResponseHeader("Pragma", "public");
			context.getExternalContext().setResponseHeader("Content-disposition", "attachment;filename=" +downloadF.getNameFileDownload());
			context.getExternalContext().setResponseContentLength((int) file.length());
			OutputStream out = context.getExternalContext().getResponseOutputStream();
			//System.err.println("write befor baos");
			Files.copy(Paths.get(downloadF.getPathFileDownload()+downloadF.getNameFileDownload()), out);
			//baos.writeTo(out);
			out.flush();
			out.close();
			context.responseComplete();
			//System.err.println("not baos :"+baos.size());
		}catch (Exception e) {
				// TODO: handle exception
				System.err.println("e");
				e.printStackTrace();
			}
			
		}
	
	private String computeDestinationPath() {
        Map<String, String> results = new HashMap<>();

        jdbcTemplate.query("SELECT idparametre, valparametre FROM portail.parametre", (ResultSet rs) -> {
            while (rs.next()) {
                results.put(rs.getString("idparametre"), rs.getString("valparametre"));
            }
            return results;
        });

         pathAll = results.get("path");
        if (pathAll == null || pathAll.isEmpty()) {
            pathAll = "//bank-of-algeria.dz/ba/Appli-PortailFile/BA/"; // fallback default
        }

        return pathAll ; // + "/download";
    }
	
	

	
	/**
	 * Nombre total de documents mis à disposition pour l'organisme connecté.
	 * Utilisé par l'en-tête du centre de téléchargements.
	 */
	public int getTotalCount() {
		return liDownFiles == null ? 0 : liDownFiles.size();
	}

	/**
	 * Nombre de natures de document (catégories) disponibles.
	 */
	public int getCategoryCount() {
		return liNature == null ? 0 : liNature.size();
	}

	/**
	 * Nombre de documents rattachés à une nature de document.
	 * Appelé depuis la vue pour afficher le compteur de chaque catégorie.
	 */
	public long countFor(Nature_Document nature) {
		if (nature == null || nature.getCodeNatureDocument() == null || liDownFiles == null) {
			return 0L;
		}

		return liDownFiles.stream()
				.filter(file -> file.getNatureDocument() != null
						&& nature.getCodeNatureDocument().equalsIgnoreCase(file.getNatureDocument().getCodeNatureDocument()))
				.count();
	}

	public List<DownloadFile> getLiDownFiles() {
		return liDownFiles;
	}

	public void setLiDownFiles(List<DownloadFile> liDownFiles) {
		this.liDownFiles = liDownFiles;
	}

	public StreamedContent getFile() {
		return file;
	}

	public void setFile(StreamedContent file) {
		this.file = file;
	}

	public MenuModel getModel() {
		return model;
	}

	public void setModel(MenuModel model) {
		this.model = model;
	}

	public List<Nature_Document> getLiNature() {
		return liNature;
	}

	public void setLiNature(List<Nature_Document> liNature) {
		this.liNature = liNature;
	}

	public List<DownloadFile> getLiDownByTab() {
		return liDownByTab;
	}

	public void setLiDownByTab(List<DownloadFile> liDownByTab) {
		this.liDownByTab = liDownByTab;
	}


	public TreeNode getRoot() {
		return root;
	}


	public void setRoot(TreeNode root) {
		this.root = root;
	}


	public TreeNode getSelectedNode() {
		return selectedNode;
	}


	public void setSelectedNode(TreeNode selectedNode) {
		this.selectedNode = selectedNode;
	}


	public DownloadFile getDownloadF() {
		return downloadF;
	}


	public void setDownloadF(DownloadFile downloadF) {
		this.downloadF = downloadF;
	}

	public String getDestinationPath() {
		return destinationPath;
	}

	public void setDestinationPath(String destinationPath) {
		this.destinationPath = destinationPath;
	}

	
}
