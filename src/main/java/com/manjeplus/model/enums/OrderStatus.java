package com.manjeplus.model.enums;

/**
 * Cycle de vie d'une commande :
 * CREATED -> PAID -> PREPARING -> READY -> ON_THE_WAY -> DELIVERED
 * A tout moment : CANCELLED ou REFUSED
 */
public enum OrderStatus {
    CREATED,      // Commande creee par le client
    PAID,         // Paiement MonCash confirme
    PREPARING,    // Restaurant prepare la commande
    READY,        // Commande prete, en attente d'un livreur
    ON_THE_WAY,   // Livreur en route vers le client
    DELIVERED,    // Commande livree avec succes
    CANCELLED,    // Commande annulee
    REFUSED       // Commande refusee par le restaurant
}
