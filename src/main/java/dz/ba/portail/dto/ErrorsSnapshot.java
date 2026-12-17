package dz.ba.portail.dto;

import java.time.LocalDateTime;
import java.util.List;

import dz.ba.portail.model.ALC_XSD_Errors;

import java.io.Serializable;
//import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
//import java.util.List;

/**
 * Copie immuable de ALC_XSD_Errors pour passage aux threads @Async.
 * POJO pur - aucune annotation JPA, jamais modifié par Hibernate.
 */
public class ErrorsSnapshot implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long      numUpload;
    private final Long      idDeclaration;
    private final String    bank;
    private final String    username;
    private final LocalDateTime timeUpload;
    private final String    filename;
    private final String    newFilename;
    private final int       envoi;
    private final String    description;
    private final int       nbrBeneficiaire;
    private final List<String> errors; // copie défensive — Java 8

    /**
     * @param source l'entity ALC_XSD_Errors déjà configuré (avant saveErrorSync)
     * @param errors la liste allErrors locale du controller (source de vérité)
     */
    public ErrorsSnapshot(ALC_XSD_Errors source, List<String> errors) {
        this.numUpload       = source.getNumUpload();
        this.idDeclaration   = source.getIdDeclaration();
        this.bank            = source.getBank();
        this.username        = source.getUsername();
        this.timeUpload      = source.getTimeUpload();
        this.filename        = source.getFilename();
        this.newFilename     = source.getNewFilename();
        this.envoi           = source.getEnvoi();
        this.description     = source.getDescription();
        this.nbrBeneficiaire = source.getNbrBeneficiaire();
        // Java 8 : copie profonde dans une nouvelle ArrayList, puis rendue non-modifiable
        this.errors = Collections.unmodifiableList(new ArrayList<>(errors));
    }

    public Long         getNumUpload()        { return numUpload; }
    public Long         getIdDeclaration()    { return idDeclaration; }
    public String       getBank()             { return bank; }
    public String       getUsername()         { return username; }
    public LocalDateTime getTimeUpload()      { return timeUpload; }
    public String       getFilename()         { return filename; }
    public String       getNewFilename()      { return newFilename; }
    public int          getEnvoi()            { return envoi; }
    public String       getDescription()      { return description; }
    public int          getNbrBeneficiaire()  { return nbrBeneficiaire; }
    public List<String> getErrors()           { return errors; }

    // Pour les logs
    @Override
    public String toString() {
        return "ErrorsSnapshot{id=" + idDeclaration +
               ", errors=" + (errors != null ? errors.size() : 0) + "}";
    }
}