package com.manjeplus.controller;

import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.dto.response.MenuItemResponse;
import com.manjeplus.dto.response.RestaurantResponse;
import com.manjeplus.exception.ResourceNotFoundException;
import com.manjeplus.model.MenuItem;
import com.manjeplus.model.Restaurant;
import com.manjeplus.repository.MenuItemRepository;
import com.manjeplus.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Endpoints publics pour les restaurants (pas besoin de token JWT).
 * Utilises par les clients pour parcourir les restaurants et menus.
 */
@RestController
@RequestMapping("/api/restaurants")
public class PublicRestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Autowired
    public PublicRestaurantController(RestaurantRepository restaurantRepository,
                                     MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    /** GET /api/restaurants - Tous les restaurants ouverts et actifs */
    @GetMapping
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantRepository.findByActiveTrueAndOpenTrue()
                .stream().map(this::mapRestaurant).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Restaurants disponibles", restaurants));
    }

    /** GET /api/restaurants/{id} - Detail d'un restaurant + son menu */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getRestaurant(@PathVariable Long id) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant", id));
        RestaurantResponse response = mapRestaurant(r);
        List<MenuItemResponse> items = menuItemRepository.findByRestaurantIdAndAvailableTrue(r.getId())
                .stream().map(this::mapMenuItem).collect(Collectors.toList());
        response.setMenuItems(items);
        return ResponseEntity.ok(ApiResponse.success("Restaurant", response));
    }

    /** GET /api/restaurants/nearby?lat=X&lng=Y&radius=Z - Restaurants proches */
    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getNearbyRestaurants(
            @RequestParam Double lat, @RequestParam Double lng,
            @RequestParam(defaultValue = "5") Double radius) {
        List<RestaurantResponse> restaurants = restaurantRepository.findNearbyRestaurants(lat, lng, radius)
                .stream().map(this::mapRestaurant).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Restaurants proches", restaurants));
    }

    /** GET /api/restaurants/search?q=XXX - Recherche par nom ou cuisine */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> searchRestaurants(
            @RequestParam String q) {
        List<RestaurantResponse> restaurants = restaurantRepository.searchByNameOrCuisine(q)
                .stream().map(this::mapRestaurant).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Resultats de recherche", restaurants));
    }

    /** GET /api/restaurants/menu/{restaurantId} - Menu d'un restaurant */
    @GetMapping("/menu/{restaurantId}")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getRestaurantMenu(
            @PathVariable Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException("Restaurant", restaurantId);
        }
        List<MenuItemResponse> items = menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId)
                .stream().map(this::mapMenuItem).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Menu", items));
    }

    // === MAPPERS ===

    private MenuItemResponse mapMenuItem(MenuItem item) {
        return MenuItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .category(item.getCategory())
                .imageUrl(item.getImageUrl())
                .available(item.isAvailable())
                .build();
    }

    private RestaurantResponse mapRestaurant(Restaurant r) {
        return RestaurantResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .description(r.getDescription())
                .cuisineType(r.getCuisineType())
                .address(r.getAddress())
                .latitude(r.getLatitude())
                .longitude(r.getLongitude())
                .phone(r.getPhone())
                .imageUrl(r.getImageUrl())
                .openingTime(r.getOpeningTime())
                .closingTime(r.getClosingTime())
                .rating(r.getRating())
                .totalRatings(r.getTotalRatings())
                .deliveryFee(r.getDeliveryFee())
                .estimatedPrepTime(r.getEstimatedPrepTime())
                .open(r.isOpen())
                .build();
    }
}