package dz.ba.portail.bean;

//import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
//import java.sql.ResultSet;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.List;
import java.util.Locale;
//import java.util.Map;
//import java.util.Set;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.SessionScoped;
import javax.faces.application.FacesMessage;
//import javax.faces.application.ViewExpiredException;
//import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
//import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import javax.servlet.http.HttpSession;

//import org.apache.commons.collections4.map.HashedMap;
//import org.hibernate.SessionException;
//import org.hibernate.annotations.Proxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.ApplicationListener;
//import org.springframework.data.domain.Example;
//import org.springframework.data.domain.Page;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.session.SessionInformation;
//import org.springframework.security.web.session.InvalidSessionAccessDeniedHandler;
//import org.springframework.security.web.util.RedirectUrlBuilder;
//import org.springframework.stereotype.Component;

import dz.ba.portail.CaptchaAuthenticationDetails;
//import dz.ba.portail.model.AjaxAwareAuthenticationEntryPoint;
//import dz.ba.portail.model.DownloadFile;
//import dz.ba.portail.model.Files;
//import dz.ba.portail.model.Organisme;
//import dz.ba.portail.model.Status;
//import dz.ba.portail.model.User;
//import dz.ba.portail.model.UserFullData;
//import dz.ba.portail.repo.OrganismeDownload;
//import dz.ba.portail.service.FileDownloadService;
//import dz.ba.portail.service.OrganismeService;
//import dz.ba.portail.service.UserSercvice;
import dz.ba.portail.service.UserSessionService;
import dz.ba.portail.util.EmailParameterCache;
import dz.ba.portail.util.UserSessionData;

 @Named
//@ViewScoped
// removed 24/03/26 @Component
@SessionScoped
public class SessionMB   implements Serializable  {

	private static final Logger LOGGER= LoggerFactory.getLogger(SessionMB.class);

	/**
	 * 
	 */
	private static final long serialVersionUID = 7873494864790053625L;
	private String currentUser;
	private String loca= "fr";
	private String image_small;
	private String image_large;
	private String id_organisme;
	private String code_organisme;
	private String org_abreviation;
	private String passDefault;
	private String userDirection;
	private String emailUser;
	private String chat;
	
	private int nbrFileToDown;
	private String userDirectionId;
	
	// removed 24/02/26 private Organisme o;
	
	@Autowired
    private EmailParameterCache parameterCache;

	/**
     * Fetches organisme + user + downloadFiles in ONE @Transactional call.
     */
    @Autowired
    private UserSessionService userSessionService;

	/*  removed 22/02/26 
	 * 
	 * @Autowired UserSercvice uService;
	 * 
	 * @Autowired OrganismeService oService;
	 * 
	 * @Autowired FileDownloadService fdService;
	 * 
	 * @Autowired JdbcTemplate jdbcTemplate;
	 */
	
	// removed 24/02/26 List<DownloadFile> liDownFiles=new ArrayList<DownloadFile>();
    @PreDestroy
    public void destroy() {
        //System.err.println("sessionMB pre destroy");
    	LOGGER.info("SessionMB destroyed for user: {}", currentUser);
    	// removed 04/06/26   MDC.remove("UserName");
    	// removed 04/06/26   MDC.remove("BankName");
       // removed 24/05/26  MDC.remove("UserFileKey");  // add this
    }
	
	@PostConstruct
	public void init() throws AuthenticationException{
	 try {
		 // removed 24/05/26 System.err.println("session mb post construct");
		
		
		 SecurityContext context = SecurityContextHolder.getContext();
	        if (context == null || context.getAuthentication() == null) {
	            // removed 24/05/26 System.err.println("context null");
	            currentUser = "anonymousUser";
	            LOGGER.info("SessionMB.init(): Context OR Authentication is null — skipping.");
	             return; // ← THIS WAS MISSING  added 25/05/26 
	        }else {
	        	 Authentication authentication = context.getAuthentication();
					/*
					 * if (authentication == null) { System.err.println("auth null");
					 * LOGGER.info("SessionMB.init(): Authentication is null — skipping."); }else {
					 */
	        		 // removed 24/05/26 System.err.println("auth not null");	        		 
	        		 currentUser = authentication.getName();
	        		// ── STAGE 1: UserName is known NOW — set it immediately ──────────
					/*
					 * MDC.put("BankName", org_abreviation); MDC.put("UserName", currentUser);
					 */
	        			// removed 24/05/26 System.err.println("session mb current: "+currentUser);
	        			LOGGER.info("SessionMB.init() for user: {}", currentUser);
							       			  
	       			 // System.setProperty("UserName", currentUser);  // removed 8/7/25
	       			  
	       			//  MDC.put("BankName", org_abreviation);
	       			//MDC.put("UserName", currentUser);  // *****************************removed  8/7/25
	       			
	        			HttpServletRequest request= (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
	           		// HttpServletResponse response= (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();
	           		 String ajaxHeader = ((HttpServletRequest) request).getHeader("X-Requested-With");
	           	        //System.err.println("ds session mb ajac header: "+ajaxHeader);
	           		
	           	     if ("anonymousUser".equalsIgnoreCase(currentUser)) {
	                    // removed 24/05/26  System.err.println("sessionMB anonymous");
	           	    	 LOGGER.info("Anonymous user — skipping DB load.");
	                    return;   //  added 08/03/26 
	                 	           			 //new AjaxAwareAuthenticationEntryPoint("login.xhtml");
	           			
							// last change response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ajax Request Denied");
						
	           		 }

	        	  // }
	        }  

			// removed 24/05/26 System.err.println("after anony");
					
			Object obj1= SecurityContextHolder.getContext().getAuthentication().getDetails();
			
			if(obj1==null) {
				// removed 24/05/26 System.err.println("get datail session mb is null");
			}
			
			if(obj1 instanceof CaptchaAuthenticationDetails) {
				CaptchaAuthenticationDetails captchaDetails = (CaptchaAuthenticationDetails) obj1;
				// removed 24/05/26 System.err.println("loca session MB captchaDetails: "+captchaDetails.getLoc());
				loca=captchaDetails.getLoc(); 
				// Sécurité : si le paramètre caché n'est pas passé ou est vide added 31/03/26
				if (loca == null || loca.isEmpty()) {
				    // removed 24/05/26 System.err.println("Attention: loc est null, affectation de 'fr' par défaut");
				    loca = "fr"; 
				}
				// removed 24/05/26 System.err.println("before FacesContext");
				FacesContext fc = FacesContext.getCurrentInstance();
				// removed 24/05/26 System.err.println("after FacesContext");
				if (fc != null && fc.getViewRoot() != null) { // added getviewroot not null le 31/03/26 
				   // removed 24/05/26  System.err.println("fc not null");
					fc.getViewRoot().setLocale(new Locale(loca));
				    
				}else {
					// removed 24/05/26 System.err.println("fc null");
				}
				 // removed 30/03/26 FacesContext.getCurrentInstance().getViewRoot().setLocale(new Locale(loca));
				
				LOGGER.info("Object is Instance of Captcha Authentication Details for user: "+currentUser);
				 //o=oService.getOrganismeByUsername(currentUser); // change 25/7/21
				LOGGER.info("Language is: "+loca);	
				
				
				// ── 3. Read "chat" param from CACHE — zero SQL ──────────────────
	            //    Previously this was an inline jdbcTemplate.query() call that
	            //    opened an extra pool connection on every login.
	            chat = parameterCache.getOrDefault("chat", "");
// removed 24/05/26 System.err.println("sesion mb, chat: "+chat);
	            // ── 4. Load organisme + user + files — ONE DB connection ─────────
	            //    UserSessionService wraps all three repository calls in a single
	            //    @Transactional(readOnly=true) method.
	           
// System.err.println("before loadSessionData");
	            UserSessionData data = userSessionService.loadSessionData(currentUser);
	        //    System.err.println("after loadSessionData");
	            if (data == null) {
	               // return;
	            //	System.err.println("sesion mb data est null");
	            	LOGGER.info("Session MB, UserSessionData data = userSessionService.loadSessionData(currentUser) is null");
	            	return;
	            }

	            if (data != null) {
	           // 	System.err.println("sessionMB data current user: "+data.getCurrentUser());
	            //	System.err.println("sessionMB current user: "+currentUser);
	            	if(data.getCurrentUser().equals(currentUser)) {
	            		// System.err.println("current user is equal from db userName");
	            	}else {
	            		//System.err.println("current user is not equal to user db ");
	            	}
	            	
	            	this.currentUser = data.getCurrentUser();
	                this.image_small = data.getImage_small();
	                this.image_large = data.getImage_large();
	                this.id_organisme = data.getId_organisme();
	                this.code_organisme = data.getCode_organisme();
	                this.org_abreviation = data.getOrg_abreviation();
	                this.passDefault = data.getPassDefault();
	                this.userDirection = data.getUserDirection();
	                this.emailUser = data.getEmailUser();
	                this.nbrFileToDown = data.getNbrFileToDown();
	                this.userDirectionId=data.getUserDirectionId();
	                
	            }
	            
	      // removed 24/05/26      System.err.println("current: "+currentUser); System.err.println("image_small: "+image_small);  System.err.println("image_large: "+image_large);  System.err.println("id_organisme: "+id_organisme); 
	       //     System.err.println("code_organisme: "+code_organisme);  System.err.println("org_abreviation: "+org_abreviation);  System.err.println("passDefault: "+passDefault);  System.err.println("userDirection: "+userDirection); 
	       //     System.err.println("emailUser: "+emailUser); System.err.println("nbrFileToDown: "+nbrFileToDown); System.err.println("session mb uder direction ID: "+userDirectionId);
	            
	         // removed 04/06/26        System.setProperty("UserName", currentUser);
	         // removed 04/06/26      MDC.put("BankName", org_abreviation);
               
	            // MDC.put("UserName", currentUser);
                String today = LocalDate.now().toString(); // "2026-05-24"

        		// Build the full relative path as the discriminator value all MDC added 24/05/26 
        		// String userFileKey = org_abreviation        + "/" + org_abreviation + "-" + today                  + "/" + currentUser + "-" + today;
        		// e.g. "BNA/BNA-2026-05-24/bna_x-2026-05-24"
				
				//  MDC.put("UserName", currentUser); MDC.put("BankName", org_abreviation); //
				
				         		//MDC.put("UserFileKey", userFileKey);    // used by SiftingAppender
                LOGGER.info("session MB user not null: "+currentUser+" ,and passDefault: "+passDefault);
                
                
                
                
          // removed 22/06/26       addMessage(FacesMessage.SEVERITY_INFO, "", currentUser);
    			
             // removed 22/06/26	    if("n".equalsIgnoreCase(passDefault)) {
             // removed 22/06/26	    	addMessage(FacesMessage.SEVERITY_WARN, "", "Veuillez modifier votre mot de passe");		    
             // removed 22/06/26	    }
							
	     // removed 22/06/26 addMessage(FacesMessage.SEVERITY_INFO, "", "Bienvenue au portail Banque d'Algérie");
	            
	            
	            
	            
	        //     UserFullData data = userSessionService.loadFullUserData(currentUser);

			/*  UserFullData
			 * 
			 * o = data.getOrganisme(); User user = data.getUser(); liDownFiles =
			 * data.getDownloadFiles(); nbrFileToDown = liDownFiles.size();
			 * 
			 * // ── 5. Map organisme fields ────────────────────────────────────── if (o !=
			 * null) { image_small = o.getImage_small(); image_large = o.getImage_large();
			 * id_organisme = o.getIdorganisme(); code_organisme = o.getCodeNum();
			 * org_abreviation = o.getOrganismeAbreviation();
			 * 
			 * // System property + MDC for logging context System.setProperty("UserName",
			 * currentUser); MDC.put("BankName", org_abreviation); }
			 */
				 
				
	         // removed 15/9/25 new HashedMap<String, String>();
				/* ******************************************************* removed 22/02/26
				 * 
				 * Map<String, String> results = new HashMap<>();
				 * jdbcTemplate.query("select idparametre,valparametre from portail.parametre",
				 * (ResultSet rs) -> {
				 * 
				 * while (rs.next()) { results.put(rs.getString("idparametre"),
				 * rs.getString("valparametre"));
				 * 
				 * } return results; });
				 * 
				 * chat = results.get("chat");
				 */
				
				
				/*  removed  22/02/26
				 * 
				 * o=oService.getOrganismeByUsernameNew(currentUser); // change 13/12/21
				 * System.err.println("o: "+o.getImage_small());
				 * System.err.println("organisme sessionMB: "+o.getIdorganisme());
				 * image_small=o.getImage_small(); image_large=o.getImage_large();
				 * id_organisme=o.getIdorganisme(); code_organisme=o.getCodeNum();
				 * org_abreviation=o.getOrganismeAbreviation(); System.setProperty("UserName",
				 * currentUser); MDC.put("BankName", org_abreviation);
				 */
				 
				 // MDC.put("UserName", currentUser); // added 10/6/25 
				  
				// removed  22/02/26   liDownFiles=  fdService.getDownloadFiles(code_organisme, Status.ACTIVER);
				  //System.err.println("nombre: "+liDownFiles.size()+" is empty: "+liDownFiles.isEmpty());
				  //LOGGER.info("Session MB liDownFiles is Empty: "+liDownFiles.isEmpty());
				 // System.err.println("li org 1 : "+liOrg1.size()+" is empty: "+liOrg1.isEmpty());
				  
				  //nbrFileToDown= liDownFiles.size();
				
				  //org_abreviation=o.getOrganismeAbreviation();
				 // removed 22/02/26  User user=uService.getUser1(currentUser, Status.ACTIVER);
				  
					/*
					 * if(user!=null) { System.err.println("session MB user not null");
					 * 
					 * passDefault=user.getUserupload(); emailUser=user.getEmail1();
					 * //System.err.println("sesion mb pass default: "+passDefault);
					 * LOGGER.info("session MB user not null: "+user.getUsername()
					 * +" ,and passDefault: "+passDefault); if(user.getIdDirection()==null) {
					 * //System.err.println("session mb user have no direction");
					 * userDirection=org_abreviation;
					 * LOGGER.info("User: "+currentUser+" has no Direction Affected"); }else {
					 * //System.err.println("user has direction"); userDirection=
					 * user.getIdDirection().getDirectionname();
					 * LOGGER.info("User: "+currentUser+" has Direction Affected: "+userDirection);
					 * }
					 * 
					 * //System.err.println("session MB user not null pass default: "+passDefault);
					 * LOGGER.info("session MB user not null pass default: "+passDefault);
					 * //System.err.println("session MB user not null direction: "+userDirection);
					 * 
					 * //FacesContext.getCurrentInstance().addMessage("g1",new
					 * FacesMessage(FacesMessage.SEVERITY_INFO, "", currentUser));
					 * addMessage(FacesMessage.SEVERITY_INFO, "", currentUser);
					 * 
					 * if(passDefault.equalsIgnoreCase("n")) {
					 * System.err.println("sessiomb pass default n -- render message change pass");
					 * //FacesContext.getCurrentInstance().addMessage("g2",new
					 * FacesMessage(FacesMessage.SEVERITY_WARN, "Attention",
					 * "Veuillez modifier votre mot de passe"));
					 * addMessage(FacesMessage.SEVERITY_WARN, "",
					 * "Veuillez modifier votre mot de passe"); }
					 * 
					 * 
					 * 
					 * //FacesContext.getCurrentInstance().addMessage("g3",new
					 * FacesMessage(FacesMessage.SEVERITY_INFO, "",
					 * "Bienvenue au Portail Banque d'Algérie"));
					 * addMessage(FacesMessage.SEVERITY_INFO, "",
					 * "Bienvenue au portail Banque d'Algérie");
					 * 
					 * }
					 */
			}else {
				//System.err.println("session mb not instance");
				LOGGER.info(" sessionMB , obj1 is not an instanceof CaptchaAuthenticationDetails");
				//throw new ViewExpiredException("Session Expired session MB", FacesContext.getCurrentInstance().getViewRoot().getViewId());
				//throw	new SessionException("Session Expired");
				//throw new ViewExpiredException("expired");
			//throw new ViewExpiredException("this is a view expired exception...");
				
			/*  change 8/7/21
			 * ExternalContext ec= FacesContext.getCurrentInstance().getExternalContext();
			 * HttpSession session= (HttpSession) ec.getSession(false);
			 * SecurityContextHolder.clearContext(); if(session!=null) {
			 * System.err.println("sesion mb diff not null"); session.invalidate(); }
			 */
				  //redirect("/Corrections.ba"); try {
				  
					/*
					 * ec.invalidateSession(); ec.redirect( ec.getApplicationContextPath()); } catch
					 * (IOException e) { // TODO Auto-generated catch block e.printStackTrace(); }
					 */	 
	    	
				 
			}
			
			// removed 04/06/26	 MDC.remove("BankName");  // removed 10/6/25
			
			// MDC.remove("UserFileKey");  // add this 24/05/26 
			//MDC.clear();  // added 10/6/25  
			
			//Organisme o=uService.getOrganismeByUsername(currentUser);
			
			/*         9_2_21  
			 * Organisme o=oService.getOrganismeByUsername(currentUser);
			 * System.err.println("o: "+o.getImage_small());
			 * System.err.println("organisme sessionMB: "+o.getIdorganisme());
			 * image_small=o.getImage_small(); image_large=o.getImage_large();
			 * id_organisme=o.getIdorganisme();
			 */
			  //String idDirection=user1.getIdDirection().getIddirection();
		} catch (Exception e) {
			// TODO: handle exception
			//System.err.println("error in sessionMB");
			// removed 25/05/26 e.printStackTrace();
			LOGGER.info("Exception ocurred in sessionMB: "+e);
		    LOGGER.error("Erreur lors de l'initialisation de SessionMB pour l'utilisateur {}", currentUser, e);
		}finally {
			//MDC.clear();
		}
		
	}

	
	public String getCurrentUserInitial() {
	    if (currentUser == null || currentUser.isEmpty()) return "?";
	    return currentUser.substring(0, 1).toUpperCase();
	}

	public String getGreetingWord() {
	    int h = java.time.LocalTime.now().getHour();
	    if (h < 12) return "Bonjour";
	    if (h < 18) return "Bon après-midi";
	    return "Bonsoir";
	}
	
	
	public void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().
                addMessage(null, new FacesMessage(severity, summary, detail));
    }
	
	public String getLoca() {
		return loca;
	}

	public void setLoca(String loca) {
		this.loca = loca;
	}

	public String getCurrentUser() {
		return currentUser;
	}

	public void setCurrentUser(String currentUser) {
		this.currentUser = currentUser;
	}

	public String getImage_small() {
		return image_small;
	}

	public void setImage_small(String image_small) {
		this.image_small = image_small;
	}

	public String getImage_large() {
		return image_large;
	}

	public void setImage_large(String image_large) {
		this.image_large = image_large;
	}

	public String getId_organisme() {
		return id_organisme;
	}

	public void setId_organisme(String id_organisme) {
		this.id_organisme = id_organisme;
	}

	public String getCode_organisme() {
		return code_organisme;
	}

	public void setCode_organisme(String code_organisme) {
		this.code_organisme = code_organisme;
	}

	public String getOrg_abreviation() {
		return org_abreviation;
	}

	public void setOrg_abreviation(String org_abreviation) {
		this.org_abreviation = org_abreviation;
	}

	public String getPassDefault() {
		return passDefault;
	}

	public void setPassDefault(String passDefault) {
		this.passDefault = passDefault;
	}

	

	public int getNbrFileToDown() {
		return nbrFileToDown;
	}

	public void setNbrFileToDown(int nbrFileToDown) {
		this.nbrFileToDown = nbrFileToDown;
	}

	public String getEmailUser() {
		return emailUser;
	}

	public void setEmailUser(String emailUser) {
		this.emailUser = emailUser;
	}

	

	public String getChat() {
		return chat;
	}

	public void setChat(String chat) {
		this.chat = chat;
	}





	public String getUserDirection() {
		return userDirection;
	}





	public void setUserDirection(String userDirection) {
		this.userDirection = userDirection;
	}

	public String getUserDirectionId() {
		return userDirectionId;
	}

	public void setUserDirectionId(String userDirectionId) {
		this.userDirectionId = userDirectionId;
	}

	
}
