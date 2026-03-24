package com.manjeplus.service;

import com.manjeplus.dto.request.CreateOrderRequest;
import com.manjeplus.dto.response.OrderResponse;
import com.manjeplus.model.enums.OrderStatus;

import java.util.List;

/**
 * Service de gestion des commandes.
 * Gere tout le cycle de vie : creation, paiement, preparation, livraison.
 */
public interface OrderService {

    /** Client : creer une nouvelle commande */
    OrderResponse createOrder(String clientEmail, CreateOrderRequest request);

    /** Client : voir ses commandes */
    List<OrderResponse> getClientOrders(String clientEmail);

    /** Client : voir une commande specifique */
    OrderResponse getOrderById(Long orderId, String clientEmail);

    /** Restaurant : voir les commandes de son restaurant */
    List<OrderResponse> getRestaurantOrders(String ownerEmail);

    /** Restaurant : voir les commandes par statut */
    List<OrderResponse> getRestaurantOrdersByStatus(String ownerEmail, OrderStatus status);

    /** Restaurant : accepter une commande (PAID -> PREPARING) */
    OrderResponse acceptOrder(String ownerEmail, Long orderId);

    /** Restaurant : refuser une commande */
    OrderResponse refuseOrder(String ownerEmail, Long orderId);

    /** Restaurant : marquer commande comme prete (PREPARING -> READY) */
    OrderResponse markOrderReady(String ownerEmail, Long orderId);

    /** Mettre a jour le statut d'une commande (usage interne) */
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);

    /** Obtenir les commandes pretes pour livraison */
    List<OrderResponse> getReadyOrders();
}
