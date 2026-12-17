package dz.ba.portail;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebListener
public class SessionTrackerListener implements HttpSessionListener {

	private static final Logger LOGGER =     LoggerFactory.getLogger(SessionTrackerListener.class);
    private static final AtomicInteger ACTIVE = new AtomicInteger(0);

    // NEW: store creation time per session ID
    private static final java.util.concurrent.ConcurrentHashMap<String, Long>
        SESSION_CREATION_TIMES = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        //ACTIVE.incrementAndGet();
        // Store creation time at the moment the session is born
        //SESSION_CREATION_TIMES.put(        event.getSession().getId(),       System.currentTimeMillis()    );
        
        String id = event.getSession().getId();
        int count = ACTIVE.incrementAndGet();
        SESSION_CREATION_TIMES.put(id, System.currentTimeMillis());
        LOGGER.debug("Session CREATED  id={}  active={}", id, count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        //ACTIVE.decrementAndGet();
        //SESSION_CREATION_TIMES.remove(event.getSession().getId()); // cleanup
        
        String id = event.getSession().getId();
        int count = ACTIVE.decrementAndGet();
        SESSION_CREATION_TIMES.remove(id);
        LOGGER.debug("Session DESTROYED id={}  active={}", id, count);
    }

    /** Raw HTTP session count (all sessions, not just authenticated) */
    public static int getActiveSessions() {
        return ACTIVE.get();
    }
    
    
    

    /**
     * Returns session age in minutes, or -1 if session ID not tracked
     * (e.g. server restart, session predates this listener)
     */
    
 // Java 8 safe
    public static long getSessionAgeMinutesold_1(String sessionId) {
        Long created = SESSION_CREATION_TIMES.get(sessionId);
        if (created == null) return -1L;
        long diffMs = System.currentTimeMillis() - created;
        return Math.max(0L, diffMs / 60_000L);
    }
    /**
     * Age of a session in minutes since it was created.
     * Returns -1 if the session was created before this listener started
     * (e.g. after a hot redeploy without server restart).
     */
    public static long getSessionAgeMinutes(String sessionId) {
        if (sessionId == null) return -1L;
        Long created = SESSION_CREATION_TIMES.get(sessionId);
        if (created == null) return -1L;
        long diffMs = System.currentTimeMillis() - created;
        return Math.max(0L, diffMs / 60_000L);
    }
    public static long getSessionAgeMinutes_old(String sessionId) {
        Long created = SESSION_CREATION_TIMES.get(sessionId);
        if (created == null) return -1L;
        return Duration.between(
            Instant.ofEpochMilli(created), Instant.now()
        ).toMinutes();
    }
}
