package com.manjeplus.model;

import jakarta.persistence.*;

/**
 * Entite OrderItem - Un article dans une commande (plat + quantite + prix).
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;

    @Column(nullable = false)
    private Integer quantity;

    /** Prix unitaire en HTG au moment de la commande */
    @Column(nullable = false)
    private Double unitPrice;

    public OrderItem() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }

    /** Sous-total = prix unitaire * quantite */
    @Transient
    public Double getSubTotal() { return unitPrice * quantity; }

    // === BUILDER ===
    public static OrderItemBuilder builder() { return new OrderItemBuilder(); }

    public static class OrderItemBuilder {
        private final OrderItem oi = new OrderItem();
        public OrderItemBuilder order(Order v) { oi.order = v; return this; }
        public OrderItemBuilder menuItem(MenuItem v) { oi.menuItem = v; return this; }
        public OrderItemBuilder quantity(Integer v) { oi.quantity = v; return this; }
        public OrderItemBuilder unitPrice(Double v) { oi.unitPrice = v; return this; }
        public OrderItem build() { return oi; }
    }
}