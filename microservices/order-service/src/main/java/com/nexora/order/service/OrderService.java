package com.nexora.order.service;

import com.nexora.order.dto.OrderResponse;
import com.nexora.order.dto.PlaceOrderRequest;
import com.nexora.order.dto.UpdateOrderStatusRequest;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(
        Long userId,
        PlaceOrderRequest request
    );

    List<OrderResponse> getMyOrders(
        Long userId
    );

    OrderResponse getMyOrder(
        Long userId,
        Long orderId
    );

    OrderResponse cancelOrder(
        Long userId,
        Long orderId
    );

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(
        Long orderId,
        UpdateOrderStatusRequest request
    );
}
