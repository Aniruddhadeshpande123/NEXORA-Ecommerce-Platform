package com.nexora.order.service;

import com.nexora.order.client.ProductServiceClient;
import com.nexora.order.dto.*;
import com.nexora.order.entity.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

@Service
public class OrderPreparationService {

    private static final BigDecimal MAX_TOTAL =
        new BigDecimal("999999999999.99");

    private final ProductServiceClient productClient;
    private final OrderPriceCalculator calculator;

    public OrderPreparationService(
        ProductServiceClient productClient,
        OrderPriceCalculator calculator
    ) {

        this.productClient = productClient;
        this.calculator = calculator;
    }

    public Map<Long, Integer> normalizeItems(
        PlaceOrderRequest request
    ) {

        Map<Long, Integer> quantities = new TreeMap<>();

        for (OrderItemRequest item : request.items()) {

            int quantity = quantities.merge(
                item.productId(),
                item.quantity(),
                Math::addExact
            );

            if (quantity > 100) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum quantity per product is 100"
                );
            }
        }

        return quantities;
    }

    public Order prepareOrder(
        Long userId,
        PlaceOrderRequest request
    ) {

        Map<Long, Integer> quantities =
            normalizeItems(request);

        Order order = new Order();

        order.setUserId(userId);
        order.setRequestId(request.requestId());
        order.setShippingAddress(
            request.shippingAddress().trim()
        );
        order.setPaymentMethod(request.paymentMethod());
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setStatus(OrderStatus.CREATING);

        BigDecimal subtotal = new BigDecimal("0.00");

        for (Map.Entry<Long, Integer> entry :
                quantities.entrySet()) {

            Long productId = entry.getKey();

            Integer quantity = entry.getValue();

            ProductDetailsResponse product =
                productClient.getProduct(productId);

            if (product.stock() < quantity) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient product stock"
                );
            }

            BigDecimal lineTotal =
                calculator.calculateLineTotal(
                    product.price(),
                    quantity
                );

            if (lineTotal.compareTo(MAX_TOTAL) > 0) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order amount exceeds supported limit"
                );
            }

            OrderItem item = new OrderItem();

            item.setProductId(product.id());
            item.setProductName(product.name());
            item.setBrand(product.brand());
            item.setImageUrl(product.imageUrl());
            item.setQuantity(quantity);
            item.setUnitPrice(product.price());
            item.setLineTotal(lineTotal);

            item.setInventoryState(
                InventoryState.NOT_REQUESTED
            );

            order.addItem(item);

            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal shipping =
            calculator.calculateShipping(subtotal);

        BigDecimal total =
            calculator.calculateTotal(subtotal);

        if (total.compareTo(MAX_TOTAL) > 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Order amount exceeds supported limit"
            );
        }

        order.setSubtotal(subtotal);
        order.setShippingCharge(shipping);
        order.setTotalAmount(total);

        return order;
    }
}
