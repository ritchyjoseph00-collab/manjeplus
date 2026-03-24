package com.manjeplus.service.impl;

import com.manjeplus.exception.BadRequestException;
import com.manjeplus.exception.ResourceNotFoundException;
import com.manjeplus.model.*;
import com.manjeplus.model.enums.DeliveryStatus;
import com.manjeplus.model.enums.OrderStatus;
import com.manjeplus.repository.*;
import com.manjeplus.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Gere le cycle de livraison complet avec WebSocket pour le tracking GPS.
 */
@Service
public class DeliveryServiceImpl implements DeliveryService {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryServiceImpl.class);

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public DeliveryServiceImpl(DeliveryRepository deliveryRepository,
                               OrderRepository orderRepository,
                               UserRepository userRepository,
                               RestaurantRepository restaurantRepository,
                               SimpMessagingTemplate messagingTemplate) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public List<Map<String, Object>> getAvailableDeliveries() {
        List<Order> readyOrders = orderRepository.findByStatus(OrderStatus.READY);
        return readyOrders.stream().map(order -> {
            Map<String, Object> delivery = new HashMap<>();
            delivery.put("orderId", order.getId());
            delivery.put("orderNumber", order.getOrderNumber());
            delivery.put("restaurantName", order.getRestaurant().getName());
            delivery.put("restaurantAddress", order.getRestaurant().getAddress());
            delivery.put("restaurantLat", order.getRestaurant().getLatitude());
            delivery.put("restaurantLng", order.getRestaurant().getLongitude());
            delivery.put("deliveryAddress", order.getDeliveryAddress());
            delivery.put("deliveryLat", order.getDeliveryLatitude());
            delivery.put("deliveryLng", order.getDeliveryLongitude());
            delivery.put("totalAmount", order.getTotalAmount());
            delivery.put("deliveryFee", order.getDeliveryFee());
            return delivery;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Map<String, Object> acceptDelivery(String driverEmail, Long orderId) {
        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new BadRequestException("Livreur non trouve"));

        boolean hasActiveDelivery = deliveryRepository.existsByDeliveryPersonIdAndStatusIn(
                driver.getId(),
                Arrays.asList(DeliveryStatus.ASSIGNED, DeliveryStatus.PICKED_UP, DeliveryStatus.IN_TRANSIT));
        if (hasActiveDelivery) {
            throw new BadRequestException("Vous avez deja une livraison en cours");
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", orderId));
        if (order.getStatus() != OrderStatus.READY) {
            throw new BadRequestException("Cette commande n'est pas prete pour la livraison");
        }

        Delivery delivery = Delivery.builder()
                .order(order)
                .deliveryPerson(driver)
                .status(DeliveryStatus.ASSIGNED)
                .build();
        delivery = deliveryRepository.save(delivery);

        order.setStatus(OrderStatus.ON_THE_WAY);
        orderRepository.save(order);

        logger.info("Livraison {} acceptee par {} pour commande {}",
                delivery.getId(), driver.getName(), order.getOrderNumber());
        return mapDeliveryToResponse(delivery);
    }

    @Override
    @Transactional
    public Map<String, Object> markPickedUp(String driverEmail, Long deliveryId) {
        Delivery delivery = getDeliveryForDriver(driverEmail, deliveryId);
        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new BadRequestException("La livraison doit etre en statut ASSIGNED");
        }
        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(LocalDateTime.now());
        delivery = deliveryRepository.save(delivery);
        notifyClient(delivery, "Le livreur a recupere votre commande");
        return mapDeliveryToResponse(delivery);
    }

    @Override
    @Transactional
    public Map<String, Object> markDelivered(String driverEmail, Long deliveryId) {
        Delivery delivery = getDeliveryForDriver(driverEmail, deliveryId);
        if (delivery.getStatus() != DeliveryStatus.PICKED_UP
                && delivery.getStatus() != DeliveryStatus.IN_TRANSIT) {
            throw new BadRequestException("La commande doit etre recuperee ou en transit");
        }
        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(LocalDateTime.now());
        delivery = deliveryRepository.save(delivery);

        Order order = delivery.getOrder();
        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());
        orderRepository.save(order);

        notifyClient(delivery, "Votre commande a ete livree !");
        logger.info("Commande {} livree avec succes", order.getOrderNumber());
        return mapDeliveryToResponse(delivery);
    }

    @Override
    @Transactional
    public void updateDriverLocation(String driverEmail, Long deliveryId, Double lat, Double lng) {
        Delivery delivery = getDeliveryForDriver(driverEmail, deliveryId);
        delivery.setCurrentLatitude(lat);
        delivery.setCurrentLongitude(lng);
        if (delivery.getStatus() == DeliveryStatus.PICKED_UP) {
            delivery.setStatus(DeliveryStatus.IN_TRANSIT);
        }
        deliveryRepository.save(delivery);

        // Envoyer position au client via WebSocket
        Map<String, Object> locationUpdate = new HashMap<>();
        locationUpdate.put("deliveryId", deliveryId);
        locationUpdate.put("latitude", lat);
        locationUpdate.put("longitude", lng);
        locationUpdate.put("status", delivery.getStatus().name());
        locationUpdate.put("timestamp", LocalDateTime.now().toString());
        messagingTemplate.convertAndSend(
                "/topic/delivery/" + delivery.getOrder().getId(), locationUpdate);
    }

    @Override
    public Map<String, Object> getDeliveryInfo(Long orderId) {
        Delivery delivery = deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BadRequestException("Aucune livraison pour cette commande"));
        return mapDeliveryToResponse(delivery);
    }

    @Override
    public List<Map<String, Object>> getDriverDeliveryHistory(String driverEmail) {
        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new BadRequestException("Livreur non trouve"));
        return deliveryRepository.findByDeliveryPersonIdOrderByCreatedAtDesc(driver.getId())
                .stream().map(this::mapDeliveryToResponse).collect(Collectors.toList());
    }

    // === UTILITAIRES ===

    private Delivery getDeliveryForDriver(String driverEmail, Long deliveryId) {
        User driver = userRepository.findByEmail(driverEmail)
                .orElseThrow(() -> new BadRequestException("Livreur non trouve"));
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException("Livraison", deliveryId));
        if (!delivery.getDeliveryPerson().getId().equals(driver.getId())) {
            throw new BadRequestException("Cette livraison ne vous est pas assignee");
        }
        return delivery;
    }

    private void notifyClient(Delivery delivery, String message) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "STATUS_UPDATE");
        notification.put("message", message);
        notification.put("status", delivery.getStatus().name());
        notification.put("timestamp", LocalDateTime.now().toString());
        if (delivery.getCurrentLatitude() != null) {
            notification.put("latitude", delivery.getCurrentLatitude());
            notification.put("longitude", delivery.getCurrentLongitude());
        }
        messagingTemplate.convertAndSend(
                "/topic/delivery/" + delivery.getOrder().getId(), notification);
    }

    private Map<String, Object> mapDeliveryToResponse(Delivery d) {
        Map<String, Object> response = new HashMap<>();
        response.put("deliveryId", d.getId());
        response.put("orderId", d.getOrder().getId());
        response.put("orderNumber", d.getOrder().getOrderNumber());
        response.put("status", d.getStatus().name());
        response.put("driverName", d.getDeliveryPerson() != null ? d.getDeliveryPerson().getName() : null);
        response.put("driverPhone", d.getDeliveryPerson() != null ? d.getDeliveryPerson().getPhone() : null);
        response.put("currentLatitude", d.getCurrentLatitude());
        response.put("currentLongitude", d.getCurrentLongitude());
        response.put("restaurantName", d.getOrder().getRestaurant().getName());
        response.put("restaurantAddress", d.getOrder().getRestaurant().getAddress());
        response.put("restaurantLat", d.getOrder().getRestaurant().getLatitude());
        response.put("restaurantLng", d.getOrder().getRestaurant().getLongitude());
        response.put("deliveryAddress", d.getOrder().getDeliveryAddress());
        response.put("deliveryLat", d.getOrder().getDeliveryLatitude());
        response.put("deliveryLng", d.getOrder().getDeliveryLongitude());
        response.put("estimatedDistance", d.getEstimatedDistance());
        response.put("estimatedTime", d.getEstimatedTime());
        response.put("createdAt", d.getCreatedAt());
        response.put("pickedUpAt", d.getPickedUpAt());
        response.put("deliveredAt", d.getDeliveredAt());
        return response;
    }
}