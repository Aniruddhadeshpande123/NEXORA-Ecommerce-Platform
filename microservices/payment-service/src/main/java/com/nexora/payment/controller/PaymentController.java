package com.nexora.payment.controller;

import com.nexora.payment.dto.*;
import com.nexora.payment.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;
    private final boolean checkoutEnabled;

    public PaymentController(
            PaymentService service,
            @Value("${payment.checkout.enabled:false}")
            boolean checkoutEnabled
    ) {
        this.service = service;
        this.checkoutEnabled = checkoutEnabled;
    }

    @PostMapping("/create-order")
    public ResponseEntity<CreatePaymentResponse> createPayment(
            @AuthenticationPrincipal UserIdentityResponse user,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody CreatePaymentRequest request
    ) {

        if (!checkoutEnabled) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Online checkout is disabled"
            );
        }

        return ResponseEntity.ok(
            service.createPayment(
                user.id(),
                authorization.substring(7),
                request
            )
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @AuthenticationPrincipal UserIdentityResponse user,
            @Valid @RequestBody VerifyPaymentRequest request
    ) {

        PaymentResponse payment =
            service.verifyPayment(user.id(), request);

        if (!payment.orderSynchronized()) {

            return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(payment);
        }

        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getMyPayments(
            @AuthenticationPrincipal UserIdentityResponse user
    ) {

        return ResponseEntity.ok(
            service.getMyPayments(user.id())
        );
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getMyPayment(
            @AuthenticationPrincipal UserIdentityResponse user,
            @PathVariable Long orderId
    ) {

        return ResponseEntity.ok(
            service.getMyPayment(
                user.id(),
                orderId
            )
        );
    }
}
