package com.manjeplus.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * =============================================================
 *  FileUploadController - NOUVEAU FICHIER
 *  Gere le televersement d'images pour restaurants et plats.
 *  Les images sont sauvegardees dans le dossier uploads/
 *  et accessibles via /uploads/restaurants/xxx.jpg
 *  ou /uploads/menu-items/xxx.jpg
 * 
 *  PLACEMENT: src/main/java/com/manjeplus/controller/
 * =============================================================
 */
@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    // Dossier racine pour les uploads (configurable dans application.properties)
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Upload image pour un restaurant
     * POST /api/upload/restaurant-image
     * Requiert: authentification (ADMIN)
     */
    @PostMapping("/restaurant-image")
    public ResponseEntity<?> uploadRestaurantImage(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "restaurants");
    }

    /**
     * Upload image pour un plat du menu
     * POST /api/upload/menu-item-image
     * Requiert: authentification (RESTAURANT)
     */
    @PostMapping("/menu-item-image")
    public ResponseEntity<?> uploadMenuItemImage(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "menu-items");
    }

    /**
     * Methode commune pour gerer l'upload d'un fichier image.
     * - Valide le type (image uniquement) et la taille (max 5 Mo)
     * - Genere un nom unique avec UUID pour eviter les conflits
     * - Sauvegarde dans uploads/{subfolder}/
     * - Retourne le chemin URL utilisable dans <img src="...">
     */
    private ResponseEntity<?> handleUpload(MultipartFile file, String subfolder) {

        // --- Validation: fichier non vide ---
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Fichier vide"));
        }

        // --- Validation: type image uniquement ---
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Seules les images sont acceptees (JPG, PNG, etc.)"));
        }

        // --- Validation: taille max 5 Mo ---
        if (file.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "L'image ne doit pas depasser 5 Mo"));
        }

        try {
            // Creer le dossier s'il n'existe pas encore
            Path uploadPath = Paths.get(uploadDir, subfolder);
            Files.createDirectories(uploadPath);

            // Generer un nom de fichier unique (UUID + extension originale)
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // Sauvegarder le fichier sur le disque
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Retourner le chemin URL que le frontend pourra utiliser
            // Exemple: /uploads/restaurants/abc123.jpg
            String imageUrl = "/uploads/" + subfolder + "/" + filename;

            return ResponseEntity.ok(Map.of(
                "imageUrl", imageUrl,
                "message", "Image televersee avec succes"
            ));

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Erreur lors du televersement: " + e.getMessage()));
        }
    }
}
