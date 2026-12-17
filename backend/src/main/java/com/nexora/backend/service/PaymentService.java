package com.nexora.backend.service;

import com.nexora.backend.dto.PaymentOrderRequest;
import com.nexora.backend.dto.PaymentOrderResponse;
import com.nexora.backend.dto.PaymentVerificationRequest;
import com.nexora.backend.dto.OrderResponse;

public interface PaymentService {

    PaymentOrderResponse createPaymentOrder(
            String email,
            PaymentOrderRequest request
    );

    OrderResponse verifyPayment(
            String email,
            PaymentVerificationRequest request
    );
}