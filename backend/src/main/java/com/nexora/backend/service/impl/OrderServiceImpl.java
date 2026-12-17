
package com.nexora.backend.service.impl;

import com.nexora.backend.dto.OrderRequest;
import com.nexora.backend.dto.OrderResponse;
import com.nexora.backend.dto.OrderItemRequest;
import com.nexora.backend.dto.OrderItemResponse;

import com.nexora.backend.entity.Order;
import com.nexora.backend.entity.OrderItem;
import com.nexora.backend.entity.OrderStatus;
import com.nexora.backend.entity.PaymentMethod;
import com.nexora.backend.entity.PaymentStatus;
import com.nexora.backend.entity.Product;
import com.nexora.backend.entity.User;

import com.nexora.backend.repository.OrderRepository;
import com.nexora.backend.repository.ProductRepository;
import com.nexora.backend.repository.UserRepository;
import com.nexora.backend.repository.PaymentRepository;

import com.nexora.backend.service.OrderService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    private static final BigDecimal FREE_SHIPPING_FROM =
            new BigDecimal("999.00");

    private static final BigDecimal SHIPPING_FEE =
            new BigDecimal("99.00");

    // Constructor Dependency Injection

    public OrderServiceImpl(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            PaymentRepository paymentRepository
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    // ==========================================
    // 1. PLACE ORDER
    // ==========================================

    @Override
    @Transactional
    public OrderResponse placeOrder(
            String email,
            OrderRequest request
    ) {

        User user = findUser(email);

        // Validate payment method.

        if (request.paymentMethod() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment method is required"
            );
        }

        Order order = new Order();

        order.setUser(user);
        order.setFullName(request.fullName());
        order.setPhone(request.phone());
        order.setAddress(request.address());
        order.setCity(request.city());
        order.setState(request.state());
        order.setPinCode(request.pinCode());

        order.setPaymentMethod(request.paymentMethod());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;

        // Merge duplicate products.

        Map<Long, Integer> quantities = new TreeMap<>();

        for (OrderItemRequest item : request.items()) {

            try {

                quantities.merge(
                        item.productId(),
                        item.quantity(),
                        Math::addExact
                );

            } catch (ArithmeticException e) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid product quantity"
                );
            }
        }

        // Validate products and available stock.

        for (Map.Entry<Long, Integer> entry
                : quantities.entrySet()) {

            Long productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = productRepository
                    .findByIdForUpdate(productId)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Product not found: " + productId
                            )
                    );

            if (quantity <= 0
                    || product.getStock() < quantity) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for "
                                + product.getName()
                );
            }

            // Always use database price.

            BigDecimal unitPrice = product.getPrice();

            BigDecimal lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );

            // Create order item.

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setBrand(product.getBrand());
            orderItem.setImageUrl(product.getImageUrl());
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setLineTotal(lineTotal);

            order.addItem(orderItem);

            subtotal = subtotal.add(lineTotal);

            // Reserve inventory.

            product.setStock(
                    product.getStock() - quantity
            );

            productRepository.save(product);
        }

        // Calculate shipping fee.

        BigDecimal shippingFee =
                subtotal.compareTo(FREE_SHIPPING_FROM) >= 0
                        ? BigDecimal.ZERO
                        : SHIPPING_FEE;

        BigDecimal totalAmount =
                subtotal.add(shippingFee);

        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setTotalAmount(totalAmount);

        Order savedOrder =
                orderRepository.saveAndFlush(order);

        return toResponse(savedOrder);
    }

    // ==========================================
    // 2. CUSTOMER ORDER HISTORY
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {

        User user = findUser(email);

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // 3. PARTICULAR CUSTOMER ORDER
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(
            String email,
            Long orderId
    ) {

        User user = findUser(email);

        Order order = orderRepository
                .findByIdAndUserId(
                        orderId,
                        user.getId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        )
                );

        return toResponse(order);
    }

    // ==========================================
    // 4. ADMIN - ALL ORDERS
    // ==========================================

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // 5. ADMIN - UPDATE ORDER STATUS
    // ==========================================

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus status
    ) {

        Order order = orderRepository
                .findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        )
                );

        OrderStatus current = order.getStatus();

        if (current == status) {
            return toResponse(order);
        }

        // Online payment safeguard.

        if (order.getPaymentMethod()
                != PaymentMethod.CASH_ON_DELIVERY) {

            boolean paid =
                    paymentRepository.existsByOrderIdAndStatus(
                            order.getId(),
                            PaymentStatus.PAID
                    );

            if (!paid) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Online payment must be verified first"
                );
            }
        }

        // Validate order status transition.

        boolean allowed = switch (current) {

            case PENDING ->
                    status == OrderStatus.CONFIRMED;

            case CONFIRMED ->
                    status == OrderStatus.PROCESSING;

            case PROCESSING ->
                    status == OrderStatus.SHIPPED;

            case SHIPPED ->
                    status == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                    status == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!allowed) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid order status transition"
            );
        }

        order.setStatus(status);

        return toResponse(
                orderRepository.saveAndFlush(order)
        );
    }

    // ==========================================
    // 6. CUSTOMER - CANCEL ORDER
    // ==========================================

    @Override
    @Transactional
    public OrderResponse cancelOrder(
            String email,
            Long orderId
    ) {

        User user = findUser(email);

        // Verify ownership and lock order.

        Order order = orderRepository
                .findByIdAndUserIdForUpdate(
                        orderId,
                        user.getId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        )
                );

        OrderStatus current = order.getStatus();

        // Prevent duplicate stock restoration.

        if (current == OrderStatus.CANCELLED) {
            return toResponse(order);
        }

        // Cancellation is allowed before shipping.

        if (current != OrderStatus.PENDING
                && current != OrderStatus.CONFIRMED
                && current != OrderStatus.PROCESSING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order cannot be cancelled after shipping"
            );
        }

        // Protect online payment orders.

        if (order.getPaymentMethod()
                != PaymentMethod.CASH_ON_DELIVERY) {

            boolean paid =
                    paymentRepository.existsByOrderIdAndStatus(
                            order.getId(),
                            PaymentStatus.PAID
                    );

            if (paid) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Paid online order requires refund processing"
                );
            }

            // A payment may still complete at Razorpay.

            boolean paymentInitiated =
                    !paymentRepository
                            .findByOrderIdOrderByCreatedAtDesc(
                                    order.getId()
                            )
                            .isEmpty();

            if (paymentInitiated) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment initiated. Contact support for cancellation"
                );
            }
        }

        // Collect quantities in product ID order.

        Map<Long, Integer> quantities = new TreeMap<>();

        for (OrderItem item : order.getItems()) {

            if (item.getProduct() == null) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Original product is unavailable"
                );
            }

            quantities.merge(
                    item.getProduct().getId(),
                    item.getQuantity(),
                    Math::addExact
            );
        }

        // Restore inventory.

        for (Map.Entry<Long, Integer> entry
                : quantities.entrySet()) {

            Product product = productRepository
                    .findByIdForUpdate(entry.getKey())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "Original product is unavailable"
                            )
                    );

            product.setStock(
                    Math.addExact(
                            product.getStock(),
                            entry.getValue()
                    )
            );

            productRepository.save(product);
        }

        // Mark order as cancelled.

        order.setStatus(OrderStatus.CANCELLED);

        return toResponse(
                orderRepository.saveAndFlush(order)
        );
    }

    // ==========================================
    // 7. CONVERT ENTITY INTO RESPONSE DTO
    // ==========================================

    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items =
                order.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getFullName(),
                order.getPhone(),
                order.getAddress(),
                order.getCity(),
                order.getState(),
                order.getPinCode(),
                order.getSubtotal(),
                order.getShippingFee(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getPaymentMethod(),
                items,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    // ==========================================
    // 8. FIND AUTHENTICATED USER
    // ==========================================

    private User findUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"
                        )
                );
    }

    // ==========================================
    // 9. CONVERT ORDER ITEM INTO DTO
    // ==========================================

    private OrderItemResponse toItemResponse(
            OrderItem item
    ) {

        return new OrderItemResponse(
                item.getId(),
                item.getProduct() != null
                        ? item.getProduct().getId()
                        : null,
                item.getProductName(),
                item.getBrand(),
                item.getImageUrl(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }
}
