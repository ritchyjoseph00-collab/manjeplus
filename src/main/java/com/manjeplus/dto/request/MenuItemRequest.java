package com.manjeplus.dto.request;

import jakarta.validation.constraints.*;

/**
 * DTO pour ajouter ou modifier un plat dans le menu.
 */
public class MenuItemRequest {

    @NotBlank(message = "Le nom du plat est obligatoire")
    private String name;

    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @Positive(message = "Le prix doit etre positif")
    private Double price;

    @NotBlank(message = "La categorie est obligatoire")
    private String category;

    private String imageUrl;
    private boolean available = true;

    public MenuItemRequest() {}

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
}