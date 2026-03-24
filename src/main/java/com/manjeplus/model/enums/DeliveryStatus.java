package com.manjeplus.model.enums;

/**
 * Statuts d'une livraison :
 * AVAILABLE -> ASSIGNED -> PICKED_UP -> IN_TRANSIT -> DELIVERED
 */
public enum DeliveryStatus {
    AVAILABLE,    // Livreur disponible
    ASSIGNED,     // Livraison assignee au livreur
    PICKED_UP,    // Commande recuperee au restaurant
    IN_TRANSIT,   // En route vers le client
    DELIVERED     // Livree avec succes
}
