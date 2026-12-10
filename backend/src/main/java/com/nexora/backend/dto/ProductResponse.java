package com.nexora.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * The data we SEND BACK to the client for a product.
 * Jackson (the JSON library included in spring-boot-starter-web) converts
 * this record to JSON automatically, using the component names as keys:
 *
 *   { "id": 1, "name": "Pulse ANC Headphones", "price": 12999.00, ... }
 *
 * The field names match exactly what the React frontend expects.
 */
public record ProductResponse(
        Long id,
        String name,
        String brand,
        String category,
        String description,
        BigDecimal price,
        BigDecimal originalPrice,
        Double rating,
        Integer reviewCount,
        Integer stock,
        String badge,
        boolean featured,
        String imageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
