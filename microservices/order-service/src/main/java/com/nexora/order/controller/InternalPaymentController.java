package com.nexora.order.controller;

import com.nexora.order.dto.PaymentConfirmationRequest;
import com.nexora.order.dto.OrderResponse;
import com.nexora.order.service.OrderPaymentConfirmationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/payments")
public class InternalPaymentController {

    private final OrderPaymentConfirmationService service;

    public InternalPaymentController(
            OrderPaymentConfirmationService service
    ) {
        this.service = service;
    }

    @PostMapping("/confirm")
    public ResponseEntity<OrderResponse> confirmPayment(
            @Valid @RequestBody
            PaymentConfirmationRequest request
    ) {

        return ResponseEntity.ok(
            service.confirmPayment(request)
        );
    }
}
