package com.manjeplus.controller;

import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Autowired
    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAvailable() {
        return ResponseEntity.ok(ApiResponse.success("Livraisons disponibles",
                deliveryService.getAvailableDeliveries()));
    }

    @PostMapping("/accept/{orderId}")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> accept(
            Authentication auth, @PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success("Livraison acceptee",
                deliveryService.acceptDelivery(auth.getName(), orderId)));
    }

    @PutMapping("/{deliveryId}/picked-up")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markPickedUp(
            Authentication auth, @PathVariable Long deliveryId) {
        return ResponseEntity.ok(ApiResponse.success("Commande recuperee",
                deliveryService.markPickedUp(auth.getName(), deliveryId)));
    }

    @PutMapping("/{deliveryId}/delivered")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markDelivered(
            Authentication auth, @PathVariable Long deliveryId) {
        return ResponseEntity.ok(ApiResponse.success("Commande livree",
                deliveryService.markDelivered(auth.getName(), deliveryId)));
    }

    @PutMapping("/{deliveryId}/location")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            Authentication auth, @PathVariable Long deliveryId,
            @RequestParam Double lat, @RequestParam Double lng) {
        deliveryService.updateDriverLocation(auth.getName(), deliveryId, lat, lng);
        return ResponseEntity.ok(ApiResponse.success("Position mise a jour"));
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('DELIVERY')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getHistory(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Historique",
                deliveryService.getDriverDeliveryHistory(auth.getName())));
    }

    @GetMapping("/track/{orderId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> track(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success("Suivi",
                deliveryService.getDeliveryInfo(orderId)));
    }
}