package com.manjeplus.service;

import com.manjeplus.model.Delivery;

import java.util.List;
import java.util.Map;

/**
 * Service de gestion des livraisons.
 * Gere l'assignation, le suivi et la completion des livraisons.
 */
public interface DeliveryService {

    /** Voir les livraisons disponibles (commandes pretes) */
    List<Map<String, Object>> getAvailableDeliveries();

    /** Livreur accepte une livraison */
    Map<String, Object> acceptDelivery(String driverEmail, Long orderId);

    /** Livreur marque la commande comme recuperee au restaurant */
    Map<String, Object> markPickedUp(String driverEmail, Long deliveryId);

    /** Livreur marque la commande comme livree */
    Map<String, Object> markDelivered(String driverEmail, Long deliveryId);

    /** Mettre a jour la position GPS du livreur (pour le tracking temps reel) */
    void updateDriverLocation(String driverEmail, Long deliveryId, Double lat, Double lng);

    /** Obtenir les infos de livraison d'une commande (pour le client) */
    Map<String, Object> getDeliveryInfo(Long orderId);

    /** Historique des livraisons d'un livreur */
    List<Map<String, Object>> getDriverDeliveryHistory(String driverEmail);
}
