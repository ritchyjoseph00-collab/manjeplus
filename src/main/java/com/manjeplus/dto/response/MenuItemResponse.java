package com.manjeplus.dto.response;

/**
 * DTO de reponse pour un plat du menu.
 */
public class MenuItemResponse {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
    private boolean available;

    public MenuItemResponse() {}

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

    // === BUILDER ===
    public static MenuItemResponseBuilder builder() { return new MenuItemResponseBuilder(); }

    public static class MenuItemResponseBuilder {
        private final MenuItemResponse m = new MenuItemResponse();
        public MenuItemResponseBuilder id(Long v) { m.id = v; return this; }
        public MenuItemResponseBuilder name(String v) { m.name = v; return this; }
        public MenuItemResponseBuilder description(String v) { m.description = v; return this; }
        public MenuItemResponseBuilder price(Double v) { m.price = v; return this; }
        public MenuItemResponseBuilder category(String v) { m.category = v; return this; }
        public MenuItemResponseBuilder imageUrl(String v) { m.imageUrl = v; return this; }
        public MenuItemResponseBuilder available(boolean v) { m.available = v; return this; }
        public MenuItemResponse build() { return m; }
    }
}