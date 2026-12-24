package com.nexora.order.service;

import com.nexora.order.service.impl.OrderServiceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderRecoveryScheduler {

    private static final Logger log =
        LoggerFactory.getLogger(
            OrderRecoveryScheduler.class
        );

    private final OrderPersistenceService persistence;
    private final OrderServiceImpl orderService;

    public OrderRecoveryScheduler(
        OrderPersistenceService persistence,
        OrderServiceImpl orderService
    ) {

        this.persistence = persistence;
        this.orderService = orderService;
    }

    @Scheduled(
        fixedDelay = 30000,
        initialDelay = 30000
    )
    public void recoverIncompleteOrders() {

        for (Long orderId :
                persistence.findRecoverableOrderIds()) {

            try {

                orderService.recoverOrder(orderId);

            } catch (RuntimeException ex) {

                log.warn(
                    "Order recovery pending: orderId={}",
                    orderId
                );
            }
        }
    }
}
