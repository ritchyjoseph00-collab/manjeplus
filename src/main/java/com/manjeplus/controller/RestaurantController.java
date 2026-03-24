package com.manjeplus.controller;

import com.manjeplus.dto.request.MenuItemRequest;
import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.dto.response.MenuItemResponse;
import com.manjeplus.dto.response.RestaurantResponse;
import com.manjeplus.service.RestaurantMenuService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Dashboard du proprietaire de restaurant.
 * Gere le menu, les commandes et les parametres.
 */
@RestController
@RequestMapping("/api/restaurant")
@PreAuthorize("hasRole('RESTAURANT')")
public class RestaurantController {

    private final RestaurantMenuService menuService;

    @Autowired
    public RestaurantController(RestaurantMenuService menuService) {
        this.menuService = menuService;
    }

    /** GET /api/restaurant/my-restaurant */
    @GetMapping("/my-restaurant")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getMyRestaurant(Authentication auth) {
        RestaurantResponse restaurant = menuService.getMyRestaurant(auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Mon restaurant", restaurant));
    }

    /** GET /api/restaurant/menu */
    @GetMapping("/menu")
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> getMenu(Authentication auth) {
        List<MenuItemResponse> items = menuService.getMyMenu(auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Menu", items));
    }

    /** POST /api/restaurant/menu - Ajouter un plat */
    @PostMapping("/menu")
    public ResponseEntity<ApiResponse<MenuItemResponse>> addItem(
            Authentication auth, @Valid @RequestBody MenuItemRequest request) {
        MenuItemResponse item = menuService.addMenuItem(auth.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Plat ajoute", item));
    }

    /** PUT /api/restaurant/menu/{id} - Modifier un plat */
    @PutMapping("/menu/{id}")
    public ResponseEntity<ApiResponse<MenuItemResponse>> updateItem(
            Authentication auth, @PathVariable Long id,
            @Valid @RequestBody MenuItemRequest request) {
        MenuItemResponse item = menuService.updateMenuItem(auth.getName(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Plat modifie", item));
    }

    /** DELETE /api/restaurant/menu/{id} - Supprimer un plat */
    @DeleteMapping("/menu/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            Authentication auth, @PathVariable Long id) {
        menuService.deleteMenuItem(auth.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Plat supprime"));
    }

    /** PUT /api/restaurant/menu/{id}/toggle - Activer/desactiver un plat */
    @PutMapping("/menu/{id}/toggle")
    public ResponseEntity<ApiResponse<MenuItemResponse>> toggleItem(
            Authentication auth, @PathVariable Long id) {
        MenuItemResponse item = menuService.toggleItemAvailability(auth.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Disponibilite modifiee", item));
    }

    /** PUT /api/restaurant/toggle-open - Ouvrir/fermer le restaurant */
    @PutMapping("/toggle-open")
    public ResponseEntity<ApiResponse<Void>> toggleOpen(Authentication auth) {
        menuService.toggleRestaurantOpen(auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Statut du restaurant mis a jour"));
    }
}