
package com.nexora.backend.controller;

import com.nexora.backend.dto.OrderRequest;
import com.nexora.backend.dto.OrderResponse;
import com.nexora.backend.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place new order
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
            Principal principal,
            @Valid @RequestBody OrderRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.placeOrder(
                        principal.getName(),
                        request
                ));
    }

    // Customer order history
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            Principal principal
    ) {
        return ResponseEntity.ok(
                orderService.getMyOrders(
                        principal.getName()
                )
        );
    }

    // Get particular order
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getMyOrder(
            Principal principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                orderService.getMyOrder(
                        principal.getName(),
                        id
                )
        );
    }

    // Cancel customer order
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            Principal principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                orderService.cancelOrder(
                        principal.getName(),
                        id
                )
        );
    }
}
