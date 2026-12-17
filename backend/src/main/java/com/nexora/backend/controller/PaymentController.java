package com.nexora.backend.controller;

import com.nexora.backend.dto.PaymentOrderRequest;
import com.nexora.backend.dto.PaymentOrderResponse;
import com.nexora.backend.dto.PaymentVerificationRequest;
import com.nexora.backend.dto.OrderResponse;

import com.nexora.backend.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    // Constructor Dependency Injection

    public PaymentController(
            PaymentService paymentService
    ) {
        this.paymentService = paymentService;
    }

    // 1. CREATE RAZORPAY PAYMENT ORDER

    @PostMapping("/create-order")
    public ResponseEntity<PaymentOrderResponse> createPaymentOrder(
            Authentication authentication,
            @Valid @RequestBody PaymentOrderRequest request
    ) {

        PaymentOrderResponse response =
                paymentService.createPaymentOrder(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    // 2. VERIFY RAZORPAY PAYMENT

    @PostMapping("/verify")
    public ResponseEntity<OrderResponse> verifyPayment(
            Authentication authentication,
            @Valid @RequestBody PaymentVerificationRequest request
    ) {

        OrderResponse response =
                paymentService.verifyPayment(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }
}
