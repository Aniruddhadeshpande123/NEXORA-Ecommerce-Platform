package com.nexora.payment.dto;

public record CreatePaymentResponse(

    Long orderId,
    String razorpayOrderId,
    String razorpayKeyId,
    long amount,
    String currency

) {}
