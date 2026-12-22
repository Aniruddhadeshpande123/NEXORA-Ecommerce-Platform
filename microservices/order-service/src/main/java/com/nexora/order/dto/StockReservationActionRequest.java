package com.nexora.order.dto;

public record StockReservationActionRequest(
    Long orderId,
    Long productId
) {
}
