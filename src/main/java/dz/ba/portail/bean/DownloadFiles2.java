package dz.ba.portail.bean;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

import org.apache.commons.collections4.map.HashedMap;
import org.apache.commons.io.FileUtils;
import org.omnifaces.util.Faces;
import org.primefaces.component.tabview.Tab;
import org.primefaces.event.TabChangeEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.menu.DefaultMenuItem;
import org.primefaces.model.menu.DefaultMenuModel;
import org.primefaces.model.menu.DefaultSubMenu;
import org.primefaces.model.menu.MenuModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.DownloadFile;
import dz.ba.portail.model.Nature_Document;
import dz.ba.portail.model.Organisme;
import dz.ba.portail.model.Status;
import dz.ba.portail.service.FileDownloadService;
import dz.ba.portail.service.OrganismeService;

//@Component
//@RequestScoped
public class DownloadFiles2 implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 120674097125262543L;

	
	//@Autowired
	SessionMB sessionMB;
	//@Autowired
	OrganismeService oService;
	
	//@Autowired
	FileDownloadService fdService;
	
	private List<DownloadFile> liDownFiles=new ArrayList<DownloadFile>();
	private StreamedContent file;
	
	private MenuModel model;
	private List<Nature_Document> liNature=new ArrayList<Nature_Document>();
	private List<DownloadFile> liDownByTab=new ArrayList<DownloadFile>();
	
	//@PostConstruct
	public void init() {
		System.err.println("ds init");
		model=new DefaultMenuModel();
		    // change 26/7/21 Organisme o=oService.getOrganismeByUsername(sessionMB.getCurrentUser());
		//Organisme o=sessionMB.getO();
		//System.err.println("org by user: "+o);
		liDownFiles=  fdService.getDownloadFiles(sessionMB.getCode_organisme(), Status.ACTIVER);      //getId_organisme(), Status.ACTIVER);    //  change 26/7/21 (List<DownloadFile>) o.getDownloadFile();
		System.err.println("li down size: "+liDownFiles.size());
		
		
		
		String natureDoc=null;
		if(liDownFiles.size()==0) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Avertissement","Aucun fichier a téléchargé"));
		}else {
			System.err.println("li down not 0");
			
		 liNature=liDownFiles.stream().map(DownloadFile::getNatureDocument).distinct().collect(Collectors.toList());
			System.err.println("nature list: "+liNature.size());
		Nature_Document doc=liNature.get(0);
		System.err.println("nature doc 0: "+doc.getLibNatureDocument());
		liDownByTab=liDownFiles.stream().filter(e-> e.getNatureDocument().getCodeNatureDocument().equalsIgnoreCase(doc.getCodeNatureDocument())).collect(Collectors.toList());
		System.err.println("li down by tab: "+liDownByTab.size());
			
			
			
			DefaultMenuItem e1=null;DefaultSubMenu first=null;
			for(DownloadFile d: liDownFiles) {
				System.err.println("id: "+d.getNatureDocument().getCodeNatureDocument());
				if(natureDoc==null || !(d.getNatureDocument().getCodeNatureDocument().equalsIgnoreCase(natureDoc))) {
					System.err.println("nature doc null or not equal");
					if(e1!=null) {
						System.err.println("e1 not null");
						
						//first.getElements().add(e1);
						model.getElements().add(first);
					}
					natureDoc=d.getNatureDocument().getCodeNatureDocument();   //getLibNatureDocument();
					System.err.println("nature: "+natureDoc);
					first= DefaultSubMenu.builder().label(d.getNatureDocument().getLibNatureDocument()).styleClass("styleClass").build();
					Map<String, List<String>> listParam=new HashedMap<String, List<String>>();
					List<String> liS=new ArrayList<String>();
					liS.add(d.getPathFileDownload()); liS.add(d.getTypeFileDownload()); liS.add(d.getNameFileDownload());
					listParam.put(d.getIdFileDownload().toString(), liS);
					
					 e1= DefaultMenuItem.builder().value(d.getLabelFileDownload()).icon("fa fa-file-excel-o").includeViewParams(true)
							 .params(listParam).
							 build();
					
					 
					 
					 first.getElements().add(e1);
				    //model.getElements().add(e1);
				}else {
					System.err.println("nature doc equal");
					 e1= DefaultMenuItem.builder().value(d.getLabelFileDownload()).icon("fa fa-file-excel-o").build();
					 first.getElements().add(e1);
				}
			
				 //first= DefaultSubMenu.builder().label(natureDoc).styleClass("styleClass").build();
				//first.getElements().add(e1);
			
			}
			
			model.getElements().add(first);
		}
		
	}
	//action="#{downloadFiles.action(link)}"
	

	public void action(DownloadFile dfile) {
	    System.err.println("action");
	    InputStream stream=null;
	    String pa=dfile.getPathFileDownload()+dfile.getNameFileDownload();
	    
	    Path path = Paths.get(dfile.getPathFileDownload()+dfile.getNameFileDownload());
	    System.err.println("path: "+path);
	    System.err.println("path string: "+path.toString());
		if(java.nio.file.Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
			System.err.println("file existe");
			if(java.nio.file.Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
				System.err.println("regular");
				
				try {
		            System.err.println("in stream");
					//stream = new FileInputStream(path.toString());
		        //file = new DefaultStreamedContent(stream, "application/pdf", "velocity.pdf");
					byte[] contant=FileUtils.readFileToByteArray(new File(pa));
					 ByteArrayInputStream bais=new ByteArrayInputStream(contant);
					 InputStream is=new ByteArrayInputStream(contant);
		            file=DefaultStreamedContent.builder()
		       	    	 .contentType(dfile.getTypeFileDownload())
		       	    	 .name(dfile.getNameFileDownload())
		       	    	// .stream(()->FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream(path.toString())).build();
		        .stream(() -> bais).build();
		      
		       	    	 //stream.close();
		        } catch (Exception e) {
		            // TODO Auto-generated catch block
		        	System.err.println("error stream");
		            e.printStackTrace();
		        }
			}
			if (java.nio.file.Files.isDirectory(path)) {
                System.out.println("File exists, but it is a directory.");
            }

        } else {
            System.out.println("File doesn't exist");
            FacesContext.getCurrentInstance().addMessage("msgs",
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error","le fichier n'existe pas"));
        }
	    
	    
	    
	    
	    	 
	}
	
	
	public void onChange(TabChangeEvent<?> event) {
	    Tab activeTab = event.getTab();
	    
	    System.err.println("tab change: "+activeTab.getTitle());
	    liDownByTab=liDownFiles.stream().filter(e-> e.getNatureDocument().getLibNatureDocument().equalsIgnoreCase(activeTab.getTitle())).collect(Collectors.toList());
		System.err.println("li down by tab change: "+liDownByTab.size());
	    
	   
	}
	
	
	public void DownloadFiles1() {
		System.err.println("in construct");
		FacesContext context = FacesContext.getCurrentInstance();
        String link = context.getExternalContext().getRequestParameterMap().get("lin");
		System.err.println("link: "+link);
		String type = context.getExternalContext().getRequestParameterMap().get("type");
		System.err.println("type: "+type);
		String name = context.getExternalContext().getRequestParameterMap().get("name");
		System.err.println("name: "+name);
		if(link!=null && type!=null && name!=null) {
			String name1=name.substring(0, name.lastIndexOf("."));
			String pa=link+name;
		    
		    Path path = Paths.get(pa);
		    System.err.println("path: "+path);
		    System.err.println("path string: "+path.toString());
			if(java.nio.file.Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
				System.err.println("file existe");
				if(java.nio.file.Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
					System.err.println("regular");
					
					try {
			            System.err.println("in stream");
						FileInputStream stream4 = new FileInputStream(path.toString());
			        //file = new DefaultStreamedContent(stream, "application/pdf", "velocity.pdf");
			            
						byte[] contant=FileUtils.readFileToByteArray(new File(pa));
						 ByteArrayInputStream bais=new ByteArrayInputStream(contant);
						 //InputStream is=new ByteArrayInputStream(contant);
			            file=DefaultStreamedContent.builder()
			       	    	 .contentType(type)
			       	    	 .name(name)   //  changement 13/04/22 because it was name1
			       	    	// .stream(()->FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream(path.toString())).build();
			      //  .stream(() -> bais).build();
			       	    	.stream(()->stream4).build();
			       	    	 //stream.close();
			        } catch (Exception e) {
			            // TODO Auto-generated catch block
			        	System.err.println("error stream");
			            //e.printStackTrace();
			        }
				}
				if (java.nio.file.Files.isDirectory(path)) {
	                System.out.println("File exists, but it is a directory.");
	            }

	        } else {
	            System.out.println("File doesn't exist");
	            FacesContext.getCurrentInstance().addMessage("msgs",
						new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error","le fichier n'existe pas"));
	        }
			
			
			/*
			 * try { System.err.println("in stream"); //stream = new
			 * FileInputStream(path.toString()); //file = new DefaultStreamedContent(stream,
			 * "application/pdf", "velocity.pdf"); byte[]
			 * contant=FileUtils.readFileToByteArray(new File(link));
			 * System.err.println("contant: "+contant.length); ByteArrayInputStream bais=new
			 * ByteArrayInputStream(contant); System.err.println("bais: "+bais.available());
			 * InputStream is=new ByteArrayInputStream(contant);
			 * file=DefaultStreamedContent.builder() .contentType(type) //
			 * .stream(()->FacesContext.getCurrentInstance().getExternalContext().
			 * getResourceAsStream(path.toString())).build(); .stream(() -> bais).build();
			 * 
			 * //stream.close(); } catch (Exception e) { // TODO Auto-generated catch block
			 * System.err.println("error stream"); e.printStackTrace(); }
			 */		}
	}
	
	public void writePDFToResponse() {
		try {
		//ByteArrayOutputStream	baos = new ByteArrayOutputStream();
		System.err.println("in write");
			FacesContext context = FacesContext.getCurrentInstance();
			String link = context.getExternalContext().getRequestParameterMap().get("lin");
			System.err.println("link: "+link);
			String type = context.getExternalContext().getRequestParameterMap().get("type");
			System.err.println("type: "+type);
			String name = context.getExternalContext().getRequestParameterMap().get("name");
			System.err.println("name: "+name);
			//FileInputStream iou=new FileInputStream(link+name);
			System.err.println("link+name: "+link+name);
			File file = new File(link+name);
			context.getExternalContext().responseReset();
			context.getExternalContext().setResponseContentType(type);
			context.getExternalContext().setResponseHeader("Expires", "0");
			context.getExternalContext().setResponseHeader("Cache-Control", "must-revalidate, post-check=0, pre-check=0");
			context.getExternalContext().setResponseHeader("Pragma", "public");
			context.getExternalContext().setResponseHeader("Content-disposition", "attachment;filename=" +name);
			context.getExternalContext().setResponseContentLength((int) file.length());
			OutputStream out = context.getExternalContext().getResponseOutputStream();
			System.err.println("write befor baos");
			Files.copy(Paths.get(link+name), out);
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
	
	public void download() throws IOException {
		System.err.println("faces");
		FacesContext context = FacesContext.getCurrentInstance();
		String link = context.getExternalContext().getRequestParameterMap().get("lin");
			System.err.println("link: "+link);
			String type = context.getExternalContext().getRequestParameterMap().get("type");
			System.err.println("type: "+type);
			String name = context.getExternalContext().getRequestParameterMap().get("name");
			System.err.println("name: "+name);
		Faces.sendFile(new File(link+name), true);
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
}
