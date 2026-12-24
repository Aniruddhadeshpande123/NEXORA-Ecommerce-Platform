package com.nexora.product.controller;

import com.nexora.product.dto.StockReservationRequest;
import com.nexora.product.dto.StockReservationResponse;
import com.nexora.product.dto.StockReservationActionRequest;
import com.nexora.product.service.InventoryService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/internal/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(
            InventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<StockReservationResponse> reserve(
            @Valid @RequestBody StockReservationRequest request) {

        return ResponseEntity.ok(
            inventoryService.reserve(request)
        );
    }

    @PostMapping("/confirm")
    public ResponseEntity<StockReservationResponse> confirm(
            @Valid @RequestBody StockReservationActionRequest request) {

        return ResponseEntity.ok(
            inventoryService.confirm(
                request.orderId(),
                request.productId()
            )
        );
    }

    @PostMapping("/release")
    public ResponseEntity<StockReservationResponse> release(
            @Valid @RequestBody StockReservationActionRequest request) {

        return ResponseEntity.ok(
            inventoryService.release(
                request.orderId(),
                request.productId()
            )
        );
    }
}
