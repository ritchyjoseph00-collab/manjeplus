package com.manjeplus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entite MenuItem - Un plat dans le menu d'un restaurant.
 * Prix en Gourdes Haitiennes (HTG).
 */
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private String category;

    private String imageUrl;

    @Column(nullable = false)
    private boolean available = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public MenuItem() {}

    // === GETTERS / SETTERS ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }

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
    public static MenuItemBuilder builder() { return new MenuItemBuilder(); }

    public static class MenuItemBuilder {
        private final MenuItem m = new MenuItem();
        public MenuItemBuilder name(String v) { m.name = v; return this; }
        public MenuItemBuilder description(String v) { m.description = v; return this; }
        public MenuItemBuilder price(Double v) { m.price = v; return this; }
        public MenuItemBuilder category(String v) { m.category = v; return this; }
        public MenuItemBuilder imageUrl(String v) { m.imageUrl = v; return this; }
        public MenuItemBuilder available(boolean v) { m.available = v; return this; }
        public MenuItemBuilder restaurant(Restaurant v) { m.restaurant = v; return this; }
        public MenuItem build() { return m; }
    }
}