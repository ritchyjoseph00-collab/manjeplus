package com.manjeplus.controller;

import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.dto.response.OrderResponse;
import com.manjeplus.model.enums.OrderStatus;
import com.manjeplus.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurant/orders")
@PreAuthorize("hasRole('RESTAURANT')")
public class RestaurantOrderController {

    private final OrderService orderService;

    @Autowired
    public RestaurantOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Commandes",
                orderService.getRestaurantOrders(auth.getName())));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getByStatus(
            Authentication auth, @PathVariable OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Commandes " + status,
                orderService.getRestaurantOrdersByStatus(auth.getName(), status)));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<OrderResponse>> accept(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Commande acceptee",
                orderService.acceptOrder(auth.getName(), id)));
    }

    @PutMapping("/{id}/refuse")
    public ResponseEntity<ApiResponse<OrderResponse>> refuse(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Commande refusee",
                orderService.refuseOrder(auth.getName(), id)));
    }

    @PutMapping("/{id}/ready")
    public ResponseEntity<ApiResponse<OrderResponse>> markReady(Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Commande prete",
                orderService.markOrderReady(auth.getName(), id)));
    }
}