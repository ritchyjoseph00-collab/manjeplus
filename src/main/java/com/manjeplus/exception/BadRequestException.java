package com.manjeplus.exception;

/**
 * Exception lancee pour les erreurs metier (logique de l'application).
 * Ex: "Cette commande a deja ete payee", "Le restaurant est ferme", "Email deja utilise".
 * Retourne automatiquement un HTTP 400 grace au GlobalExceptionHandler.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
