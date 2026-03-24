package com.manjeplus.controller;

import com.manjeplus.dto.request.CreateOrderRequest;
import com.manjeplus.dto.response.ApiResponse;
import com.manjeplus.dto.response.OrderResponse;
import com.manjeplus.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasRole('CLIENT')")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            Authentication auth, @Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Commande creee",
                orderService.createOrder(auth.getName(), request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Mes commandes",
                orderService.getClientOrders(auth.getName())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            Authentication auth, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Commande",
                orderService.getOrderById(id, auth.getName())));
    }
}