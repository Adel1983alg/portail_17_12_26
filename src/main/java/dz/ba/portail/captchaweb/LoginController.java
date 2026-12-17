package dz.ba.portail.captchaweb;

import java.awt.image.BufferedImage;
//import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import javax.faces.context.FacesContext;
import javax.imageio.ImageIO;
import javax.inject.Inject;
//import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import nl.captcha.Captcha;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.SessionAttributes;



@Controller
@SessionAttributes("counter")
public class LoginController {
	private static final Logger LOGGER= LoggerFactory.getLogger(LoginController.class);
	
	@Inject
	private CaptchaGenerator captchaGenerator;
	
	@Inject                                      // ADD THIS
    private JigsawCaptchaGenerator jigsawGenerator;
	
	@Value("${security.captcha.max-tries:3}")
    private int maxNoCaptchaTries;   // externalisé, comme tu le demandes
	
	//private static final int MAX_NOCAPTCHA_TRIES = 3;
	private String captchaKey;

//	@ModelAttribute("captcha")
//	public Captcha captcha() {
//		return captchaGenerator.createCaptcha(200, 50);
//	}
	
	

	@ModelAttribute("counter")
	public AtomicInteger failureCounter() {
		return new AtomicInteger(0);
	}

	@GetMapping("/captchas")
    public void getKaptchaImage(HttpServletResponse response, HttpSession session) throws Exception {
		//HttpSession session = request.getSession(true);
		//System.err.println("login: ");
		response.setContentType("image/png");
        Captcha captcha = captchaGenerator.createCaptcha(200, 50);
        session.setAttribute("captcha", captcha);
        captchaKey=CaptchaUtils.encodeBase64(captcha);
		session.setAttribute("captchaEnc", captchaKey);
       // System.err.println("captcha key: "+captchaKey);
		//session.setAttribute(CAPTCHA_KEY, ch);
		  
		  OutputStream outputStream = response.getOutputStream(); 
		  ImageIO.write(captcha.getImage(),"png", outputStream); 
		  try {
			  outputStream.flush();
	        } finally {
	        	outputStream.close();
	        }
		  //outputStream.close();
    }
	
	public CaptchaGenerator getCaptchaGenerator() {
		return captchaGenerator;
	}

	public void setCaptchaGenerator(CaptchaGenerator captchaGenerator) {
		this.captchaGenerator = captchaGenerator;
	}

	
	
	// ── ADD this new endpoint ─────────────────────────────────────────────
	// ── ADD this — mirrors your existing pattern exactly ──
	@GetMapping("/jigsaw-bg")
	public void getJigsawBackground(HttpServletResponse response,
	                                 HttpSession session, 
	                                 @RequestParam(value = "retry", required = false) String retry,
	                                 @ModelAttribute("counter") AtomicInteger counter) throws Exception {
	    
		  if (retry == null) {
		        // Vrai chargement de page (l'appel initial du <img src="..."> n'a jamais ce paramètre)
		        // -> nouveau départ légitime.
			  System.err.println("jigsaw bg retry == null");
		        counter.set(0);
		    }
		    // Si retry=1 (appelé depuis reset() après un échec) -> le compteur N'EST PAS remis à zéro.
		System.err.println("counter bg: "+counter.get());
		response.setContentType("image/png");
	    BufferedImage canvas = jigsawGenerator.generateBackground(session);

	    OutputStream outputStream = response.getOutputStream();
	    try {
	        ImageIO.write(canvas, "png", outputStream);
	        outputStream.flush();
	    } finally {
	        outputStream.close();
	    }
	}
	
	@PostMapping(value = "/jigsaw-verify", produces = "application/json")
	@ResponseBody
	public Map<String, Object> verifyJigsaw(@RequestParam("x") int candidateX,
	                                         @RequestParam("y") int candidateY,
	                                         @RequestParam(value = "elapsed", required = false) Long elapsedMs,
	                                         @ModelAttribute("counter") AtomicInteger counter,
	                                         HttpSession session) {

	    Map<String, Object> result = new HashMap<>();
	    System.err.println("counter verify: "+counter.get());
	    if (counter.incrementAndGet() > maxNoCaptchaTries) {
	    	System.err.println("counter verif sup retries: "+counter.get());
	    	session.removeAttribute("CAPTCHA_X");
	        session.removeAttribute("CAPTCHA_Y");
	        result.put("valid", false);
	        result.put("locked", true);
	        return result;
	    }
	    
	 // Heuristique légère: un humain a besoin d'un minimum de temps pour
	    // repérer visuellement la cible et faire le geste. Purement indicatif —
	    // on logue, on ne bloque pas dur là-dessus (faux positifs possibles).
	    if (elapsedMs != null && elapsedMs < 300) {
	        LOGGER.warn("Jigsaw: résolution suspicieusement rapide ({}ms) - session {}",
	                elapsedMs, session.getId());
	    }
	    System.err.println("counter verify after test max: "+counter.get());
	    Integer expectedX = (Integer) session.getAttribute("CAPTCHA_X");
	    Integer expectedY = (Integer) session.getAttribute("CAPTCHA_Y");

	    boolean okX = expectedX != null && Math.abs(expectedX - candidateX) <= JigsawCaptchaGenerator.TOLERANCE;
	    boolean okY = expectedY != null && Math.abs(expectedY - candidateY) <= JigsawCaptchaGenerator.TOLERANCE;
	    boolean ok = okX && okY;

	    if (ok) counter.set(0);

	    result.put("valid", ok);
	    return result;
	}
	
	//@GetMapping("/i18n")
    public void getLocal(HttpServletResponse response, HttpSession session) throws Exception {
		
		Map<String,String> params =
                FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap();
	  String NewLocale = params.get("local");
	  System.out.println("local ad: "+NewLocale);
		FacesContext.getCurrentInstance().getViewRoot().setLocale(new Locale(NewLocale));
		
	}
	
	//@RequestMapping(value = "/", method = RequestMethod.GET)
	public String login(ModelMap model, HttpSession session) {
		AtomicInteger counter = (AtomicInteger) model.get("counter");
		System.err.println("login: "+counter.intValue());
		//if (counter.intValue() >= MAX_NOCAPTCHA_TRIES) {
			Captcha captcha = captchaGenerator.createCaptcha(200, 50);
			session.setAttribute("captcha", captcha);
			model.addAttribute("captchaEnc", CaptchaUtils.encodeBase64(captcha));
	//	}
		return "login";
	}

	public String getCaptchaKey() {
		return captchaKey;
	}

	public void setCaptchaKey(String captchaKey) {
		this.captchaKey = captchaKey;
	}

}