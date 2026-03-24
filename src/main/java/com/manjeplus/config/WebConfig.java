package com.manjeplus.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration Web MVC.
 * - Sert les fichiers statiques (images uploadees)
 * - Configure CORS pour le developpement local
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configure les handlers de ressources statiques.
     * Permet d'acceder aux images uploadees via /uploads/**
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }

    /**
     * Configure CORS pour autoriser les requetes depuis le frontend.
     * En production, restreindre aux domaines autorises.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
