package com.nexora.order.service.impl;

import com.nexora.order.client.ProductServiceClient;
import com.nexora.order.dto.*;
import com.nexora.order.entity.*;
import com.nexora.order.service.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderPersistenceService persistence;
    private final OrderPreparationService preparation;
    private final InventorySagaService inventorySaga;
    private final ProductServiceClient productClient;

    public OrderServiceImpl(
        OrderPersistenceService persistence,
        OrderPreparationService preparation,
        InventorySagaService inventorySaga,
        ProductServiceClient productClient
    ) {
        this.persistence = persistence;
        this.preparation = preparation;
        this.inventorySaga = inventorySaga;
        this.productClient = productClient;
    }

    @Override
    public synchronized OrderResponse placeOrder(
        Long userId,
        PlaceOrderRequest request
    ) {

        var existing = persistence.findExistingOrder(
            userId,
            request.requestId()
        );

        OrderResponse order;

        if (existing.isPresent()) {

            order = existing.get();

            validateReplay(order, request);

            if (order.status() ==
                    OrderStatus.COMPENSATION_PENDING) {

                return compensateFailedOrder(order.id());
            }

            if (order.status() != OrderStatus.CREATING) {
                return order;
            }

        } else {

            Order preparedOrder =
                preparation.prepareOrder(userId, request);

            order = persistence.createOrder(preparedOrder);
        }

        Long orderId = order.id();

        try {

            inventorySaga.reserveInventory(orderId);

        } catch (RuntimeException ex) {

            persistence.updateOrderState(
                orderId,
                OrderStatus.CREATING,
                OrderStatus.COMPENSATION_PENDING
            );

            return compensateFailedOrder(orderId);
        }

        OrderStatus nextStatus =
            order.paymentMethod() == PaymentMethod.COD
                ? OrderStatus.CONFIRMED
                : OrderStatus.PENDING;

        return persistence.updateOrderState(
            orderId,
            OrderStatus.CREATING,
            nextStatus
        );
    }

    private OrderResponse compensateFailedOrder(
        Long orderId
    ) {

        boolean released =
            inventorySaga.releaseInventory(orderId);

        if (released) {

            return persistence.updateOrderState(
                orderId,
                OrderStatus.COMPENSATION_PENDING,
                OrderStatus.FAILED
            );
        }

        return persistence.getOrder(orderId);
    }

    private void validateReplay(
        OrderResponse existing,
        PlaceOrderRequest request
    ) {

        Map<Long, Integer> existingItems =
            new TreeMap<>();

        for (OrderItemResponse item : existing.items()) {

            existingItems.put(
                item.productId(),
                item.quantity()
            );
        }

        Map<Long, Integer> requestedItems =
            preparation.normalizeItems(request);

        boolean sameRequest =
            existingItems.equals(requestedItems) &&
            existing.paymentMethod() ==
                request.paymentMethod() &&
            existing.shippingAddress().equals(
                request.shippingAddress().trim()
            );

        if (!sameRequest) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Request ID already used for another order"
            );
        }
    }

    @Override
    public List<OrderResponse> getMyOrders(
        Long userId
    ) {

        return persistence.getCustomerOrders(userId);
    }

    @Override
    public OrderResponse getMyOrder(
        Long userId,
        Long orderId
    ) {

        return persistence.getCustomerOrder(
            userId,
            orderId
        );
    }

    @Override
    public synchronized OrderResponse cancelOrder(
        Long userId,
        Long orderId
    ) {

        OrderResponse order =
            persistence.getCustomerOrder(
                userId,
                orderId
            );

        if (order.status() == OrderStatus.CANCELLED) {
            return order;
        }

        if (order.paymentMethod() != PaymentMethod.COD ||
            order.paymentStatus() == PaymentStatus.PAID) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Online payment cancellation requires payment reconciliation"
            );
        }

        if (order.status() != OrderStatus.CONFIRMED &&
            order.status() != OrderStatus.CANCEL_PENDING) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order cannot be cancelled at this stage"
            );
        }

        if (order.status() == OrderStatus.CONFIRMED) {

            persistence.updateOrderState(
                orderId,
                OrderStatus.CONFIRMED,
                OrderStatus.CANCEL_PENDING
            );
        }

        boolean released =
            inventorySaga.releaseInventory(orderId);

        if (!released) {
            return persistence.getOrder(orderId);
        }

        return persistence.updateOrderState(
            orderId,
            OrderStatus.CANCEL_PENDING,
            OrderStatus.CANCELLED
        );
    }

    @Override
    public List<OrderResponse> getAllOrders() {

        return persistence.getAllOrders();
    }

    @Override
    public synchronized OrderResponse updateOrderStatus(
        Long orderId,
        UpdateOrderStatusRequest request
    ) {

        OrderResponse order =
            persistence.getOrder(orderId);

        OrderStatus current = order.status();
        OrderStatus next = request.status();

        if (current == next) {
            return order;
        }

        if (order.paymentMethod() != PaymentMethod.COD &&
            order.paymentStatus() != PaymentStatus.PAID) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Online payment is not completed"
            );
        }

        boolean validTransition =
            (current == OrderStatus.CONFIRMED &&
             next == OrderStatus.PROCESSING) ||

            (current == OrderStatus.PROCESSING &&
             next == OrderStatus.SHIPPED) ||

            (current == OrderStatus.SHIPPED &&
             next == OrderStatus.DELIVERED);

        if (!validTransition) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Invalid order status transition"
            );
        }

        if (next == OrderStatus.SHIPPED) {
            confirmInventory(orderId);
        }

        return persistence.updateOrderState(
            orderId,
            current,
            next
        );
    }

    private void confirmInventory(Long orderId) {

        for (InventoryWorkItem item :
                persistence.getInventoryWorkItems(orderId)) {

            if (item.state() == InventoryState.CONFIRMED) {
                continue;
            }

            if (item.state() == InventoryState.RESERVED) {

                persistence.updateInventoryState(
                    orderId,
                    item.productId(),
                    InventoryState.RESERVED,
                    InventoryState.CONFIRMATION_PENDING
                );

            } else if (
                item.state() !=
                    InventoryState.CONFIRMATION_PENDING
            ) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inventory cannot be confirmed"
                );
            }

            productClient.confirm(
                orderId,
                item.productId()
            );

            persistence.updateInventoryState(
                orderId,
                item.productId(),
                InventoryState.CONFIRMATION_PENDING,
                InventoryState.CONFIRMED
            );
        }
    }

    public synchronized void recoverOrder(Long orderId) {

        OrderResponse order =
            persistence.getOrder(orderId);

        if (order.status() == OrderStatus.CREATING) {

            persistence.updateOrderState(
                orderId,
                OrderStatus.CREATING,
                OrderStatus.COMPENSATION_PENDING
            );

            compensateFailedOrder(orderId);

        } else if (
            order.status() ==
                OrderStatus.COMPENSATION_PENDING
        ) {

            compensateFailedOrder(orderId);

        } else if (
            order.status() ==
                OrderStatus.CANCEL_PENDING
        ) {

            cancelOrder(
                order.userId(),
                orderId
            );
        }
    }

}
