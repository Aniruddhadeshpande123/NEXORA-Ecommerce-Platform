package com.nexora.order.dto;

import com.nexora.order.entity.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
    Long id,
    Long userId,
    String requestId,
    OrderStatus status,
    PaymentMethod paymentMethod,
    PaymentStatus paymentStatus,
    BigDecimal subtotal,
    BigDecimal shippingCharge,
    BigDecimal totalAmount,
    String shippingAddress,
    List<OrderItemResponse> items,
    Instant createdAt,
    Instant updatedAt
) {
}
