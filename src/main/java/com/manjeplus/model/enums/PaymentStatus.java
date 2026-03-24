package com.manjeplus.model.enums;

/**
 * Statuts de paiement MonCash :
 * PENDING -> COMPLETED ou FAILED, eventuellement REFUNDED
 */
public enum PaymentStatus {
    PENDING,     // En attente de confirmation MonCash
    COMPLETED,   // Paiement confirme et recu
    FAILED,      // Paiement echoue
    REFUNDED     // Paiement rembourse
}
