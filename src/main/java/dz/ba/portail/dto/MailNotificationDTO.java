package dz.ba.portail.dto;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class MailNotificationDTO {

    // ── Core routing ─────────────────────────────────────────────────────────
    private final String      mail;             // "o"/"n" — global mail flag
    private final String      emailFrom;        // sender (email_address)
    private final String      emailAddressTo1;  // raw BCC string (internal collaborators)
    private final String      adminOnly;        // "o" = BCC-only mode

    // ── User context ─────────────────────────────────────────────────────────
    private final String      currentUser;
    private final String      emailUser;        // TO recipient (single address or "n")

    // ── Email content ────────────────────────────────────────────────────────
    private final String      emailBody;
    private final String      emailSubject;

    // ── Pre-resolved DB sets ──────────────────────────────────────────────────
    private final Set<String> fileEmails;       // CC — already resolved in bean
    private final Set<String> userEmails;       // CC — already resolved in bean
    private final Set<String> orgEmails;        // BCC — already resolved in bean

    // ── Tracking ─────────────────────────────────────────────────────────────
    private final String      trackingId;
    
 // ── File context (for logging only) ──────────────────────────────────────
    private final String fileName;   // fuzzyFileSelected.getFilename()
    private final String fileCode;   // fuzzyFileSelected.getCodeFile()

    public MailNotificationDTO(
            String      mail,
            String      emailFrom,
            String      emailAddressTo1,
            String      adminOnly,
            String      currentUser,
            String      emailUser,
            String      emailBody,
            String      emailSubject,
            Set<String> fileEmails,
            Set<String> userEmails,
            Set<String> orgEmails,
            String      trackingId,
            String fileName,
            String fileCode) {

        this.mail            = mail;
        this.emailFrom       = emailFrom;
        this.emailAddressTo1 = emailAddressTo1;
        this.adminOnly       = adminOnly;
        this.currentUser     = currentUser;
        this.emailUser       = emailUser;
        this.emailBody       = emailBody;
        this.emailSubject    = emailSubject;
        this.fileEmails      = fileEmails != null ? new HashSet<>(fileEmails)  : Collections.emptySet();
        this.userEmails      = userEmails != null ? new HashSet<>(userEmails)  : Collections.emptySet();
        this.orgEmails       = orgEmails  != null ? new HashSet<>(orgEmails)   : Collections.emptySet();
        this.trackingId      = trackingId;
        this.fileName=fileName;
        this.fileCode=fileCode;
    }

    public String      getMail()            { return mail; }
    public String      getEmailFrom()       { return emailFrom; }
    public String      getEmailAddressTo1() { return emailAddressTo1; }
    public String      getAdminOnly()       { return adminOnly; }
    public String      getCurrentUser()     { return currentUser; }
    public String      getEmailUser()       { return emailUser; }
    public String      getEmailBody()       { return emailBody; }
    public String      getEmailSubject()    { return emailSubject; }
    public Set<String> getFileEmails()      { return fileEmails; }
    public Set<String> getUserEmails()      { return userEmails; }
    public Set<String> getOrgEmails()       { return orgEmails; }
    public String      getTrackingId()      { return trackingId; }

	public String getFileName() {
		return fileName;
	}

	public String getFileCode() {
		return fileCode;
	}
}
