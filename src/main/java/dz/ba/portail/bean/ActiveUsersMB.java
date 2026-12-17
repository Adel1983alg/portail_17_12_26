package dz.ba.portail.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;

import dz.ba.portail.SessionTrackerListener;
import dz.ba.portail.dto.ActiveUserDTO;
import dz.ba.portail.dto.UserPrincipal;

@Named
@ViewScoped
public class ActiveUsersMB implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(ActiveUsersMB.class);

    @Autowired
    private SessionRegistry sessionRegistry;

    private List<ActiveUserDTO> activeUsers;
    
 // ADD these fields
  // removed because if we change to 30min  private static final int SESSION_TIMEOUT_MINUTES = 20; // must match web.xml
    
 // ADD this field:
    private int sessionTimeoutMinutes = 20; // fallback default, overwritten in refreshUsers()

    private long countActive;
    private long countInactive;
    private long countZombie;
    private long countExpired;
    private int  totalHttpSessions;

    @PostConstruct
    public void init() {
        refreshUsers();
    }

 // UPDATE refreshUsers() — change getAllSessions(principal, false) to true
 // and add the counter computation at the end
    public void refreshUsers() {
        activeUsers = new ArrayList<>();
        
     // READ timeout live from the current HttpSession (same source as your p:idleMonitor)
        // session.getMaxInactiveInterval() returns seconds → convert to minutes
        try {
            HttpSession httpSession = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            if (httpSession != null) {
                // getMaxInactiveInterval() = seconds, same value web.xml <session-timeout> × 60
            	int rawSeconds = httpSession.getMaxInactiveInterval();
                // rawSeconds = -1 means "never expire" (misconfigured server) → fallback
                if (rawSeconds > 0) {
                    sessionTimeoutMinutes = rawSeconds / 60;
                }
                // if rawSeconds == 0 or -1 → keep the fallback default (20)

                // removed 05/06/26 sessionTimeoutMinutes = httpSession.getMaxInactiveInterval() / 60;
            }
        } catch (Exception e) {
            LOGGER.warn("Cannot read session timeout from HttpSession, using fallback: {}min", sessionTimeoutMinutes);
        }
        
     // ── 2. Build the list ────────────────────────────────────────────────────
        List<Object> principals;
        try {
            principals = sessionRegistry.getAllPrincipals();
        } catch (Exception e) {
            LOGGER.error("SessionRegistry.getAllPrincipals() failed", e);
            principals = Collections.emptyList();
        }
        for (Object principal : principals) {
        	if (principal == null) continue; // ← NPE guard
        	String username;
            String bankName = "";  // bonus — you can show this in the table too
            if (principal instanceof UserPrincipal) {
                // Your custom principal — this is the normal case in your app
            	UserPrincipal up = (UserPrincipal) principal;
                username = up.getUsername()  != null ? up.getUsername()  : "?";
                bankName = up.getBankName()  != null ? up.getBankName()  : "";

            } else
            if (principal instanceof UserDetails) {
            	// Standard Spring Security UserDetails (fallback, e.g. OAuth or other providers)
            	String u = ((UserDetails) principal).getUsername();
                username = u != null ? u : "?";
            } else {
                username = principal.toString();
                LOGGER.warn("Unknown principal type in SessionRegistry: {}", principal.getClass().getName());
            }

            // false = inclure uniquement les sessions non-expirées
         // removed 05/06/26 for null possibility    List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal,true); // was false); , removed 05/06/26 
         // ── Get sessions for this principal ──────────────────────────────
            List<SessionInformation> sessions;
            try {
                // true = include expired sessions (to detect zombies)
                sessions = sessionRegistry.getAllSessions(principal, true);
            } catch (Exception e) {
                LOGGER.warn("getAllSessions failed for principal: {}", username, e);
                sessions = Collections.emptyList();
            }

            if (sessions == null || sessions.isEmpty()) continue; // ← NPE guard
            for (SessionInformation sessionInfo : sessions) {
                // removed 05/06/26 activeUsers.add(new ActiveUserDTO(    username,  sessionInfo.getSessionId(),  sessionInfo.getLastRequest(), sessionInfo.isExpired(),       sessionTimeoutMinutes ));  // ← pass the live value read above                
            	// getLastRequest() CAN return null if session just started
                Date lastRequest = sessionInfo.getLastRequest();
                if (lastRequest == null) {
                    lastRequest = new Date(); // treat "just now" as fallback
                }

                // getSessionId() should never be null but guard anyway
                String sessionId = sessionInfo.getSessionId();
                if (sessionId == null || sessionId.isEmpty()) {
                    LOGGER.warn("Skipping SessionInformation with null sessionId for user: {}", username);
                    continue;
                }
	            
                try {
                        ActiveUserDTO dto = new ActiveUserDTO(
	                	    username, sessionInfo.getSessionId(), sessionInfo.getLastRequest(),
	                	    sessionInfo.isExpired(), sessionTimeoutMinutes);
	                	dto.setBankName(bankName);  // ← set it
	                	// Set session age from our listener map
	                    dto.setSessionAgeMinutes( SessionTrackerListener.getSessionAgeMinutes(sessionInfo.getSessionId())  );
                	activeUsers.add(dto);
	            } catch (Exception e) {
	                LOGGER.warn("Failed to build ActiveUserDTO for user={} sessionId={}",
	                    username, sessionId, e);
	            }
            
            }
        }
        
        // Trier par date de dernière activité (le plus récent en premier)
       // removed 05/06/26  activeUsers.sort((u1, u2) -> u2.getLastRequestTime().compareTo(u1.getLastRequestTime()));
        
     // Sort: non-expired first, then most recent activity first
        // ── 4. Summary counters — stream is safe since list is never null ────────
        // activeUsers is initialized as new ArrayList<>() above → never null
        // Each DTO is guaranteed non-null (we used continue guards above)
        // getInactiveMinutes() returns 0 if lastRequest was null (see DTO below)

        countActive = activeUsers.stream()
            .filter(u -> !u.isExpired() && u.getInactiveMinutes() < 5)
            .count();

        countInactive = activeUsers.stream()
            .filter(u -> !u.isExpired()
                      && u.getInactiveMinutes() >= 5
                      && u.getInactiveMinutes() < sessionTimeoutMinutes)
            .count();

        countZombie = activeUsers.stream()
            .filter(u -> !u.isExpired()
                      && u.getInactiveMinutes() >= sessionTimeoutMinutes)
            .count();

        countExpired = activeUsers.stream()
            .filter(ActiveUserDTO::isExpired)
            .count();

        // ── 5. HTTP session count from listener ──────────────────────────────────
        try {
            totalHttpSessions = SessionTrackerListener.getActiveSessions();
        } catch (Exception e) {
            LOGGER.warn("SessionTrackerListener.getActiveSessions() failed", e);
            totalHttpSessions = -1; // show as "N/A" in xhtml
        }

        LOGGER.info("refreshUsers done: total={} active={} inactive={} zombie={} expired={} httpSessions={}",
            activeUsers.size(), countActive, countInactive,
            countZombie, countExpired, totalHttpSessions);

       // removed 05/06/26  totalHttpSessions = SessionTrackerListener.getActiveSessions();

    }

    public void kickUser(String sessionId) {
        SessionInformation sessionInfo = sessionRegistry.getSessionInformation(sessionId);
        if (sessionInfo != null) {
            sessionInfo.expireNow();
            addMessage(FacesMessage.SEVERITY_INFO, "Succès", "La session a été expirée. L'utilisateur sera déconnecté à sa prochaine action.");
            LOGGER.info("Admin a forcé la déconnexion de la session: {}", sessionId);
        } else {
            addMessage(FacesMessage.SEVERITY_WARN, "Attention", "Session introuvable ou déjà expirée.");
        }
        refreshUsers();
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }
    
 // ADD: purge zombie/expired session from Spring registry
    public void removeStaleSession(String sessionId) {
        SessionInformation si = sessionRegistry.getSessionInformation(sessionId);
        if (si != null) {
            si.expireNow();
            addMessage(FacesMessage.SEVERITY_INFO,
                "Session purgée", "Session zombie supprimée du registre : " + sessionId);
            LOGGER.info("Admin purgé session zombie : {}", sessionId);
        }
        refreshUsers();
    }

    // ADD getters for the badge bar
    public long getCountActive()       { return countActive; }
    public long getCountInactive()     { return countInactive; }
    public long getCountZombie()       { return countZombie; }
    public long getCountExpired()      { return countExpired; }
    public int  getTotalHttpSessions() { return totalHttpSessions; }

    public List<ActiveUserDTO> getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(List<ActiveUserDTO> activeUsers) {
        this.activeUsers = activeUsers;
    }

	public int getSessionTimeoutMinutes() {
		return sessionTimeoutMinutes;
	}
}
