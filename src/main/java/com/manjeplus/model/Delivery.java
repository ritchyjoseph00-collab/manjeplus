package com.manjeplus.model;

import com.manjeplus.model.enums.DeliveryStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entite Delivery - Une livraison assignee a un livreur.
 * Position GPS mise a jour en temps reel via WebSocket.
 */
@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_person_id")
    private User deliveryPerson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    private Double currentLatitude;
    private Double currentLongitude;
    private Double estimatedDistance;
    private Integer estimatedTime;
    private Integer rating;
    private String ratingComment;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;

    public Delivery() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public User getDeliveryPerson() { return deliveryPerson; }
    public void setDeliveryPerson(User deliveryPerson) { this.deliveryPerson = deliveryPerson; }

    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }

    public Double getCurrentLatitude() { return currentLatitude; }
    public void setCurrentLatitude(Double currentLatitude) { this.currentLatitude = currentLatitude; }

    public Double getCurrentLongitude() { return currentLongitude; }
    public void setCurrentLongitude(Double currentLongitude) { this.currentLongitude = currentLongitude; }

    public Double getEstimatedDistance() { return estimatedDistance; }
    public void setEstimatedDistance(Double estimatedDistance) { this.estimatedDistance = estimatedDistance; }

    public Integer getEstimatedTime() { return estimatedTime; }
    public void setEstimatedTime(Integer estimatedTime) { this.estimatedTime = estimatedTime; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getRatingComment() { return ratingComment; }
    public void setRatingComment(String ratingComment) { this.ratingComment = ratingComment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public LocalDateTime getPickedUpAt() { return pickedUpAt; }
    public void setPickedUpAt(LocalDateTime pickedUpAt) { this.pickedUpAt = pickedUpAt; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // === BUILDER ===
    public static DeliveryBuilder builder() { return new DeliveryBuilder(); }

    public static class DeliveryBuilder {
        private final Delivery d = new Delivery();
        public DeliveryBuilder order(Order v) { d.order = v; return this; }
        public DeliveryBuilder deliveryPerson(User v) { d.deliveryPerson = v; return this; }
        public DeliveryBuilder status(DeliveryStatus v) { d.status = v; return this; }
        public DeliveryBuilder currentLatitude(Double v) { d.currentLatitude = v; return this; }
        public DeliveryBuilder currentLongitude(Double v) { d.currentLongitude = v; return this; }
        public Delivery build() { return d; }
    }
}