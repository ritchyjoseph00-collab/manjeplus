package com.manjeplus.dto.response;

import java.time.LocalTime;
import java.util.List;

/**
 * DTO de reponse pour un restaurant.
 */
public class RestaurantResponse {

    private Long id;
    private String name;
    private String description;
    private String cuisineType;
    private String address;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String imageUrl;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Double rating;
    private Integer totalRatings;
    private Double deliveryFee;
    private Integer estimatedPrepTime;
    private boolean open;
    private List<MenuItemResponse> menuItems;

    public RestaurantResponse() {}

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

    public List<MenuItemResponse> getMenuItems() { return menuItems; }
    public void setMenuItems(List<MenuItemResponse> menuItems) { this.menuItems = menuItems; }

    // === BUILDER ===
    public static RestaurantResponseBuilder builder() { return new RestaurantResponseBuilder(); }

    public static class RestaurantResponseBuilder {
        private final RestaurantResponse r = new RestaurantResponse();
        public RestaurantResponseBuilder id(Long v) { r.id = v; return this; }
        public RestaurantResponseBuilder name(String v) { r.name = v; return this; }
        public RestaurantResponseBuilder description(String v) { r.description = v; return this; }
        public RestaurantResponseBuilder cuisineType(String v) { r.cuisineType = v; return this; }
        public RestaurantResponseBuilder address(String v) { r.address = v; return this; }
        public RestaurantResponseBuilder latitude(Double v) { r.latitude = v; return this; }
        public RestaurantResponseBuilder longitude(Double v) { r.longitude = v; return this; }
        public RestaurantResponseBuilder phone(String v) { r.phone = v; return this; }
        public RestaurantResponseBuilder imageUrl(String v) { r.imageUrl = v; return this; }
        public RestaurantResponseBuilder openingTime(LocalTime v) { r.openingTime = v; return this; }
        public RestaurantResponseBuilder closingTime(LocalTime v) { r.closingTime = v; return this; }
        public RestaurantResponseBuilder rating(Double v) { r.rating = v; return this; }
        public RestaurantResponseBuilder totalRatings(Integer v) { r.totalRatings = v; return this; }
        public RestaurantResponseBuilder deliveryFee(Double v) { r.deliveryFee = v; return this; }
        public RestaurantResponseBuilder estimatedPrepTime(Integer v) { r.estimatedPrepTime = v; return this; }
        public RestaurantResponseBuilder open(boolean v) { r.open = v; return this; }
        public RestaurantResponseBuilder menuItems(List<MenuItemResponse> v) { r.menuItems = v; return this; }
        public RestaurantResponse build() { return r; }
    }
}