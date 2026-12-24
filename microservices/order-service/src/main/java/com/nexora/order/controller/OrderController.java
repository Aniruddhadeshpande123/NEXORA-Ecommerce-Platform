package com.nexora.order.controller;

import com.nexora.order.dto.*;
import com.nexora.order.entity.PaymentMethod;
import com.nexora.order.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final boolean checkoutEnabled;
    private final boolean onlineCheckoutEnabled;

    public OrderController(
        OrderService orderService,
        @Value("${order.checkout.enabled:false}")
        boolean checkoutEnabled,
        @Value("${order.online-checkout.enabled:false}")
        boolean onlineCheckoutEnabled
    ) {
        this.orderService = orderService;
        this.checkoutEnabled = checkoutEnabled;
        this.onlineCheckoutEnabled = onlineCheckoutEnabled;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(
        @AuthenticationPrincipal UserIdentityResponse user,
        @Valid @RequestBody PlaceOrderRequest request
    ) {

        if (!checkoutEnabled) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Checkout temporarily disabled"
            );
        }

        if (request.paymentMethod() != PaymentMethod.COD && !onlineCheckoutEnabled) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Online payment is not available yet"
            );
        }

        OrderResponse order = orderService.placeOrder(
            user.id(),
            request
        );

        return switch (order.status()) {

            case FAILED ->
                ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(order);

            case CREATING, COMPENSATION_PENDING,
                 CANCEL_PENDING ->
                ResponseEntity.accepted().body(order);

            default ->
                ResponseEntity.ok(order);
        };
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(
        @AuthenticationPrincipal UserIdentityResponse user
    ) {

        return ResponseEntity.ok(
            orderService.getMyOrders(user.id())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getMyOrder(
        @AuthenticationPrincipal UserIdentityResponse user,
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            orderService.getMyOrder(user.id(), id)
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
        @AuthenticationPrincipal UserIdentityResponse user,
        @PathVariable Long id
    ) {

        OrderResponse order =
            orderService.cancelOrder(user.id(), id);

        if (order.status() ==
            com.nexora.order.entity.OrderStatus.CANCEL_PENDING) {

            return ResponseEntity.accepted().body(order);
        }

        return ResponseEntity.ok(order);
    }
}
