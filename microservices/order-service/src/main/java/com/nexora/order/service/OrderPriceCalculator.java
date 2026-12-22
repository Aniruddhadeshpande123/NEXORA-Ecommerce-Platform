package com.nexora.order.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class OrderPriceCalculator {

    private static final BigDecimal FREE_SHIPPING_LIMIT =
        new BigDecimal("999.00");

    private static final BigDecimal SHIPPING_CHARGE =
        new BigDecimal("99.00");

    public BigDecimal calculateLineTotal(
        BigDecimal unitPrice,
        int quantity
    ) {

        if (unitPrice == null ||
            unitPrice.signum() <= 0 ||
            quantity <= 0) {

            throw new IllegalArgumentException(
                "Invalid price or quantity"
            );
        }

        return unitPrice
            .setScale(2, RoundingMode.UNNECESSARY)
            .multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal calculateShipping(
        BigDecimal subtotal
    ) {

        return subtotal.compareTo(FREE_SHIPPING_LIMIT) >= 0
            ? new BigDecimal("0.00")
            : SHIPPING_CHARGE;
    }

    public BigDecimal calculateTotal(
        BigDecimal subtotal
    ) {

        return subtotal.add(
            calculateShipping(subtotal)
        );
    }
}
