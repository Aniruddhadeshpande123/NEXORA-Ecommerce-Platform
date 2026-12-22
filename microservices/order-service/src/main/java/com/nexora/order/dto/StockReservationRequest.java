package com.nexora.order.dto;

public record StockReservationRequest(
    Long orderId,
    Long productId,
    Integer quantity
) {
}
