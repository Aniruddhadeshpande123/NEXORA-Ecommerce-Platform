package com.nexora.order.service;

import com.nexora.order.dto.PaymentConfirmationRequest;
import com.nexora.order.dto.OrderResponse;
import com.nexora.order.entity.*;
import com.nexora.order.repository.OrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderPaymentConfirmationService {

    private final OrderRepository repository;

    public OrderPaymentConfirmationService(
            OrderRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional
    public OrderResponse confirmPayment(
            PaymentConfirmationRequest request
    ) {

        Order order = repository
            .findByIdForUpdate(request.orderId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found"
            ));

        if (!request.userId().equals(order.getUserId())) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found"
            );
        }

        if (order.getPaymentMethod() != PaymentMethod.RAZORPAY) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order does not support Razorpay"
            );
        }

        if (!"INR".equals(request.currency()) ||
            order.getTotalAmount().compareTo(request.amount()) != 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Payment amount or currency mismatch"
            );
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {

            if (request.razorpayPaymentId().equals(
                    order.getRazorpayPaymentId())) {

                return OrderMapper.toResponse(order);
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order already paid with another payment"
            );
        }

        if (order.getStatus() != OrderStatus.PENDING ||
            order.getPaymentStatus() != PaymentStatus.PENDING) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order is not eligible for confirmation"
            );
        }

        if (order.getItems().isEmpty() ||
            order.getItems().stream().anyMatch(
                item -> item.getInventoryState()
                    != InventoryState.RESERVED
            )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order inventory is not reserved"
            );
        }

        order.setRazorpayPaymentId(
            request.razorpayPaymentId()
        );

        order.setPaymentStatus(PaymentStatus.PAID);

        order.setStatus(OrderStatus.CONFIRMED);

        repository.saveAndFlush(order);

        return OrderMapper.toResponse(order);
    }
}
