package com.manjeplus.exception;

/**
 * Exception lancee quand une ressource demandee n'existe pas en base.
 * Ex: Restaurant avec ID 999, commande inexistante, utilisateur introuvable.
 * Retourne automatiquement un HTTP 404 grace au GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " avec l'ID " + id + " n'existe pas");
    }
}
