package com.nexora.backend.dto;


import com.nexora.backend.entity.OrderStatus;
import com.nexora.backend.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(

        Long id,

        Long userId,

        String fullName,

        String phone,

        String address,

        String city,

        String state,

        String pinCode,

        BigDecimal subtotal,

        BigDecimal shippingFee,

        BigDecimal totalAmount,

        OrderStatus status,

        PaymentMethod paymentMethod,

        List<OrderItemResponse> items,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}
