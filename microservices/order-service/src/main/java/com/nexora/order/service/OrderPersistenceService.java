package com.nexora.order.service;

import com.nexora.order.dto.*;
import com.nexora.order.entity.*;
import com.nexora.order.repository.OrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class OrderPersistenceService {

    private final OrderRepository orderRepository;

    public OrderPersistenceService(
        OrderRepository orderRepository
    ) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(Order order) {

        Order saved = orderRepository.saveAndFlush(order);

        return OrderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Optional<OrderResponse> findExistingOrder(
        Long userId,
        String requestId
    ) {

        return orderRepository
            .findByUserIdAndRequestId(userId, requestId)
            .map(OrderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {

        return OrderMapper.toResponse(
            orderRepository.findById(orderId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                    )
                )
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse getCustomerOrder(
        Long userId,
        Long orderId
    ) {

        return OrderMapper.toResponse(
            orderRepository
                .findByIdAndUserId(orderId, userId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                    )
                )
        );
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(
        Long userId
    ) {

        return orderRepository
            .findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(OrderMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository
            .findAllByOrderByCreatedAtDesc()
            .stream()
            .map(OrderMapper::toResponse)
            .toList();
    }

    @Transactional
    public void updateInventoryState(
        Long orderId,
        Long productId,
        InventoryState expectedState,
        InventoryState newState
    ) {

        Order order = findLockedOrder(orderId);

        OrderItem item = order.getItems()
            .stream()
            .filter(i -> productId.equals(i.getProductId()))
            .findFirst()
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order item not found"
                )
            );

        if (item.getInventoryState() == newState) {
            return;
        }

        if (item.getInventoryState() != expectedState) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Unexpected inventory state"
            );
        }

        item.setInventoryState(newState);
    }

    @Transactional
    public OrderResponse updateOrderState(
        Long orderId,
        OrderStatus expectedStatus,
        OrderStatus newStatus
    ) {

        Order order = findLockedOrder(orderId);

        if (order.getStatus() == newStatus) {
            return OrderMapper.toResponse(order);
        }

        if (order.getStatus() != expectedStatus) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Unexpected order status"
            );
        }

        order.setStatus(newStatus);

        orderRepository.flush();

        return OrderMapper.toResponse(order);
    }

    private Order findLockedOrder(Long orderId) {

        return orderRepository
            .findByIdForUpdate(orderId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
                )
            );
    }

    @Transactional(readOnly = true)
    public List<InventoryWorkItem> getInventoryWorkItems(
        Long orderId
    ) {

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found"
                )
            );

        return order.getItems()
            .stream()
            .map(item -> new InventoryWorkItem(
                item.getProductId(),
                item.getQuantity(),
                item.getInventoryState()
            ))
            .sorted(java.util.Comparator.comparing(
                InventoryWorkItem::productId
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> findRecoverableOrderIds() {

        return java.util.stream.Stream.of(
                OrderStatus.CREATING,
                OrderStatus.COMPENSATION_PENDING,
                OrderStatus.CANCEL_PENDING
            )
            .flatMap(status ->
                orderRepository
                    .findByStatusOrderByCreatedAtAsc(status)
                    .stream()
            )
            .map(Order::getId)
            .toList();
    }
}
