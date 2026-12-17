package com.nexora.backend.dto;

import com.nexora.backend.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminPaymentResponse(

        Long id,

        Long orderId,

        String customerName,

        String customerEmail,

        String razorpayOrderId,

        String razorpayPaymentId,

        BigDecimal amount,

        String currency,

        PaymentStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
