package com.nexora.payment.dto;

import java.math.BigDecimal;

public record OrderDetailsResponse(

    Long id,
    Long userId,
    String status,
    String paymentMethod,
    String paymentStatus,
    BigDecimal totalAmount

) {}
