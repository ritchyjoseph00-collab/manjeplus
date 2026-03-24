package com.manjeplus.dto.request;

import jakarta.validation.constraints.*;
import java.util.List;

/**
 * DTO pour passer une commande.
 */
public class CreateOrderRequest {

    @NotNull(message = "L'ID du restaurant est obligatoire")
    private Long restaurantId;

    @NotEmpty(message = "La commande doit contenir au moins un article")
    private List<OrderItemRequest> items;

    @NotBlank(message = "L'adresse de livraison est obligatoire")
    private String deliveryAddress;

    private Double deliveryLatitude;
    private Double deliveryLongitude;
    private String notes;

    public CreateOrderRequest() {}

    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }

    public List<OrderItemRequest> getItems() { return items; }
    public void setItems(List<OrderItemRequest> items) { this.items = items; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public Double getDeliveryLatitude() { return deliveryLatitude; }
    public void setDeliveryLatitude(Double deliveryLatitude) { this.deliveryLatitude = deliveryLatitude; }

    public Double getDeliveryLongitude() { return deliveryLongitude; }
    public void setDeliveryLongitude(Double deliveryLongitude) { this.deliveryLongitude = deliveryLongitude; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    /**
     * Sous-DTO pour un article de la commande.
     */
    public static class OrderItemRequest {
        @NotNull(message = "L'ID du plat est obligatoire")
        private Long menuItemId;

        @NotNull(message = "La quantite est obligatoire")
        @Min(value = 1, message = "La quantite minimale est 1")
        private Integer quantity;

        public OrderItemRequest() {}

        public Long getMenuItemId() { return menuItemId; }
        public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}