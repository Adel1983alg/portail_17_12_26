package dz.ba.portail.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple data-transfer object used by UserSessionService to return all
 * user-related data fetched inside a SINGLE short-lived @Transactional
 * method.
 *
 * WHY THIS EXISTS:
 * Before this refactor, SessionMB.init() made 4–5 independent calls to
 * different services.  Each call opened its own Hibernate/JDBC transaction,
 * which means 4–5 connections were borrowed from the HikariCP pool and held
 * sequentially (or even concurrently) during bean initialisation.
 * With 20 users logging in at roughly the same time that can easily
 * exhaust a pool sized at the default 10.
 *
 * Now UserSessionService.loadFullUserData() wraps everything in ONE
 * @Transactional(readOnly = true) method, so only ONE connection is
 * borrowed from the pool and it is returned as soon as the method exits.
 */

public class UserFullData {

	private Organisme organisme;
    private User      user;
    private List<DownloadFile> downloadFiles = new ArrayList<>();
	public Organisme getOrganisme() {
		return organisme;
	}
	public void setOrganisme(Organisme organisme) {
		this.organisme = organisme;
	}
	public User getUser() {
		return user;
	}
	public void setUser(User user) {
		this.user = user;
	}
	public List<DownloadFile> getDownloadFiles() {
		return downloadFiles;
	}
	public void setDownloadFiles(List<DownloadFile> downloadFiles) {
		this.downloadFiles = downloadFiles;
	}
}
