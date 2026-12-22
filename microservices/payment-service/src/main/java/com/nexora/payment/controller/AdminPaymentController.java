package com.nexora.payment.controller;

import com.nexora.payment.dto.PaymentResponse;
import com.nexora.payment.service.PaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentService service;

    public AdminPaymentController(
            PaymentService service
    ) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(
            service.getAllPayments()
        );
    }
}
