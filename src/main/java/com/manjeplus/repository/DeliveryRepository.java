package com.manjeplus.repository;

import com.manjeplus.model.Delivery;
import com.manjeplus.model.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entite Delivery (livraisons).
 */
@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    /** Trouver la livraison d'une commande */
    Optional<Delivery> findByOrderId(Long orderId);

    /** Trouver toutes les livraisons d'un livreur */
    List<Delivery> findByDeliveryPersonIdOrderByCreatedAtDesc(Long deliveryPersonId);

    /** Trouver les livraisons actives d'un livreur (pas encore livrees) */
    List<Delivery> findByDeliveryPersonIdAndStatusNot(Long deliveryPersonId, DeliveryStatus status);

    /** Trouver les livraisons disponibles (en attente d'un livreur) */
    List<Delivery> findByStatus(DeliveryStatus status);

    /** Verifier si un livreur a deja une livraison en cours */
    boolean existsByDeliveryPersonIdAndStatusIn(Long deliveryPersonId, List<DeliveryStatus> statuses);
}
