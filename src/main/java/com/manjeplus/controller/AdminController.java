package com.manjeplus.controller;

import com.manjeplus.dto.request.CreateDeliveryPersonRequest;
import com.manjeplus.dto.request.CreateRestaurantRequest;
import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.dto.response.RestaurantResponse;
import com.manjeplus.model.Restaurant;
import com.manjeplus.model.User;
import com.manjeplus.service.AdminService;
import com.manjeplus.repository.RestaurantRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final RestaurantRepository restaurantRepository;

    @Autowired
    public AdminController(AdminService adminService, RestaurantRepository restaurantRepository) {
        this.adminService = adminService;
        this.restaurantRepository = restaurantRepository;
    }

    @PostMapping("/restaurants")
    public ResponseEntity<ApiResponse<RestaurantResponse>> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequest request) {
        RestaurantResponse restaurant = adminService.createRestaurant(request);
        return ResponseEntity.ok(ApiResponse.success("Restaurant cree avec succes", restaurant));
    }

    @PostMapping("/delivery-persons")
    public ResponseEntity<ApiResponse<User>> createDeliveryPerson(
            @Valid @RequestBody CreateDeliveryPersonRequest request) {
        User driver = adminService.createDeliveryPerson(request);
        return ResponseEntity.ok(ApiResponse.success("Livreur cree avec succes", driver));
    }

    @GetMapping("/restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getAllRestaurants() {
        return ResponseEntity.ok(ApiResponse.success("Liste des restaurants", adminService.getAllRestaurants()));
    }

    @GetMapping("/delivery-persons")
    public ResponseEntity<ApiResponse<List<User>>> getAllDeliveryPersons() {
        return ResponseEntity.ok(ApiResponse.success("Liste des livreurs", adminService.getAllDeliveryPersons()));
    }

    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleUserStatus(@PathVariable Long id) {
        adminService.toggleUserStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Statut mis a jour"));
    }

    /** Toggle ouvert/ferme d'un restaurant */
    @PutMapping("/restaurants/{id}/toggle-open")
    public ResponseEntity<ApiResponse<Void>> toggleRestaurantOpen(@PathVariable Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant non trouve"));
        restaurant.setOpen(!restaurant.isOpen());
        restaurantRepository.save(restaurant);
        return ResponseEntity.ok(ApiResponse.success(
                restaurant.isOpen() ? "Restaurant ouvert" : "Restaurant ferme"));
    }
}