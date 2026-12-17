package dz.ba.portail.model;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//import org.springframework.security.web.DefaultRedirectStrategy;
//import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.session.InvalidSessionStrategy;
//import org.springframework.stereotype.Component;
//import org.springframework.util.StringUtils;

//import com.fasterxml.jackson.databind.ObjectMapper;


public class MyInvalidSessionStrategy_new implements InvalidSessionStrategy {

    private static final Logger LOGGER =    LoggerFactory.getLogger(MyInvalidSessionStrategy.class);
    private static final String FACES_REQUEST_HEADER = "faces-request";
    private String invalidSessionUrl = "/expired.ba";

    @Override
    public void onInvalidSessionDetected(HttpServletRequest request,
                                         HttpServletResponse response)
            throws IOException, ServletException {

        LOGGER.info("Invalid session detected — URI: {}", request.getRequestURI());

        String contextPath = request.getContextPath();
        String redirectUrl = contextPath + invalidSessionUrl;

        boolean isAjax = "partial/ajax".equals(
            request.getHeader(FACES_REQUEST_HEADER));

        if (isAjax) {
            // Réponse XML JSF pour redirection AJAX — inchangé, correct
            LOGGER.debug("Ajax invalid session → redirect to: {}", redirectUrl);
            String ajaxRedirectXml = createAjaxRedirectXml(redirectUrl);
            response.setContentType("text/xml");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(ajaxRedirectXml);

        } else {
            //  CORRECTION — rediriger vers /expired.ba, PAS vers l'URL originale
            // L'URL originale sans auth → boucle potentielle + connexions DB non libérées
            LOGGER.debug("Non-ajax invalid session → redirect to: {}", redirectUrl);

            //  Invalider proprement avant de rediriger
            // Ne pas créer une nouvelle session ici — Spring Security le fera si nécessaire
            try {
                HttpSession existing = request.getSession(false);
                if (existing != null) {
                    existing.invalidate();
                }
            } catch (IllegalStateException e) {
                LOGGER.debug("Session already invalidated");
            }

            response.sendRedirect(redirectUrl); // ← /expired.ba, pas requestURI
        }
    }

    private String createAjaxRedirectXml(String redirectUrl) {
        return new StringBuilder()
            .append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
            .append("<partial-response><redirect url=\"")
            .append(redirectUrl)
            .append("\"></redirect></partial-response>")
            .toString();
    }

    public String getInvalidSessionUrl() { return invalidSessionUrl; }
    public void setInvalidSessionUrl(String u) { this.invalidSessionUrl = u; }
    public static String getFacesRequestHeader() { return FACES_REQUEST_HEADER; }
}
