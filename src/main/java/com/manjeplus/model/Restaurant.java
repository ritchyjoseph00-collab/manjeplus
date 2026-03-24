package com.manjeplus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entite Restaurant - Lie a un User avec role RESTAURANT.
 */
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String cuisineType;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    private String phone;
    private String imageUrl;
    private LocalTime openingTime;
    private LocalTime closingTime;

    @Column(nullable = false)
    private Double rating = 0.0;

    @Column(nullable = false)
    private Integer totalRatings = 0;

    @Column(nullable = false)
    private Double deliveryFee = 0.0;

    private Integer estimatedPrepTime;

    @Column(nullable = false)
    private boolean open = true;

    @Column(nullable = false)
    private boolean active = true;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false, unique = true)
    private User owner;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MenuItem> menuItems = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public Restaurant() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCuisineType() { return cuisineType; }
    public void setCuisineType(String cuisineType) { this.cuisineType = cuisineType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public LocalTime getOpeningTime() { return openingTime; }
    public void setOpeningTime(LocalTime openingTime) { this.openingTime = openingTime; }

    public LocalTime getClosingTime() { return closingTime; }
    public void setClosingTime(LocalTime closingTime) { this.closingTime = closingTime; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getTotalRatings() { return totalRatings; }
    public void setTotalRatings(Integer totalRatings) { this.totalRatings = totalRatings; }

    public Double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(Double deliveryFee) { this.deliveryFee = deliveryFee; }

    public Integer getEstimatedPrepTime() { return estimatedPrepTime; }
    public void setEstimatedPrepTime(Integer estimatedPrepTime) { this.estimatedPrepTime = estimatedPrepTime; }

    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public List<MenuItem> getMenuItems() { return menuItems; }
    public void setMenuItems(List<MenuItem> menuItems) { this.menuItems = menuItems; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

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
    public static RestaurantBuilder builder() { return new RestaurantBuilder(); }

    public static class RestaurantBuilder {
        private final Restaurant r = new Restaurant();
        public RestaurantBuilder name(String v) { r.name = v; return this; }
        public RestaurantBuilder description(String v) { r.description = v; return this; }
        public RestaurantBuilder cuisineType(String v) { r.cuisineType = v; return this; }
        public RestaurantBuilder address(String v) { r.address = v; return this; }
        public RestaurantBuilder latitude(Double v) { r.latitude = v; return this; }
        public RestaurantBuilder longitude(Double v) { r.longitude = v; return this; }
        public RestaurantBuilder phone(String v) { r.phone = v; return this; }
        public RestaurantBuilder imageUrl(String v) { r.imageUrl = v; return this; }
        public RestaurantBuilder openingTime(LocalTime v) { r.openingTime = v; return this; }
        public RestaurantBuilder closingTime(LocalTime v) { r.closingTime = v; return this; }
        public RestaurantBuilder rating(Double v) { r.rating = v; return this; }
        public RestaurantBuilder totalRatings(Integer v) { r.totalRatings = v; return this; }
        public RestaurantBuilder deliveryFee(Double v) { r.deliveryFee = v; return this; }
        public RestaurantBuilder estimatedPrepTime(Integer v) { r.estimatedPrepTime = v; return this; }
        public RestaurantBuilder open(boolean v) { r.open = v; return this; }
        public RestaurantBuilder active(boolean v) { r.active = v; return this; }
        public RestaurantBuilder owner(User v) { r.owner = v; return this; }
        public Restaurant build() { return r; }
    }
}