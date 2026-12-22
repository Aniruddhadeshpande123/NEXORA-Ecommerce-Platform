package com.nexora.order.service;

import com.nexora.order.dto.OrderResponse;
import com.nexora.order.dto.OrderItemResponse;
import com.nexora.order.entity.Order;
import com.nexora.order.entity.OrderItem;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toResponse(Order order) {

        return new OrderResponse(
            order.getId(),
            order.getUserId(),
            order.getRequestId(),
            order.getStatus(),
            order.getPaymentMethod(),
            order.getPaymentStatus(),
            order.getSubtotal(),
            order.getShippingCharge(),
            order.getTotalAmount(),
            order.getShippingAddress(),
            order.getItems()
                .stream()
                .map(OrderMapper::toItemResponse)
                .toList(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }

    private static OrderItemResponse toItemResponse(
        OrderItem item
    ) {

        return new OrderItemResponse(
            item.getId(),
            item.getProductId(),
            item.getProductName(),
            item.getBrand(),
            item.getImageUrl(),
            item.getQuantity(),
            item.getUnitPrice(),
            item.getLineTotal()
        );
    }
}
