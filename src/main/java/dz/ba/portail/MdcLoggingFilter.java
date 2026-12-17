package dz.ba.portail;

import dz.ba.portail.dto.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class MdcLoggingFilter extends OncePerRequestFilter {
    private static final Logger LOGGER =            LoggerFactory.getLogger(MdcLoggingFilter.class);
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        try {

            Authentication auth =
                    SecurityContextHolder.getContext().getAuthentication();

            if (auth != null && auth.isAuthenticated() &&
                    auth.getPrincipal() instanceof UserPrincipal) {

                UserPrincipal principal =
                        (UserPrincipal) auth.getPrincipal();

                MDC.put("UserName",
                        principal.getUsername());

                MDC.put("BankName",
                        principal.getBankName());
                //MDC.put(    "LogKey",           principal.getBankName() + "_" + principal.getUsername()                );
                MDC.put(
                        "LogKey",
                        principal.getBankName()
                                + "/"
                                + principal.getUsername()
                );
                LOGGER.info(
                        "MDC: BankName={}, UserName={}, LogKey={}",
                        MDC.get("BankName"), MDC.get("UserName"),
                        MDC.get("LogKey")
                );

             //   System.err.println("filter bank: "+MDC.get("BankName"));
              //  System.err.println("filter user: "+MDC.get("UserName"));
              //  System.err.println("filter logKey: "+MDC.get("LogKey"));
            }

            filterChain.doFilter(request, response);

        } finally {

            MDC.clear();
        }
    }
}

