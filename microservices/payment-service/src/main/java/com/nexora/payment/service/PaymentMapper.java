package com.nexora.payment.service;

import com.nexora.payment.dto.PaymentResponse;
import com.nexora.payment.entity.Payment;

public final class PaymentMapper {

    private PaymentMapper() {}

    public static PaymentResponse toResponse(
            Payment payment
    ) {

        return new PaymentResponse(
            payment.getId(),
            payment.getOrderId(),
            payment.getUserId(),
            payment.getRazorpayOrderId(),
            payment.getRazorpayPaymentId(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getStatus(),
            payment.isOrderSynchronized(),
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        );
    }
}
