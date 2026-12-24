package com.nexora.payment.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Component
public class PaymentAmountCalculator {

    public long toPaise(BigDecimal amount) {

        if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid payment amount"
            );
        }

        try {

            return amount
                .movePointRight(2)
                .longValueExact();

        } catch (ArithmeticException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported payment amount"
            );
        }
    }
}
