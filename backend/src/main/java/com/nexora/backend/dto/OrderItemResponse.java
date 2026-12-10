package com.nexora.backend.dto;


import java.math.BigDecimal;

public record OrderItemResponse(

        Long id,

        Long productId,

        String productName,

        String brand,

        String imageUrl,

        Integer quantity,

        BigDecimal unitPrice,

        BigDecimal lineTotal

) {
}
