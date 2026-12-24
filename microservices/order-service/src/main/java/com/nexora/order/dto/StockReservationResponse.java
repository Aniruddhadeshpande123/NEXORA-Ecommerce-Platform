package com.nexora.order.dto;

public record StockReservationResponse(
    Long id,
    Long orderId,
    Long productId,
    Integer quantity,
    String status
) {
}
