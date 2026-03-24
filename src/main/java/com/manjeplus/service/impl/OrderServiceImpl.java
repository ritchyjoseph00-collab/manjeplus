package com.manjeplus.service.impl;

import com.manjeplus.dto.request.CreateOrderRequest;
import com.manjeplus.dto.response.OrderResponse;
import com.manjeplus.exception.BadRequestException;
import com.manjeplus.exception.ResourceNotFoundException;
import com.manjeplus.model.*;
import com.manjeplus.model.enums.OrderStatus;
import com.manjeplus.repository.*;
import com.manjeplus.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gere la creation, le suivi et les changements de statut des commandes.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
                            UserRepository userRepository,
                            RestaurantRepository restaurantRepository,
                            MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(String clientEmail, CreateOrderRequest request) {
        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new BadRequestException("Client non trouve"));

        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", request.getRestaurantId()));

        if (!restaurant.isOpen() || !restaurant.isActive()) {
            throw new BadRequestException("Ce restaurant est actuellement ferme");
        }

        Order order = Order.builder()
                .client(client)
                .restaurant(restaurant)
                .status(OrderStatus.CREATED)
                .deliveryAddress(request.getDeliveryAddress())
                .deliveryLatitude(request.getDeliveryLatitude())
                .deliveryLongitude(request.getDeliveryLongitude())
                .notes(request.getNotes())
                .deliveryFee(restaurant.getDeliveryFee())
                .items(new ArrayList<>())
                .build();

        double subtotal = 0.0;
        for (CreateOrderRequest.OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plat", itemReq.getMenuItemId()));

            if (!menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BadRequestException("Le plat '" + menuItem.getName() + "' n'appartient pas a ce restaurant");
            }
            if (!menuItem.isAvailable()) {
                throw new BadRequestException("Le plat '" + menuItem.getName() + "' n'est pas disponible");
            }

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(menuItem.getPrice())
                    .build();

            order.getItems().add(orderItem);
            subtotal += menuItem.getPrice() * itemReq.getQuantity();
        }

        order.setTotalAmount(subtotal + restaurant.getDeliveryFee());
        order = orderRepository.save(order);
        return mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getClientOrders(String clientEmail) {
        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new BadRequestException("Client non trouve"));
        return orderRepository.findByClientIdOrderByCreatedAtDesc(client.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public OrderResponse getOrderById(Long orderId, String clientEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", orderId));
        if (!order.getClient().getEmail().equals(clientEmail)) {
            throw new BadRequestException("Cette commande ne vous appartient pas");
        }
        return mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getRestaurantOrders(String ownerEmail) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouve"));
        Restaurant restaurant = restaurantRepository.findByOwner(owner)
                .orElseThrow(() -> new BadRequestException("Aucun restaurant associe"));
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurant.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getRestaurantOrdersByStatus(String ownerEmail, OrderStatus status) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouve"));
        Restaurant restaurant = restaurantRepository.findByOwner(owner)
                .orElseThrow(() -> new BadRequestException("Aucun restaurant associe"));
        return orderRepository.findByRestaurantIdAndStatus(restaurant.getId(), status)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse acceptOrder(String ownerEmail, Long orderId) {
        Order order = getOrderForRestaurant(ownerEmail, orderId);
        if (order.getStatus() != OrderStatus.PAID) {
            throw new BadRequestException("Seules les commandes payees peuvent etre acceptees");
        }
        order.setStatus(OrderStatus.PREPARING);
        return mapToResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse refuseOrder(String ownerEmail, Long orderId) {
        Order order = getOrderForRestaurant(ownerEmail, orderId);
        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.CREATED) {
            throw new BadRequestException("Cette commande ne peut plus etre refusee");
        }
        order.setStatus(OrderStatus.REFUSED);
        return mapToResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse markOrderReady(String ownerEmail, Long orderId) {
        Order order = getOrderForRestaurant(ownerEmail, orderId);
        if (order.getStatus() != OrderStatus.PREPARING) {
            throw new BadRequestException("Seules les commandes en preparation peuvent etre marquees pretes");
        }
        order.setStatus(OrderStatus.READY);
        return mapToResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", orderId));
        order.setStatus(status);
        if (status == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        return mapToResponse(orderRepository.save(order));
    }

    @Override
    public List<OrderResponse> getReadyOrders() {
        return orderRepository.findByStatus(OrderStatus.READY)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // === UTILITAIRES ===

    private Order getOrderForRestaurant(String ownerEmail, Long orderId) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouve"));
        Restaurant restaurant = restaurantRepository.findByOwner(owner)
                .orElseThrow(() -> new BadRequestException("Aucun restaurant associe"));
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande", orderId));
        if (!order.getRestaurant().getId().equals(restaurant.getId())) {
            throw new BadRequestException("Cette commande n'appartient pas a votre restaurant");
        }
        return order;
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> items = order.getItems().stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .menuItemId(item.getMenuItem().getId())
                        .menuItemName(item.getMenuItem().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subTotal(item.getSubTotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .clientName(order.getClient().getName())
                .clientPhone(order.getClient().getPhone())
                .restaurantId(order.getRestaurant().getId())
                .restaurantName(order.getRestaurant().getName())
                .items(items)
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .deliveryFee(order.getDeliveryFee())
                .deliveryAddress(order.getDeliveryAddress())
                .deliveryLatitude(order.getDeliveryLatitude())
                .deliveryLongitude(order.getDeliveryLongitude())
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .deliveredAt(order.getDeliveredAt())
                .build();
    }
}