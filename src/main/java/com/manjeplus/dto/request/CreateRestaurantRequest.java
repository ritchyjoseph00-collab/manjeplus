package com.manjeplus.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

/**
 * DTO pour la creation d'un restaurant par l'ADMIN.
 */
public class CreateRestaurantRequest {

    @NotBlank(message = "Le nom du proprietaire est obligatoire")
    private String ownerName;

    @NotBlank(message = "L'email du proprietaire est obligatoire")
    @Email(message = "Format d'email invalide")
    private String ownerEmail;

    @NotBlank(message = "Le telephone du proprietaire est obligatoire")
    private String ownerPhone;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caracteres")
    private String ownerPassword;

    @NotBlank(message = "Le nom du restaurant est obligatoire")
    private String restaurantName;

    private String description;

    @NotBlank(message = "Le type de cuisine est obligatoire")
    private String cuisineType;

    @NotBlank(message = "L'adresse du restaurant est obligatoire")
    private String address;

    @NotNull(message = "La latitude est obligatoire")
    private Double latitude;

    @NotNull(message = "La longitude est obligatoire")
    private Double longitude;

    private String phone;

    // NOUVEAU: champ pour stocker le chemin de l'image uploadee
    private String imageUrl;

    private LocalTime openingTime;
    private LocalTime closingTime;
    private Double deliveryFee;
    private Integer estimatedPrepTime;

    public CreateRestaurantRequest() {}

    // === GETTERS / SETTERS ===

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }

    public String getOwnerPassword() { return ownerPassword; }
    public void setOwnerPassword(String ownerPassword) { this.ownerPassword = ownerPassword; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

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

    // NOUVEAU: getter/setter pour imageUrl
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public LocalTime getOpeningTime() { return openingTime; }
    public void setOpeningTime(LocalTime openingTime) { this.openingTime = openingTime; }

    public LocalTime getClosingTime() { return closingTime; }
    public void setClosingTime(LocalTime closingTime) { this.closingTime = closingTime; }

    public Double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(Double deliveryFee) { this.deliveryFee = deliveryFee; }

    public Integer getEstimatedPrepTime() { return estimatedPrepTime; }
    public void setEstimatedPrepTime(Integer estimatedPrepTime) { this.estimatedPrepTime = estimatedPrepTime; }
}
