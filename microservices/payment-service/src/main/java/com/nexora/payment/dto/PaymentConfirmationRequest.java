package com.nexora.payment.dto;

import java.math.BigDecimal;

public record PaymentConfirmationRequest(

    Long orderId,
    Long userId,
    BigDecimal amount,
    String currency,
    String razorpayPaymentId

) {}
