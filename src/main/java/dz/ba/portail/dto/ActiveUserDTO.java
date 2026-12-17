package dz.ba.portail.dto;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

public class ActiveUserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String sessionId;
    private Date lastRequestTime;
    private boolean expired;
    
   
    
    
 // NEW fields
    // ── NEW fields ───────────────────────────────────────────────────────────
    /** Minutes since lastRequest — computed at construction time */
   
    private long    inactiveMinutes;   // minutes since lastRequest
   // private long    sessionAgeMinutes; // minutes since session was created (if available)
    private long sessionAgeMinutes = -1; // -1 = unknown (server restart / not tracked) minutes since session was created (if available)

    public long getSessionAgeMinutes()         { return sessionAgeMinutes; }
    public void setSessionAgeMinutes(long v)   { this.sessionAgeMinutes = v; }
    // Status text for the UI (e.g., "Actif", "Inactif")
    private String  statusText;        // "Actif", "Inactif", "Très inactif", "EXPIRÉ"
    private String  statusColor;       // CSS rgba color
    
 // Add field:
    private int timeoutMinutes = 20; // fallback, overwritten by constructor
 // In ActiveUserDTO — add field:
    private String bankName = "";


    public ActiveUserDTO() {
    }

    public ActiveUserDTO(String username, String sessionId, Date lastRequestTime, boolean expired) {
        this.username = username;
        this.sessionId = sessionId;
        this.lastRequestTime = lastRequestTime;
        this.expired = expired;
        computeInactiveMinutes();   // NEW — compute before calculateStatus
        calculateStatus();
    }
    
 // New constructor — add timeoutMinutes:
    public ActiveUserDTO(String username, String sessionId,
                         Date lastRequestTime, boolean expired,
                         int timeoutMinutes) {
        this.username        = username;
        this.sessionId       = sessionId;
        this.lastRequestTime = lastRequestTime;
        this.expired         = expired;
        this.timeoutMinutes  = timeoutMinutes;  // store it
        computeInactiveMinutes();
        calculateStatus();
    }
    
    // ── NEW: compute inactiveMinutes ─────────────────────────────────────────
    private void computeInactiveMinutes() {
		/*
		 * if (lastRequestTime != null) { this.inactiveMinutes = Duration.between(
		 * lastRequestTime.toInstant(), Instant.now() ).toMinutes(); }
		 */
    	 if (lastRequestTime == null) {
    	        this.inactiveMinutes = 0; // treated as "just active"
    	        return;
    	    }
    	    long diffMs = System.currentTimeMillis() - lastRequestTime.getTime();
    	    // diffMs can theoretically be negative if server clock skew → floor at 0
    	    this.inactiveMinutes = Math.max(0, diffMs / 60_000L);
    }
    
	/*
	 * // ─── Constructor ─────────────────────────────────────────────────────────
	 * public ActiveUserDTO(String username, String sessionId, Date lastRequestTime,
	 * boolean expired) { this.username = username; this.sessionId = sessionId;
	 * this.lastRequestTime = lastRequestTime; this.expired = expired;
	 * 
	 * // Compute derived fields immediately if (lastRequestTime != null) {
	 * this.inactiveMinutes = Duration.between( lastRequestTime.toInstant(),
	 * Instant.now() ).toMinutes(); }
	 * 
	 * computeStatus(); }
	 */

    private void computeStatus() {
        if (expired) {
            this.statusText  = "EXPIRÉ";
            this.statusColor = "rgba(108,117,125,0.85)";   // grey
            return;
        }
        if (inactiveMinutes < 5) {
            this.statusText  = "Actif";
            this.statusColor = "rgba(40,167,69,0.85)";     // green
        } else if (inactiveMinutes < 30) {
            this.statusText  = "Inactif";
            this.statusColor = "rgba(255,193,7,0.85)";     // yellow
        } else {
            this.statusText  = "Très inactif";
            this.statusColor = "rgba(220,53,69,0.85)";     // red — zombie session!
        }
    }
    
    // added 05/06/26 
    private void calculateStatus() {
        if (expired) {
            this.statusText  = "Expirée";
            this.statusColor = "rgba(108,117,125,0.85)";  // grey (was red — grey is better: expired ≠ error)
            return;
        }

        // inactiveMinutes already computed by computeInactiveMinutes()
        if (inactiveMinutes < 5) {
            this.statusText  = "Actif";
            this.statusColor = "rgba(76,175,80,0.8)";     // green — keep yours

        } else if (inactiveMinutes < timeoutMinutes) {  // was static 20
            // between 5 min and session timeout (20 min web.xml) → normal inactivity
            this.statusText  = "Inactif (" + inactiveMinutes + " min)";
            this.statusColor = "rgba(255,193,7,0.8)";     // orange — keep yours

        } else {
            // > 20 min = past web.xml timeout → this session should be dead
            // If you see this AFTER adding HttpSessionEventPublisher → real zombie
            this.statusText  = "Zombie (" + inactiveMinutes + " min)";
            this.statusColor = "rgba(220,53,69,0.85)";    // red — NEW tier
        }
    }

    private void calculateStatus_old() {
        if (expired) {
            this.statusText = "Expirée";
            this.statusColor = "rgba(244,67,54,0.8)"; // Rouge
        } else {
            long idleTimeMs = System.currentTimeMillis() - lastRequestTime.getTime();
            if (idleTimeMs > 300000) { // 5 minutes d'inactivité
                this.statusText = "Inactif (" + (idleTimeMs / 60000) + " min)";
                this.statusColor = "rgba(255,193,7,0.8)"; // Orange
            } else {
                this.statusText = "Actif";
                this.statusColor = "rgba(76,175,80,0.8)"; // Vert
            }
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Date getLastRequestTime() {
        return lastRequestTime;
    }

    public void setLastRequestTime(Date lastRequestTime) {
        this.lastRequestTime = lastRequestTime;
        computeInactiveMinutes();  // ADD this call 05/06/26 
        calculateStatus();
    }

    public boolean isExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
        calculateStatus();
    }

    public String getStatusText() {
        return statusText;
    }

    public String getStatusColor() {
        return statusColor;
    }

	

	public void setInactiveMinutes(long inactiveMinutes) {
		this.inactiveMinutes = inactiveMinutes;
	}

	
	
	// NEW getter — needed by the xhtml for the "Inactif (min)" column
    public long    getInactiveMinutes() { return inactiveMinutes; }

	public int getTimeoutMinutes() {
		return timeoutMinutes;
	}
	
	// Add a second constructor or add bankName as optional via setter:
	public void setBankName(String v) { this.bankName = v; }
	public String getBankName()       { return bankName; }

	/* removed 05/06/26 
	 * public void setStatusText(String statusText) { this.statusText = statusText;
	 * }
	 * 
	 * public void setStatusColor(String statusColor) { this.statusColor =
	 * statusColor; }
	 */
}
