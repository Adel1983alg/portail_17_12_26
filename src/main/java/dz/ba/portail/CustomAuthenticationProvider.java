package dz.ba.portail;

//removed 04/06/26 import java.util.ArrayList;
import java.util.HashSet;
//removed 04/06/26import java.util.List;
//import java.util.Locale;
import java.util.Set;

import javax.persistence.PersistenceException;
//import javax.faces.context.FacesContext;
//import javax.faces.application.FacesMessage;
//import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
//removed 04/06/26 import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
//removed 04/06/26 import org.slf4j.MDC;
//removed 04/06/26 import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;
import org.springframework.web.context.request.RequestContextHolder;
//removed 04/06/26 import org.springframework.web.context.request.RequestContextHolder;
//removed 04/06/26 import org.springframework.web.context.request.ServletRequestAttributes;
//import org.springframework.web.util.WebUtils;
import org.springframework.web.context.request.ServletRequestAttributes;

import dz.ba.portail.captchaweb.JigsawCaptchaGenerator;
import dz.ba.portail.dto.UserAuthDTO;
import dz.ba.portail.dto.UserPrincipal;
import dz.ba.portail.service.MailService;
import dz.ba.portail.service.PublicStatsCacheService;
//import dz.ba.portail.bean.SessionMB;
//import dz.ba.portail.model.Organisme;
//import dz.ba.portail.model.Roles;
//import dz.ba.portail.model.Status;
//import dz.ba.portail.model.User;
import dz.ba.portail.service.UserSercvice;
import nl.captcha.Captcha;

//import dz.ba.portail.model.User;
//import dz.ba.portail.service.UserSercvice;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.session.SessionRegistry;
//import org.springframework.security.core.session.SessionRegistryImpl;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;



@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {
	
	private static final Logger LOGGER= LoggerFactory.getLogger(CustomAuthenticationProvider.class); 
	
	@Value("${security.captcha.max-tries:3}")
    private int maxNoCaptchaTries;
	
	// removed 11/02/26 @Inject 
	private final UserSercvice uService;
	
	  
	 // removed 11/02/26  @Autowired
	private final PasswordEncoder passEncoder;
	
	private final MailService mailService;   // injecté comme les deux autres — voir explication plus bas
	private final PublicStatsCacheService statsService;
	  
	// removed 11/02/26   @Autowired 	  private final BCryptPasswordEncoder passBcrypt;
	// Un seul constructeur = injection automatique par Spring
	    public CustomAuthenticationProvider(UserSercvice uService, PasswordEncoder passEncoder,MailService mailService, PublicStatsCacheService statsService) {
	        this.uService = uService;
	        this.passEncoder = passEncoder;
	        this.mailService = mailService;
	        this.statsService = statsService;
	        //this.passBcrypt=passBcrypt;
	    }
		/*
		 * @Autowired MyUserDetailsService userService;
		 */
		/*
		 * @Inject SessionMB sessionMB;
		 */
	 
	  // removed 10/09/26 HttpServletRequest request;
	
		/*
		 * @Override protected void additionalAuthenticationChecks(UserDetails
		 * userDetails, UsernamePasswordAuthenticationToken token) throws
		 * AuthenticationException { super.additionalAuthenticationChecks(userDetails,
		 * token);
		 * 
		 * Object obj = token.getDetails(); if (!(obj instanceof
		 * CaptchaAuthenticationDetails)) { throw new
		 * InsufficientAuthenticationException( "Captcha details not found."); }
		 * 
		 * CaptchaAuthenticationDetails captchaDetails = (CaptchaAuthenticationDetails)
		 * obj; Captcha captcha = captchaDetails.getCaptcha(); if (captcha != null) {
		 * String expected = captcha.getAnswer(); String actual =
		 * captchaDetails.getAnswer(); if (!expected.equals(actual)) { throw new
		 * BadCredentialsException("Captcha does not match."); } } }
		 */
	  
	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		
		
		// removed 22/05/26 LOGGER.info("Begin authenticate");
		String user = authentication.getName();
		String password = authentication.getCredentials().toString();
		LOGGER.info("User : "+user+" Obtained succesfully");
		
		// DB connue indisponible → échec immédiat (pas d'attente de 30 s) et captcha NON consommé
		if (!statsService.isSystemHealthy()) {
		    LOGGER.warn("Connexion refusée : base de données indisponible (user={})", authentication.getName());
		    throw new AuthenticationServiceException("login.auth.dbDown");
		}
		
		/*                        IMPORTANT   IMPORTANT
		 * SessionRegistryImpl ss=new SessionRegistryImpl(); ss.getAllPrincipals();
		 */
		
		//***UserDetails use=userService.loadUserByUsername(user);
		//System.err.println("is authe: "+authentication.isAuthenticated());
		
		// removed 04/06/26 ServletRequestAttributes attr = (ServletRequestAttributes)  RequestContextHolder.currentRequestAttributes();
		ServletRequestAttributes attr = (ServletRequestAttributes)  RequestContextHolder.currentRequestAttributes();
		// removed 25/05/26 HttpSession session= attr.getRequest().getSession(true);
		
		// Retrieve the secret X coordinate we saved in the session during generation
		HttpSession session= attr.getRequest().getSession(false);
		
		// added 10/09/26
		HttpServletRequest request = attr.getRequest();
		
		// Retrieve the secret X coordinate we saved in the session during generation
		// removed 09/09/26 HttpSession session = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest().getSession(false);
		
		//SecurityContextHolder.getContext().
		
		/*
		 * String inp=(String) attr.getRequest().getAttribute("captcha");
		 * System.out.println("inp: "+inp);
		 * 
		 * String capkey=(String) session.getAttribute("j_captcha");
		 * System.out.println("capkey: "+capkey);
		 * 
		 * String reStr11=(String)session.getAttribute("captchaEnc");
		 * System.out.println("capEnc: "+reStr11);
		 */
		
		/*
		 * HttpServletRequest req1=(HttpServletRequest)
		 * FacesContext.getCurrentInstance().getExternalContext().getRequest();
		 * HttpSession session1 = req1.getSession(true); Captcha
		 * recap1=(Captcha)session1.getAttribute("captcha"); String
		 * reStr1=(String)session1.getAttribute("captchaEnc"); String
		 * ca1=(String)session1.getAttribute( "j_captcha");
		 * 
		 * String ca2=(String) WebUtils.getSessionAttribute(req1, "j_captcha");
		 * System.err.println("ca 2: "+ca2+
		 * " ca 1: "+ca1+" recap 1: "+recap1+" reStr 1:"+reStr1);
		 */
		 
		// removed 22/05/26 System.err.println("user: "+user+ "pass: "+password+" v: ");
		
		Object obj = authentication.getDetails();
		//System.err.println("obj: "+obj);
		if (!(obj instanceof CaptchaAuthenticationDetails)) {
		//	System.err.println("obj 1: ");
			throw new InsufficientAuthenticationException("login.auth.captchaDetails");  // removed 15/04/26 ("Captcha details not found.");
		}
		
		CaptchaAuthenticationDetails captchaDetails = (CaptchaAuthenticationDetails) obj;
		Captcha captcha = captchaDetails.getCaptcha();
		if (captcha != null) {
			 System.err.println("captcha not null");
			String expected = captcha.getAnswer();
			// removed 22/05/26 System.err.println("expected answer captcha: "+expected);
			String actual = captchaDetails.getAnswer();
			// removed 22/05/26 System.err.println("expected answer captcha detail: "+actual);
			if (!expected.equals(actual)) {
				//System.out.println("captcha not equal");
				 LOGGER.error("Text Image Captcha and Text Entered not Equal");
				throw new BadCredentialsException("login.auth.textImage");  // removed 15/04/26 ("Text Image does not match.");
			}else {
				// removed 22/05/26 LOGGER.info("Text Image Captcha and Text Entered are Equal");
				// removed 22/05/26 System.err.println("captcha equal "+expected+"  actual: "+actual);
			}
		} 
	 else {
	    System.err.println("captcha null");
		 String  actualStr  = captchaDetails.getAnswer(); // format: "128,42"
	   
	    
	    if (attr == null) {
	        LOGGER.error("Impossible de récupérer les attributs de la requête HTTP.");
	        throw new BadCredentialsException("login.auth.failed");
	    }
	    
	   	    
	    // 1. Initialisation sécurisée (évite le NullPointerException)
	    Integer expectedX = null;
	    Integer expectedY = null;

	    // Un seul essai: on consomme le secret avant de l'évaluer, sur tous les chemins
	    if (session != null) { // added 10/09/26
	    	System.err.println("session non null");
	    	expectedX  = (Integer) session.getAttribute("CAPTCHA_X");
		    expectedY  = (Integer) session.getAttribute("CAPTCHA_Y");
	    	session.removeAttribute("CAPTCHA_X");
	        session.removeAttribute("CAPTCHA_Y");
	     
	    }

	    boolean valid = false;
	    if (expectedX != null && expectedY != null && actualStr != null && !actualStr.isEmpty()) {
	        try {
	            String[] parts = actualStr.split(",");
	            int actualX = Integer.parseInt(parts[0].trim());
	            int actualY = Integer.parseInt(parts[1].trim());
	            
	            valid = Math.abs(expectedX - actualX) <= JigsawCaptchaGenerator.TOLERANCE  && Math.abs(expectedY - actualY) <= JigsawCaptchaGenerator.TOLERANCE;
	        } catch (Exception e) {
	            LOGGER.warn("Jigsaw: Format de réponse invalide - {}", actualStr);
	            valid = false;
	        }
	    }

	    if (!valid) {
	        LOGGER.warn("Jigsaw FAILED for user {}. expected=({},{}) actual={}", user, expectedX, expectedY, actualStr);
	        // On passe la requête et le nom d'utilisateur
	        registerCaptchaFailureAndMaybeAlert(request, user);
	        throw new BadCredentialsException("login.auth.textImage");
	    }
	    LOGGER.info("Jigsaw PASSED for user {}.", user);
	}
			 
		
		// removed 04/06/26	String local=captchaDetails.getLoc();
		// removed 22/05/26 System.err.println("local custom provider: "+local);
		//FacesContext.getCurrentInstance().getViewRoot().setLocale(new Locale(local));
		
		/*
		 * if (shouldAuthenticateAgainstThirdPartySystem()) { like crowd
		 * 
		 * // use the credentials // and authenticate against the third-party system
		 * return new UsernamePasswordAuthenticationToken( name, password, new
		 * ArrayList<>()); } else { return null; }
		 */
		
		// Here you can add a database connection for your custom login  
		
		// removed 22/05/26 LOGGER.info("Before obtain User: "+user+" and all of his Roles");
		/* User user1=uService.getUser1(user,Status.ACTIVER);       removed 14/04/26  pour le probleme des eager loading from Direction, Organisme et les autre  */
		  
		// removed 26/11/26 pour le TEST DB DOWN  UserAuthDTO user1 = uService.findUserForAuth(user);
		  
		  UserAuthDTO user1;
		  try {
		      user1 = uService.findUserForAuth(user);
		  } catch (DataAccessException | TransactionException | PersistenceException e) {
		      LOGGER.error("Connexion impossible : base de données injoignable ({})", e.getMessage());
		      throw new AuthenticationServiceException("login.auth.dbDown", e);
		  }
		  
		  Set<GrantedAuthority> grantedAuths = new HashSet<>();
	
		  //  removed 14/04/26 List<GrantedAuthority> grantedAuths = new  ArrayList<>(); 
		  
		// removed 14/04/26 car utiliser par l'entite User et non la DTO   Set<Roles> userRole=new HashSet<Roles>();
		  
		  String passToEncode=null;
		  if (user1!=null) {
			// removed 22/05/26  LOGGER.info("User: "+user+" obtained with his Roles");
			//  MDC.put("UserName", user);
		     //   MDC.put("BankName", user1.getOrganisme() != null ? user1.getOrganisme().getOrganismeAbreviation(): "unknown");
		    //    LOGGER.info("Authentication successful — MDC set for user: {}", user);
			  String mode = String.valueOf(user1.getEmail());  // added 26/11/26 pour eviter NPE si getEmail() est null
			  switch (mode) { // removed 26/11/26  (user1.getEmail()) {
				case "n":
					// removed 22/05/26 System.err.println("custom athenti: case n");
					passToEncode=password;
					// removed 22/05/26 LOGGER.info("case n --> user: "+user+" has password not encrypted");
					if(user1.getUsername().equals(user) &&   user1.getPassword().equals(passToEncode) ) {
						// removed 22/05/26 LOGGER.info("case n --> user: "+user+" has the same password entered and the one from Data Base");  
					
						// removed 14/04/26 grantedAuths = new ArrayList<>();
						 
						// Roles → GrantedAuthority
						for (String roleId : user1.getRoles()) {
							// removed 22/05/26 System.err.println("role id: "+roleId);
							grantedAuths.add( new SimpleGrantedAuthority("ROLE_" + roleId.toUpperCase()));
						}
						
						/*  removed 14/04/26 car utiliser par l'entite User et non la DTO
						 * 
						 * userRole=user1.getRoleUser(); for(Roles role:userRole) { String
						 * r=role.getRoleId().toUpperCase(); System.err.println("r: "+r);
						 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_"+r)); }
						 */
				      }else {
				    	  LOGGER.info("case n user: "+user+" Bad Credentials");
				    	  throw new BadCredentialsException("login.auth.badCredential");  // removed 15/04/26 ("Bad Credential");
				      }
					break;
	
				case "o":
					// removed 22/05/26 System.err.println("custom athenti: case o");
					
					// removed 26/11/26 car non utiliser calcule un hash bcrypt (~100-300 ms de CPU) passToEncode=passEncoder.encode(password);
					
					// removed 22/05/26 LOGGER.info("case o --> user: "+user+" has password encrypted");
					// removed 22/05/26 System.err.println("password: "+password);
					// removed 22/05/26 System.err.println("password bd: "+user1.getPassword());
					// removed 22/05/26 System.err.println("math: "+passEncoder.matches(password, user1.getPassword()));
					if(user1.getUsername().equals(user) &&  passEncoder.matches(password, user1.getPassword()) ) {// change 14/7/21 user1.getPassword().equals(passToEncode) ) {
						// removed 22/05/26 LOGGER.info("case o --> user: "+user+" has the same password entered and the one from Data Base");    
						
						// removed 14/04/26 grantedAuths = new ArrayList<>();
						
						 ///   revoir avec le for Set<GrantedAuthority> grantedAuths = user1.getRoles().stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())).collect(Collectors.toSet());
						
						for (String roleId : user1.getRoles()) {
							// removed 22/05/26 System.err.println("role id: "+roleId);
							grantedAuths.add( new SimpleGrantedAuthority("ROLE_" + roleId.toUpperCase()));
						}
						
						
						/*
						 *  removed 14/04/26 car utiliser par l'entite User not the DTO
						 *  
						 * userRole=user1.getRoleUser(); for(Roles role:userRole) { String
						 * r=role.getRoleId().toUpperCase(); System.err.println("r: "+r);
						 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_"+r)); }
						 */
				      }else {
				    	  LOGGER.info("case n user: "+user+" Bad Credentials");
				    	  throw new BadCredentialsException("login.auth.badCredential");
				    	  // removed 18/05/26 throw new BadCredentialsException("Bad Credential");
				      }
					break;
				default:
					break;
				}
			// removed 22/05/26 System.err.println("pass to encode: "+passToEncode);
			  //System.err.println("pass math: "+passEncoder.matches(password, user1.getPassword()));
			  
				/*
				 * if(user1.getUsername().equals(user) && passEncoder.matches(password,
				 * user1.getPassword()) ) {// change 14/7/21
				 * user1.getPassword().equals(passToEncode) ) { grantedAuths = new
				 * ArrayList<>(); userRole=user1.getRoleUser(); for(Roles role:userRole) {
				 * String r=role.getRoleId().toUpperCase(); System.err.println("r: "+r);
				 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_"+r)); } }else { throw new
				 * BadCredentialsException("Bad Credential"); }
				 */
		    	  
		  
		  
		  
		 
		  }else {
			// removed 22/05/26 System.err.println("custom user null");
		  LOGGER.info("Custom User: "+user+" Not Found !");
		  throw new BadCredentialsException("login.auth.failed");  // removed 15/04/26 ("User not found");
		  
		  }
		 
		 
		  
		
		
		//List<GrantedAuthority> grantedAuths = new ArrayList<>();

		/*
		 * if (user.equalsIgnoreCase("admin") && password.equalsIgnoreCase("admin")){
		 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_ADMIN")); } else if
		 * (user.equalsIgnoreCase("user") && password.equalsIgnoreCase("user")){
		 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_USER"));
		 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_COMPLEMENT")); }else if
		 * (user.equalsIgnoreCase("adel") && password.equalsIgnoreCase("adel")){
		 * //grantedAuths.add(new SimpleGrantedAuthority("ROLE_USER"));
		 * grantedAuths.add(new SimpleGrantedAuthority("ROLE_UPLOAD")); }
		 */
		
		if (grantedAuths.size() > 0) {
			// removed 22/05/26System.err.println("dans granted ");
			LOGGER.info("Granted Auth is OK for user: "+user);
			
			/*  removed 14/04/26  car : ne jamais retourner le password , mettre a null
			 * 
			 * UsernamePasswordAuthenticationToken auth = new
			 * UsernamePasswordAuthenticationToken(user, password, grantedAuths);
			 */
			
			UserPrincipal principal =
					new UserPrincipal(
							user1.getUsername(),
							user1.getOrganismeAbbreviation(),
							grantedAuths);
			// removed 04/06/26 UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, grantedAuths);
			UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(principal, null, grantedAuths);
			return auth;
		}
			
		// removed 14/04/26 return null;
		
		throw new BadCredentialsException("login.auth.userNotFound");
	}
	
	private void registerCaptchaFailureAndMaybeAlert(HttpServletRequest request, String username) {
	    HttpSession session = request.getSession(false);
	    if (session == null) return;

	    Integer failCount = (Integer) session.getAttribute("CAPTCHA_FAIL_COUNT");
	    failCount = (failCount == null) ? 1 : failCount + 1;
	    session.setAttribute("CAPTCHA_FAIL_COUNT", failCount);

	    if (failCount >= maxNoCaptchaTries && session.getAttribute("CAPTCHA_ALERT_SENT") == null) {
	        session.setAttribute("CAPTCHA_ALERT_SENT", Boolean.TRUE);
	        
	        String remoteAddr = getRealClientIp(request); // Utilisation de la nouvelle méthode
	        
	     // Construction d'un corps d'e-mail HTML léger et structuré
	        String emailBody = String.format(
	            "<div style=\"font-family: Arial, sans-serif; color: #333; max-width: 600px; margin: 0 auto; border: 1px solid #e0e0e0; border-top: 4px solid #ef4444; border-radius: 6px; padding: 24px;\">" +
	                "<h2 style=\"color: #ef4444; margin-top: 0; font-size: 20px;\">Alerte de Sécurité</h2>" +
	                "<p style=\"font-size: 15px; line-height: 1.5;\">Bonjour,</p>" +
	                "<p style=\"font-size: 15px; line-height: 1.5;\">Nous avons détecté de multiples échecs consécutifs lors de la vérification de sécurité (Captcha) pour l'accès à votre compte.</p>" +
	                "<div style=\"background-color: #f8fafc; border: 1px solid #e2e8f0; border-radius: 4px; padding: 16px; margin: 24px 0;\">" +
	                    "<ul style=\"list-style: none; padding: 0; margin: 0; font-size: 14px;\">" +
	                        "<li style=\"margin-bottom: 10px;\"><strong style=\"color: #475569;\">Utilisateur :</strong> %s</li>" +
	                        "<li style=\"margin-bottom: 10px;\"><strong style=\"color: #475569;\">Adresse IP :</strong> %s</li>" +
	                        "<li><strong style=\"color: #475569;\">Tentatives échouées :</strong> <span style=\"color: #ef4444; font-weight: bold;\">%d</span></li>" +
	                    "</ul>" +
	                "</div>" +
	                "<p style=\"font-size: 13px; color: #64748b; line-height: 1.5; border-top: 1px solid #e2e8f0; padding-top: 16px;\">" +
	                    "Si vous êtes à l'origine de ces tentatives, vous pouvez ignorer cet e-mail. Dans le cas contraire, veuillez contacter le support BA immédiatement." +
	                "</p>" +
	            "</div>",
	            username, remoteAddr, failCount
	        );

	       
	        
	        // Récupération des emails de l'utilisateur (en gérant les null/exceptions)
	        Set<String> userEmails = new HashSet<>();
	        try {
	            Set<String> fetchedEmails = mailService.getEmailsByUser(username);
	            if (fetchedEmails != null) {
	                userEmails.addAll(fetchedEmails);
	            }
	        } catch (Exception e) {
	            LOGGER.error("Impossible de récupérer les emails pour l'alerte sécurité de l'utilisateur {}", username, e);
	        }

	        // On passe les emails utilisateur au service mail
	        // Envoi de l'e-mail avec le nouveau design
	        mailService.sendSecurityAlertAsync(
	                "Alerte sécurité — Échecs de connexion (Captcha)",
	                emailBody,
	                userEmails 
	        );
	    }
	}
	
	private String getRealClientIp(HttpServletRequest request) {
	    String[] headersToCheck = {
	        "X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP", 
	        "HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", 
	        "HTTP_CLIENT_IP", "HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR"
	    };

	    for (String header : headersToCheck) {
	        String ip = request.getHeader(header);
	        if (ip != null && ip.length() != 0 && !"unknown".equalsIgnoreCase(ip)) {
	            // X-Forwarded-For peut retourner "ipClient, proxy1, proxy2". On prend la première.
	            if (ip.contains(",")) {
	                return ip.split(",")[0].trim();
	            }
	            return ip;
	        }
	    }
	    return request.getRemoteAddr();
	}

	@Override
	public boolean supports(Class<? extends Object> authentication) {

		return (UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication));

	}
	
}
