package com.nexora.order.dto;

import java.math.BigDecimal;

public record ProductDetailsResponse(
    Long id,
    String name,
    String brand,
    String imageUrl,
    BigDecimal price,
    Integer stock
) {
}
