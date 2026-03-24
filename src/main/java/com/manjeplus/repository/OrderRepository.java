package com.manjeplus.repository;

import com.manjeplus.model.Order;
import com.manjeplus.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entite Order (commandes).
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Trouver une commande par son numero unique */
    Optional<Order> findByOrderNumber(String orderNumber);

    /** Trouver toutes les commandes d'un client */
    List<Order> findByClientIdOrderByCreatedAtDesc(Long clientId);

    /** Trouver toutes les commandes d'un restaurant */
    List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);

    /** Trouver les commandes d'un restaurant par statut */
    List<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);

    /** Trouver les commandes pretes pour livraison (pour les livreurs) */
    List<Order> findByStatus(OrderStatus status);

    /** Trouver les commandes actives d'un client (pas encore livrees/annulees) */
    List<Order> findByClientIdAndStatusNotIn(Long clientId, List<OrderStatus> statuses);
}
