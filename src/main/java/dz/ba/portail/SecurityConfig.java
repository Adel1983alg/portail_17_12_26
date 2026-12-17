package dz.ba.portail;

//removed 04/06/26 import javax.inject.Inject;
//removed 04/06/26 import javax.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
//removed 04/06/26 import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
//removed 04/06/26 import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
//removed 04/06/26 import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//removed 04/06/26 import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//removed 04/06/26 import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.session.HttpSessionEventPublisher;
//removed 04/06/26 import org.springframework.security.web.session.InvalidSessionStrategy;

import dz.ba.portail.model.AjaxAwareAuthenticationEntryPoint;
import dz.ba.portail.model.CustomSessionInformationExpiredStrategy;
//removed 04/06/26 import dz.ba.portail.model.MyInvalidSessionStrategy;

/**
 * Configuration Spring Security.
 *
 * CORRECTIF 14/04/26 — DOUBLE EXÉCUTION DU AUTHENTICATE :
 * ─────────────────────────────────────────────────────────
 *  CAUSE : authProvider était enregistré DEUX fois :
 *    1. configure(AuthenticationManagerBuilder) → auth.authenticationProvider(authProvider)
 *    2. configure(HttpSecurity)                → .authenticationProvider(authProvider)
 *  Spring Security créait donc TWO AuthenticationManagers, chacun appelant authenticate().
 *  C'est la raison des doublons dans les logs ("user: npass: v v:" apparaissait 2 fois).
 *
 *  FIX : suppression de .authenticationProvider(authProvider) dans configure(HttpSecurity).
 *  L'enregistrement via AuthenticationManagerBuilder suffit et est la manière correcte.
 */

@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
	
	
	

	@Autowired
	CaptchaAuthenticationDetailsSource captchaAuthenticationDetailsSource;
	
	
	
	@Autowired
	private CustomAuthenticationProvider authProvider;
	
	@Autowired
	private CustomSessionInformationExpiredStrategy sessionInformationExpiredStrategy;
	
	@Autowired
    private CustomAuthenticationSuccessHandler successHandler;
	
	@Autowired
	private MdcLoggingFilter mdcLoggingFilter;
	  

	@Configuration
	@Order(1)
	public static class ApiWebSecurityConfigurationAdapter extends WebSecurityConfigurerAdapter {
		protected void configure(HttpSecurity http) throws Exception {
			// rest Login
			// removed 26/03/26 http.antMatcher("/admin/**").authorizeRequests().anyRequest().hasRole("BIGBOSS").and().httpBasic().and().csrf()	.disable();
			http
            .requestMatcher(request -> {
                String uri = request.getRequestURI();
                return uri.startsWith("/portailBA/admin/") || uri.startsWith("/portailBA/actuator/");
            })
            .authorizeRequests()
                .antMatchers("/mgmt/**").permitAll()  // temporaire pour test  .hasRole("BIGBOSS")
                .antMatchers("/admin/**").hasRole("BIGBOSS")
            .and().httpBasic().and().csrf().disable();
    
		}
	}
	
	/*
	 * @Configuration
	 * 
	 * @Order(2) public static class ActuatorSecurityAdapter extends
	 * WebSecurityConfigurerAdapter {
	 * 
	 * @Override protected void configure(HttpSecurity http) throws Exception { http
	 * .antMatcher("/actuator/**") .authorizeRequests()
	 * .anyRequest().hasRole("BIGBOSS") // ✅ uniquement vous .and() .httpBasic() //
	 * accès direct via curl/navigateur avec user/mdp .and() .csrf().disable(); } }
	 */

	@Override
	protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        //  UNIQUE point d'enregistrement du CustomAuthenticationProvider.
        // NE PAS appeler aussi .authenticationProvider() dans configure(HttpSecurity)
        // sous peine de double invocation de authenticate() à chaque login.
		auth.authenticationProvider(authProvider);
		
		
	}

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http
		.addFilterAfter(
				mdcLoggingFilter,
				UsernamePasswordAuthenticationFilter.class
		);
		
		http.
		authorizeRequests().antMatchers("/", "/login.xhtml", "/javax.faces.resource/**", "/captchas", "/jigsaw-bg","/jigsaw-verify",
				"/webjars/**", "/*.js", "/chat/**" ,"/chat/info","js/*", "webjars/**"
			,"/expired.ba" )   // ✅   05/03/26  AJOUTER — permet l'accès sans session).
		.permitAll()
		// Exemple de restriction
        .antMatchers("/user/editComplement.xhtml").hasRole("EDITCOMPLEMENT")  //  added 08/03/26
        .antMatchers("/user/*", "/").hasAnyRole("UPLOAD", "USER","EDITCOMPLEMENT")
        .antMatchers("/UploadFiles.ba").hasAnyRole("UPLOAD", "USER","EDITCOMPLEMENT","CONSULT")
		
		.antMatchers("/topic/*").fullyAuthenticated()
		.antMatchers("/queue/*").permitAll()
		.antMatchers("/users/queue/*").permitAll()
		.antMatchers("/users/queue/public/*").permitAll()
		.antMatchers("/users/*").permitAll()
		.antMatchers("/users/**/**/*").permitAll()
		.antMatchers("/app/*").fullyAuthenticated()
		.antMatchers("/addUser").fullyAuthenticated()
		.antMatchers("/addUserPrivate").fullyAuthenticated()
		.antMatchers("/sendMessage").fullyAuthenticated()
		.antMatchers("/sendMessageI").fullyAuthenticated()
		.antMatchers("/sendMessageI5").fullyAuthenticated()
		.antMatchers("/sendMessageI6").fullyAuthenticated()
		.antMatchers("/sendMessageI3").fullyAuthenticated()
		.antMatchers("/sendMessageI2").fullyAuthenticated()
		// removed 26/03/26 .antMatchers("/actuator/**").hasRole("BIGBOSS")
        .anyRequest()
				.fullyAuthenticated().and()
				
				//.anonymous().disable()
				
				.formLogin()
				.loginPage("/login.xhtml").authenticationDetailsSource(captchaAuthenticationDetailsSource)
				//.successHandler(successHandler) 
				// removed 07/06/26 .defaultSuccessUrl("/Welcome.ba")
				// Add 'true' to force the redirect and ignore saved AJAX requests
			    .defaultSuccessUrl("/Welcome.ba", true)
			    
				.failureUrl("/?authfailed=true").permitAll().and().logout()
				.clearAuthentication(true)
				.logoutUrl("/logout").logoutSuccessUrl("/?logout=success").invalidateHttpSession(true).deleteCookies("JSESSIONID")
				.and().cors().and()
				.csrf().ignoringAntMatchers("/chat/**").disable()   // removed 15/04/26 .authenticationProvider(authProvider)
				.exceptionHandling().accessDeniedPage("/403.ba").and()
				.sessionManagement()                          // 2
			      .maximumSessions(1)                         // 3
			        .maxSessionsPreventsLogin(false) 
			        .sessionRegistry(sessionRegistry())
			        .expiredSessionStrategy(sessionInformationExpiredStrategy)// 4
			        .expiredUrl("/?expired=true")
			        .and()
			        // removed 29/03/26 .invalidSessionStrategy(new MyInvalidSessionStrategy())
			     //  Supprimer cette ligne — conflit avec invalidSessionStrategy
			       // removed 26/04/26  .invalidSessionUrl("/?expired=true")  // removed 29/03/26("/expired.ba")  
			        .and().exceptionHandling().authenticationEntryPoint(new AjaxAwareAuthenticationEntryPoint("/login.xhtml"))
			        .and().requestCache().disable()   // added 07/06/26
			        ;
		
		
		  // removed 08/03/26 http .authorizeRequests() .antMatchers("/user/editComplement.xhtml?")	  .hasRole("EDITCOMPLEMENT") .anyRequest() .permitAll();
		 
		
		http
		.headers().frameOptions().sameOrigin().and().authorizeRequests()
		;
	}

	
	@Override
    public void configure(WebSecurity web) throws Exception {
    
		web.ignoring()     // added 10/03/26
        .antMatchers(
            "/javax.faces.resource/**",  //  JSF/PrimeFaces resources
            "/resources/**",             //  images, CSS custom
            "/images/**",      // <-- ADD THIS 26/06/26
            "/webjars/**",               //  sockjs, stomp
            "/css/**",
            "/js/**",
            "/favicon.ico",
            "/*.png",
            "/*.ico"
        );
    
    }
	
	@Bean
	public SessionRegistry sessionRegistry() {
	    SessionRegistry sessionRegistry = new SessionRegistryImpl();
	    return sessionRegistry;
	}
	
	@Bean
	public static ServletListenerRegistrationBean<HttpSessionEventPublisher> httpSessionEventPublisher() {
	    return new ServletListenerRegistrationBean<HttpSessionEventPublisher>(new HttpSessionEventPublisher());
	}
	
	@Bean
	public UserDetailsService userDetailsServiceBean() throws Exception {
	    return new MyUserDetailsService();
	}
}
