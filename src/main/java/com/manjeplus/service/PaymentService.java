package com.manjeplus.service;

import java.util.Map;

/**
 * Service de paiement MonCash.
 * Gere l'initiation des paiements, les callbacks et la verification.
 */
public interface PaymentService {

    /** Initier un paiement MonCash pour une commande - retourne l'URL de redirection */
    Map<String, String> initiatePayment(Long orderId, String clientEmail);

    /** Traiter le callback MonCash apres paiement (appele par MonCash) */
    void handlePaymentCallback(String transactionId);

    /** Verifier le statut d'un paiement pour une commande */
    Map<String, Object> getPaymentStatus(Long orderId);
}
