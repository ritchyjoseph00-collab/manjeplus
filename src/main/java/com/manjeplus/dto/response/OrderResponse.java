package com.manjeplus.dto.response;

import com.manjeplus.model.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de reponse pour une commande.
 */
public class OrderResponse {

    private Long id;
    private String orderNumber;
    private String clientName;
    private String clientPhone;
    private Long restaurantId;
    private String restaurantName;
    private List<OrderItemResponse> items;
    private OrderStatus status;
    private Double totalAmount;
    private Double deliveryFee;
    private String deliveryAddress;
    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deliveredAt;

    public OrderResponse() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getClientPhone() { return clientPhone; }
    public void setClientPhone(String clientPhone) { this.clientPhone = clientPhone; }

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public List<OrderItemResponse> getItems() { return items; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public Double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(Double deliveryFee) { this.deliveryFee = deliveryFee; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public Double getDeliveryLatitude() { return deliveryLatitude; }
    public void setDeliveryLatitude(Double deliveryLatitude) { this.deliveryLatitude = deliveryLatitude; }

    public Double getDeliveryLongitude() { return deliveryLongitude; }
    public void setDeliveryLongitude(Double deliveryLongitude) { this.deliveryLongitude = deliveryLongitude; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }

    // === BUILDER ===
    public static OrderResponseBuilder builder() { return new OrderResponseBuilder(); }

    public static class OrderResponseBuilder {
        private final OrderResponse o = new OrderResponse();
        public OrderResponseBuilder id(Long v) { o.id = v; return this; }
        public OrderResponseBuilder orderNumber(String v) { o.orderNumber = v; return this; }
        public OrderResponseBuilder clientName(String v) { o.clientName = v; return this; }
        public OrderResponseBuilder clientPhone(String v) { o.clientPhone = v; return this; }
        public OrderResponseBuilder restaurantId(Long v) { o.restaurantId = v; return this; }
        public OrderResponseBuilder restaurantName(String v) { o.restaurantName = v; return this; }
        public OrderResponseBuilder items(List<OrderItemResponse> v) { o.items = v; return this; }
        public OrderResponseBuilder status(OrderStatus v) { o.status = v; return this; }
        public OrderResponseBuilder totalAmount(Double v) { o.totalAmount = v; return this; }
        public OrderResponseBuilder deliveryFee(Double v) { o.deliveryFee = v; return this; }
        public OrderResponseBuilder deliveryAddress(String v) { o.deliveryAddress = v; return this; }
        public OrderResponseBuilder deliveryLatitude(Double v) { o.deliveryLatitude = v; return this; }
        public OrderResponseBuilder deliveryLongitude(Double v) { o.deliveryLongitude = v; return this; }
        public OrderResponseBuilder notes(String v) { o.notes = v; return this; }
        public OrderResponseBuilder createdAt(LocalDateTime v) { o.createdAt = v; return this; }
        public OrderResponseBuilder updatedAt(LocalDateTime v) { o.updatedAt = v; return this; }
        public OrderResponseBuilder deliveredAt(LocalDateTime v) { o.deliveredAt = v; return this; }
        public OrderResponse build() { return o; }
    }

    /**
     * Sous-DTO pour un article de la commande.
     */
    public static class OrderItemResponse {
        private Long menuItemId;
        private String menuItemName;
        private Integer quantity;
        private Double unitPrice;
        private Double subTotal;

        public OrderItemResponse() {}

        public Long getMenuItemId() { return menuItemId; }
        public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

        public String getMenuItemName() { return menuItemName; }
        public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public Double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }

        public Double getSubTotal() { return subTotal; }
        public void setSubTotal(Double subTotal) { this.subTotal = subTotal; }

        // === BUILDER ===
        public static OrderItemResponseBuilder builder() { return new OrderItemResponseBuilder(); }

        public static class OrderItemResponseBuilder {
            private final OrderItemResponse oi = new OrderItemResponse();
            public OrderItemResponseBuilder menuItemId(Long v) { oi.menuItemId = v; return this; }
            public OrderItemResponseBuilder menuItemName(String v) { oi.menuItemName = v; return this; }
            public OrderItemResponseBuilder quantity(Integer v) { oi.quantity = v; return this; }
            public OrderItemResponseBuilder unitPrice(Double v) { oi.unitPrice = v; return this; }
            public OrderItemResponseBuilder subTotal(Double v) { oi.subTotal = v; return this; }
            public OrderItemResponse build() { return oi; }
        }
    }
}