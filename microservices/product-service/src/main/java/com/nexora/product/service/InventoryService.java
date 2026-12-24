package com.nexora.product.service;

import com.nexora.product.dto.StockReservationRequest;
import com.nexora.product.dto.StockReservationResponse;

public interface InventoryService {

    StockReservationResponse reserve(
        StockReservationRequest request
    );

    StockReservationResponse confirm(
        Long orderId,
        Long productId
    );

    StockReservationResponse release(
        Long orderId,
        Long productId
    );
}
