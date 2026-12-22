package com.nexora.payment.service;

import com.nexora.payment.dto.*;

import java.util.List;

public interface PaymentService {

    CreatePaymentResponse createPayment(
        Long userId,
        String token,
        CreatePaymentRequest request
    );

    PaymentResponse verifyPayment(
        Long userId,
        VerifyPaymentRequest request
    );

    PaymentResponse getMyPayment(
        Long userId,
        Long orderId
    );

    List<PaymentResponse> getMyPayments(Long userId);

    List<PaymentResponse> getAllPayments();
}
