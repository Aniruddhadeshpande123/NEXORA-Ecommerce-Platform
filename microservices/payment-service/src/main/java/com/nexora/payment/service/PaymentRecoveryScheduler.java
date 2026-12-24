package com.nexora.payment.service;

import com.nexora.payment.dto.PaymentResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentRecoveryScheduler {

    private static final Logger log =
        LoggerFactory.getLogger(
            PaymentRecoveryScheduler.class
        );

    private final PaymentPersistenceService persistence;

    private final PaymentSynchronizationService synchronization;

    public PaymentRecoveryScheduler(
            PaymentPersistenceService persistence,
            PaymentSynchronizationService synchronization
    ) {

        this.persistence = persistence;
        this.synchronization = synchronization;
    }

    @Scheduled(
        fixedDelay = 30000,
        initialDelay = 30000
    )
    public void recoverPayments() {

        for (PaymentResponse payment :
                persistence.getUnsynchronizedPayments()) {

            try {

                synchronization.synchronizePayment(payment);

            } catch (RuntimeException exception) {

                log.warn(
                    "Payment recovery pending for order {}",
                    payment.orderId()
                );
            }
        }
    }
}
