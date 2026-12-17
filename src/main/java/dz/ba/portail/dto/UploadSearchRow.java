package dz.ba.portail.dto;

import java.time.LocalDate;

/** Ligne légère pour la recherche dans l'agenda — jamais d'entité JPA hydratée. */
public class UploadSearchRow {
    private final Long id;            // t.numUpload  -> devient data-eid de la pastille
    private final LocalDate dateUpload;
    private final String filename;    // nom original téléversé (titre de la pastille)
    private final String newFilename; // codification ACA_001_08072026_001.xlsx
    private final Integer envoi;      // id de la table Files
    private final String dest;        // t.orgDestinataire (filtre de visibilité)
    private final String filesname;   // Files.filesname  « Repartition des avoirs… »
    private final String codeFile;    // Files.codeFile   « ACA »

    public UploadSearchRow(Long id, LocalDate dateUpload, String filename, String newFilename,
                           Integer envoi, String dest, String filesname, String codeFile) {
        this.id = id;
        this.dateUpload = dateUpload;
        this.filename = filename;
        this.newFilename = newFilename;
        this.envoi = envoi;
        this.dest = dest;
        this.filesname = filesname;
        this.codeFile = codeFile;
    }

    public Long getId()             { return id; }
    public LocalDate getDateUpload(){ return dateUpload; }
    public String getFilename()     { return filename; }
    public String getNewFilename()  { return newFilename; }
    public Integer getEnvoi()       { return envoi; }
    public String getDest()         { return dest; }
    public String getFilesname()    { return filesname; }
    public String getCodeFile()     { return codeFile; }
}