package com.nexora.backend.dto;



public record PaymentOrderResponse(

        Long orderId,
        String razorpayOrderId,
        long amount,
        String currency,
        String keyId

) {
}