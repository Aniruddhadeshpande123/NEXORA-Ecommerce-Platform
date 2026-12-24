package com.nexora.payment.service;

import com.nexora.payment.client.OrderPaymentClient;
import com.nexora.payment.dto.PaymentResponse;
import com.nexora.payment.entity.PaymentStatus;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

@Service
public class PaymentSynchronizationService {

    private static final Logger log =
        LoggerFactory.getLogger(
            PaymentSynchronizationService.class
        );

    private final PaymentPersistenceService persistence;
    private final OrderPaymentClient orderClient;

    public PaymentSynchronizationService(
            PaymentPersistenceService persistence,
            OrderPaymentClient orderClient
    ) {

        this.persistence = persistence;
        this.orderClient = orderClient;
    }

    public synchronized PaymentResponse synchronizePayment(
            PaymentResponse payment
    ) {

        if (payment.status() != PaymentStatus.PAID ||
            payment.orderSynchronized()) {

            return payment;
        }

        try {

            orderClient.confirmPayment(payment);

            return persistence.markOrderSynchronized(
                payment.orderId()
            );

        } catch (RuntimeException exception) {

            log.warn(
                "Order synchronization pending for order {}",
                payment.orderId()
            );

            return payment;
        }
    }
}
