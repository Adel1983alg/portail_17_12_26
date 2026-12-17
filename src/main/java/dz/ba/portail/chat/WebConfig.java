package dz.ba.portail.chat;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
@EnableWebMvc
@ConditionalOnProperty(name = "chat.enabled", havingValue = "true")
public class WebConfig implements WebMvcConfigurer {

	  @Override
	  public void addResourceHandlers(ResourceHandlerRegistry registry) {
		  registry.addResourceHandler("/resources/**").addResourceLocations("/resources/");
		  registry.addResourceHandler("/webjars/**").addResourceLocations("/webjars/");
	  }
	  
}	  
