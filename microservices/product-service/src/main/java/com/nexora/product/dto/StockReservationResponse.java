package com.nexora.product.dto;

import com.nexora.product.entity.ReservationStatus;

public record StockReservationResponse(

    Long id,
    Long orderId,
    Long productId,
    Integer quantity,
    ReservationStatus status

) {
}
