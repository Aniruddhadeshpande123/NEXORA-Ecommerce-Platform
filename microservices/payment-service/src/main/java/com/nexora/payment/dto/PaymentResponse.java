package com.nexora.payment.dto;

import com.nexora.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(

    Long id,
    Long orderId,
    Long userId,
    String razorpayOrderId,
    String razorpayPaymentId,
    BigDecimal amount,
    String currency,
    PaymentStatus status,
    boolean orderSynchronized,
    Instant createdAt,
    Instant updatedAt

) {}
