package com.ufund.api.ufundapi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
/**
 * Spring MVC configuration for the API application.
 *
 * Currently configures CORS to allow the local Angular dev servers
 * to call the API during development.
 */
public class WebConfig implements WebMvcConfigurer {

    @Override
    /**
     * Configure Cross-Origin Resource Sharing (CORS) for all endpoints.
     * Allows Angular dev servers on localhost to interact with the API.
     */
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:4200", "http://localhost:4000")
                .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }
}
