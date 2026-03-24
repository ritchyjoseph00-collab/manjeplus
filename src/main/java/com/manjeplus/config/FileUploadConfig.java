package com.manjeplus.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * =============================================================
 *  FileUploadConfig - NOUVEAU FICHIER
 *  Configure Spring Boot pour servir les fichiers du dossier
 *  uploads/ comme des ressources statiques.
 * 
 *  Grace a cette config, quand le navigateur demande:
 *    /uploads/restaurants/abc123.jpg
 *  Spring va chercher le fichier dans:
 *    {projet}/uploads/restaurants/abc123.jpg
 * 
 *  PLACEMENT: src/main/java/com/manjeplus/config/
 * =============================================================
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Convertir le chemin relatif en chemin absolu
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

        // Mapper /uploads/** vers le dossier physique sur le disque
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath.toString() + "/");
    }
}
