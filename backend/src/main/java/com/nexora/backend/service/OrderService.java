
package com.nexora.backend.service;

import com.nexora.backend.dto.OrderRequest;
import com.nexora.backend.dto.OrderResponse;
import com.nexora.backend.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(
            String email,
            OrderRequest request
    );

    List<OrderResponse> getMyOrders(String email);

    OrderResponse getMyOrder(
            String email,
            Long orderId
    );

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus status
    );

    // Customer order cancellation
    OrderResponse cancelOrder(
            String email,
            Long orderId
    );
}
