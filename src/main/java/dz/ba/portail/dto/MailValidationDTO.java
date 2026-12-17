package dz.ba.portail.dto;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import dz.ba.portail.model.TableUpload;

public final class MailValidationDTO {

	// ── Core file/validation context ────────────────────────────────────────
    private final TableUpload tup;
    private final String      validation;         // "o" = validated, "r" = rejected
    private final String      messageAfter;       // body message text
    private final String      messageObjet;       // email subject suffix
    private final String      codeFileEvent;      // e.g. "ALC"

    // ── Mail routing flags ──────────────────────────────────────────────────
    private final String      mailParam;          // "o"/"n" — mail enabled flag
    private final String      emailFrom;          // sender address (email_address)
    private final String      emailValiderSender; // "o"/"n" — send TO uploader?

    // ── The 5 Recipient Sources ─────────────────────────────────────────────
    // 1. TO: uploader's direct personal email1 field
    private final String      userDirectEmail;    
    
    // 2. CC: emails linked to uploader via FK_USER
    private final Set<String> userEmails;         
    
    // 3, 4, 5. BCC: Internal Collaborators + File DB + Org DB
    private final Set<String> emailAddressTo1;    
    private final Set<String> fileEmails;         
    private final Set<String> orgEmails;          

    // ── Display/logging context ─────────────────────────────────────────────
    private final String      cachedBank;
    private final String      userName;

    public MailValidationDTO(
            TableUpload tup, String validation, String messageAfter, String messageObjet,
            String codeFileEvent, String mailParam, String emailFrom, String emailValiderSender,
            String userDirectEmail, 
            Set<String> userEmails, Set<String> emailAddressTo1, 
            Set<String> fileEmails, Set<String> orgEmails,
            String cachedBank, String userName) {

        this.tup                = tup;
        this.validation         = validation;
        this.messageAfter       = messageAfter;
        this.messageObjet       = messageObjet;
        this.codeFileEvent      = codeFileEvent;
        this.mailParam          = mailParam;
        this.emailFrom          = emailFrom;
        this.emailValiderSender = emailValiderSender;
        
        // Raw string from DB (might contain multiple separated by ;)
        this.userDirectEmail    = userDirectEmail; 
        
        // Defensive copies — immutable after construction
        this.userEmails         = userEmails      != null ? new HashSet<>(userEmails)      : Collections.emptySet();
        this.emailAddressTo1    = emailAddressTo1 != null ? new HashSet<>(emailAddressTo1) : Collections.emptySet();
        this.fileEmails         = fileEmails      != null ? new HashSet<>(fileEmails)      : Collections.emptySet();
        this.orgEmails          = orgEmails       != null ? new HashSet<>(orgEmails)       : Collections.emptySet();
        
        this.cachedBank         = cachedBank;
        this.userName           = userName;
    }

    // ── Getters ─────────────────────────────────────────────────────────────
    public TableUpload getTup()                { return tup; }
    public String      getValidation()         { return validation; }
    public String      getMessageAfter()       { return messageAfter; }
    public String      getMessageObjet()       { return messageObjet; }
    public String      getCodeFileEvent()      { return codeFileEvent; }
    public String      getMailParam()          { return mailParam; }
    public String      getEmailFrom()          { return emailFrom; }
    public String      getEmailValiderSender() { return emailValiderSender; }
    public String      getUserDirectEmail()    { return userDirectEmail; }
    public Set<String> getUserEmails()         { return userEmails; }
    public Set<String> getEmailAddressTo1()    { return emailAddressTo1; }
    public Set<String> getFileEmails()         { return fileEmails; }
    public Set<String> getOrgEmails()          { return orgEmails; }
    public String      getCachedBank()         { return cachedBank; }
    public String      getUserName()           { return userName; }
}