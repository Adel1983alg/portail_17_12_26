package dz.ba.portail.bean;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;

import org.primefaces.PrimeFaces;
import org.primefaces.model.file.UploadedFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import dz.ba.portail.model.DownloadFile;
import dz.ba.portail.model.MediaType;
import dz.ba.portail.model.Nature_Document;
import dz.ba.portail.model.Status;
import dz.ba.portail.service.FileDownloadService;
import dz.ba.portail.service.MailService;
import dz.ba.portail.service.MediaTypeService;
import dz.ba.portail.service.NatureDocService;

@Component
@ViewScoped
public class DownloadFileForm implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private FileDownloadService downloadService;

   
    //private NatureDocumentService natureService;
    @Autowired
    NatureDocService natureService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private List<DownloadFile> downloadFiles;
    private DownloadFile selectedFile;
    private DownloadFile newFile = new DownloadFile();

    private List<Nature_Document> natureDocuments;
    private UploadedFile uploadedFile;
    
 // The computed destination base path
    private String destinationPath;
    
    @Autowired
	MediaTypeService mediaTypeService;
    
    private List<MediaType> mediaTypes;
    
 // Option A: use this field if you choose to bind nature by code (recommended)
    private String selectedNatureCode;
    
    String pathAll=null, path_in_dest=null;
    
    private String mediaType;
    private String mediaTypeLabel;
    private boolean editing;
    private MailService mailService;
    
    

    
  //  private List<Status> statusList;

    public DownloadFileForm(MailService mailService) {
		super();
		this.mailService = mailService;
	}

	@PostConstruct
    public void init() {
        downloadFiles = downloadService.findAll();
        natureDocuments = natureService.getAllNatureDoc();
        mediaTypes = mediaTypeService.getAllMediaType();
     // Compute upload destination
        destinationPath = computeDestinationPath();
        editing = false;
        newFile = new DownloadFile();
       // statusList = Arrays.asList(Status.ACTIVER, Status.DESACTIVER);
    }

    public void openNew() {
        newFile = new DownloadFile();
        selectedNatureCode = null;
        uploadedFile = null;
        editing = false;
    }

    public void saveFile() {
        try {
        	boolean hasUpload = uploadedFile != null
                    && uploadedFile.getFileName() != null
                    && !uploadedFile.getFileName().trim().isEmpty()
                    && uploadedFile.getSize() > 0;
                    if (!editing && !hasUpload) {
                        FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, "Veuillez sélectionner un fichier à importer.", null));
                     // Prevent dialog from closing
                        PrimeFaces.current().ajax().addCallbackParam("keepDialogOpen", true);
                        return;
                    }
            if (hasUpload) {
                System.err.println("upload file not null");
            	String fileName = uploadedFile.getFileName();
                //String destPath = "/opt/portail/downloads/" + fileName; // adjust path
                String destPath = destinationPath + "/" + fileName;
                //Files.copy(uploadedFile.getInputStream(), Paths.get(destPath), StandardCopyOption.REPLACE_EXISTING);
                try (InputStream input = uploadedFile.getInputStream()) {
                    Files.copy(input, Paths.get(destPath), StandardCopyOption.REPLACE_EXISTING);
                }
                newFile.setPathFileDownload(pathAll);// (destPath);
                newFile.setNameFileDownload(fileName);
            }
            System.err.println("upload file null");
            // --- resolve nature if you used selectedNatureCode (option A) ---
            if (selectedNatureCode != null && !selectedNatureCode.isEmpty()) {
                Nature_Document n = natureService.findByCode(selectedNatureCode);
                newFile.setNatureDocument(n);
            }

            // ensure status
            if (newFile.getStatusFileDownload() == null) {
                newFile.setStatusFileDownload(Status.ACTIVER);
            }

            newFile.setStatusFileDownload(Status.ACTIVER);
            downloadService.save(newFile);
            //FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("File saved successfully"));
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Fichier enregistré avec succès", null));
            downloadFiles = downloadService.findAll();
            
         // reset dialog model if needed
            newFile = new DownloadFile();
            selectedNatureCode = null;
            uploadedFile = null;
            editing = false;
            
        } catch (IOException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erreur lors de l'enregistrement du fichier : ", e.getMessage()));
         //  Prevent dialog from closing
            PrimeFaces.current().ajax().addCallbackParam("keepDialogOpen", true);
        }
    }
    
    public String getMediaLabel(String mediaTypeCode) {
        if (mediaTypeCode == null) return "";
        if (mediaTypes == null) return mediaTypeCode;
        return mediaTypes.stream()
                .filter(t -> mediaTypeCode.equals(t.getMediaType()))
                .map(MediaType::getMediaTypeLabel)
                .findFirst()
                .orElse(mediaTypeCode);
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

        return pathAll + "/download";
    }

    /**
     * Called when clicking the edit (pencil) button.
     */
    public void setNewFile(DownloadFile f) {
        if (f != null) {
            this.newFile = new DownloadFile();
            this.newFile.setIdFileDownload(f.getIdFileDownload());
            this.newFile.setNameFileDownload(f.getNameFileDownload());
            this.newFile.setLabelFileDownload(f.getLabelFileDownload());
            this.newFile.setDescriptionFileDownload(f.getDescriptionFileDownload());
            //this.newFile.setTypeFileDownload(f.getTypeFileDownload());
            this.newFile.setPathFileDownload(f.getPathFileDownload());
            this.newFile.setNatureDocument(f.getNatureDocument());
            this.newFile.setStatusFileDownload(f.getStatusFileDownload());
            this.editing = true;
         // make sure media types list is loaded
            if (mediaTypes == null || mediaTypes.isEmpty()) {
                mediaTypes = mediaTypeService.getAllMediaType();
            }

            // ensure correct mapping: set the mediaType code that exists in the list
            if (f.getTypeFileDownload() != null) {
                String code = f.getTypeFileDownload().trim();
                boolean exists = mediaTypes.stream()
                        .anyMatch(mt -> mt.getMediaType().equals(code));
                if (exists) {
                    this.newFile.setTypeFileDownload(code);
                } else {
                    // fallback if media type no longer exists in DB
                    this.newFile.setTypeFileDownload(null);
                }
            }
        } else {
            this.newFile = new DownloadFile();
            this.editing = false;
        }
    }
    
    /**
     * Toggle ACTIVER/DESACTIVER
     */
    public void toggleStatus(DownloadFile f) {
        if (f == null) {
        	System.err.println("toggle file null");
        	return;
        }
        System.err.println("toggle");
        f.setStatusFileDownload(
                f.getStatusFileDownload() == Status.ACTIVER ? Status.DESACTIVER : Status.ACTIVER
        );
        downloadService.save(f);
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage("Statut modifié avec succès"));
        downloadFiles = downloadService.findAll();
    }

    public void deleteFile(DownloadFile df) {
        downloadService.delete(df);
        downloadFiles.remove(df);
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("File deleted"));
    }

    // getters & setters
    public List<DownloadFile> getDownloadFiles() { return downloadFiles; }
    public DownloadFile getSelectedFile() { return selectedFile; }
    public void setSelectedFile(DownloadFile selectedFile) { this.selectedFile = selectedFile; }
    public DownloadFile getNewFile() { return newFile; }
    //public void setNewFile(DownloadFile newFile) { this.newFile = newFile; }
    public List<Nature_Document> getNatureDocuments() { return natureDocuments; }
    public UploadedFile getUploadedFile() { return uploadedFile; }
    public void setUploadedFile(UploadedFile uploadedFile) { this.uploadedFile = uploadedFile; }

	public void setDownloadFiles(List<DownloadFile> downloadFiles) {
		this.downloadFiles = downloadFiles;
	}

	public void setNatureDocuments(List<Nature_Document> natureDocuments) {
		this.natureDocuments = natureDocuments;
	}

	public List<MediaType> getMediaTypes() {
		return mediaTypes;
	}

	public void setMediaTypes(List<MediaType> mediaTypes) {
		this.mediaTypes = mediaTypes;
	}

	public String getSelectedNatureCode() {
		return selectedNatureCode;
	}

	public void setSelectedNatureCode(String selectedNatureCode) {
		this.selectedNatureCode = selectedNatureCode;
	}

	public String getDestinationPath() {
		return destinationPath;
	}

	public void setDestinationPath(String destinationPath) {
		this.destinationPath = destinationPath;
	}

	public String getMediaType() {
		return mediaType;
	}

	public void setMediaType(String mediaType) {
		this.mediaType = mediaType;
	}

	public String getMediaTypeLabel() {
		return mediaTypeLabel;
	}

	public void setMediaTypeLabel(String mediaTypeLabel) {
		this.mediaTypeLabel = mediaTypeLabel;
	}

	public boolean isEditing() {
		return editing;
	}

	public void setEditing(boolean editing) {
		this.editing = editing;
	}
}
