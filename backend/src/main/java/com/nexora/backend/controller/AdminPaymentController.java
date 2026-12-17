package com.nexora.backend.controller;

import com.nexora.backend.dto.AdminPaymentResponse;
import com.nexora.backend.dto.AdminPaymentSummaryResponse;
import com.nexora.backend.entity.PaymentStatus;
import com.nexora.backend.service.AdminPaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final AdminPaymentService adminPaymentService;

    // Constructor Dependency Injection
    public AdminPaymentController(
            AdminPaymentService adminPaymentService
    ) {
        this.adminPaymentService = adminPaymentService;
    }

    // Get all payments or filter by status
    @GetMapping
    public ResponseEntity<List<AdminPaymentResponse>>
    getAllPayments(
            @RequestParam(
                    name = "status",
                    required = false
            ) PaymentStatus status
    ) {

        return ResponseEntity.ok(
                adminPaymentService.getAllPayments(status)
        );
    }

    // Get payment dashboard statistics
    @GetMapping("/summary")
    public ResponseEntity<AdminPaymentSummaryResponse>
    getPaymentSummary() {

        return ResponseEntity.ok(
                adminPaymentService.getPaymentSummary()
        );
    }
}
