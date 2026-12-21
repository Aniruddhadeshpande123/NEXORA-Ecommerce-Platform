package com.nexora.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockReservationActionRequest(

    @NotNull
    @Positive
    Long orderId,

    @NotNull
    @Positive
    Long productId

) {
}
