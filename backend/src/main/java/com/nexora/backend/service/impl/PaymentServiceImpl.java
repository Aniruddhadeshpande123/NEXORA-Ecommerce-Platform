
package com.nexora.backend.service.impl;

import com.nexora.backend.dto.PaymentOrderRequest;
import com.nexora.backend.dto.PaymentOrderResponse;
import com.nexora.backend.dto.PaymentVerificationRequest;
import com.nexora.backend.dto.OrderResponse;

import com.nexora.backend.entity.Order;
import com.nexora.backend.entity.User;
import com.nexora.backend.entity.Payment;
import com.nexora.backend.entity.PaymentStatus;
import com.nexora.backend.entity.PaymentMethod;
import com.nexora.backend.entity.OrderStatus;

import com.nexora.backend.repository.OrderRepository;
import com.nexora.backend.repository.PaymentRepository;
import com.nexora.backend.repository.UserRepository;

import com.nexora.backend.service.PaymentService;
import com.nexora.backend.service.OrderService;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final RazorpayClient razorpayClient;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // Constructor Dependency Injection

    public PaymentServiceImpl(
            RazorpayClient razorpayClient,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            UserRepository userRepository,
            OrderService orderService
    ) {
        this.razorpayClient = razorpayClient;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.orderService = orderService;
    }

    // ==========================================
    // 1. CREATE RAZORPAY PAYMENT ORDER
    // ==========================================

    @Override
    @Transactional
    public PaymentOrderResponse createPaymentOrder(
            String email,
            PaymentOrderRequest request
    ) {

        // Find authenticated customer.

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"
                        )
                );

        // Verify ownership and lock order.

        Order order = orderRepository
                .findByIdAndUserIdForUpdate(
                        request.orderId(),
                        user.getId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        )
                );

        // Reject Cash on Delivery orders.

        if (order.getPaymentMethod()
                == PaymentMethod.CASH_ON_DELIVERY) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This is a Cash on Delivery order"
            );
        }

        // Validate order status.

        if (order.getStatus() != OrderStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is not eligible for payment"
            );
        }

        // Prevent duplicate successful payments.

        if (paymentRepository.existsByOrderIdAndStatus(
                order.getId(),
                PaymentStatus.PAID
        )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order is already paid"
            );
        }

        // Convert rupees into paise.

        long amountInPaise = order.getTotalAmount()
                .movePointRight(2)
                .longValueExact();

        if (amountInPaise <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment amount"
            );
        }

        // Reuse existing pending payment order.

        for (Payment existing : paymentRepository
                .findByOrderIdOrderByCreatedAtDesc(
                        order.getId()
                )) {

            if (existing.getStatus()
                    == PaymentStatus.PENDING
                    && existing.getRazorpayOrderId() != null) {

                if (existing.getAmount().compareTo(
                        order.getTotalAmount()) != 0
                        || !"INR".equals(existing.getCurrency())) {

                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Payment details require reconciliation"
                    );
                }

                return new PaymentOrderResponse(
                        order.getId(),
                        existing.getRazorpayOrderId(),
                        amountInPaise,
                        existing.getCurrency(),
                        keyId
                );
            }
        }

        try {

            // Prepare Razorpay order details.

            JSONObject options = new JSONObject();

            options.put("amount", amountInPaise);
            options.put("currency", "INR");
            options.put(
                    "receipt",
                    "NEXORA_" + order.getId()
            );

            // Create Razorpay order.

            com.razorpay.Order razorpayOrder =
                    razorpayClient.orders.create(options);

            String razorpayOrderId =
                    razorpayOrder.get("id");

            // Create local payment record.

            Payment payment = new Payment();

            payment.setOrder(order);
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setAmount(order.getTotalAmount());
            payment.setCurrency("INR");
            payment.setStatus(PaymentStatus.PENDING);

            paymentRepository.saveAndFlush(payment);

            // Return checkout information.

            return new PaymentOrderResponse(
                    order.getId(),
                    razorpayOrderId,
                    amountInPaise,
                    "INR",
                    keyId
            );

        } catch (RazorpayException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to create payment order"
            );
        }
    }

    // ==========================================
    // 2. VERIFY RAZORPAY PAYMENT
    // ==========================================

    @Override
    @Transactional
    public OrderResponse verifyPayment(
            String email,
            PaymentVerificationRequest request
    ) {

        // Find authenticated customer.

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"
                        )
                );

        // Verify ownership and lock order.

        Order order = orderRepository
                .findByIdAndUserIdForUpdate(
                        request.orderId(),
                        user.getId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order not found"
                        )
                );

        // Reject Cash on Delivery orders.

        if (order.getPaymentMethod()
                == PaymentMethod.CASH_ON_DELIVERY) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment method"
            );
        }

        // Find existing payment record.

        Payment payment = paymentRepository
                .findByRazorpayOrderId(
                        request.razorpayOrderId()
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Payment order not found"
                        )
                );

        // Verify payment belongs to this order.

        if (!payment.getOrder().getId()
                .equals(order.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment order mismatch"
            );
        }

        try {

            // Prepare signature verification details.

            JSONObject attributes = new JSONObject();

            attributes.put(
                    "razorpay_order_id",
                    payment.getRazorpayOrderId()
            );

            attributes.put(
                    "razorpay_payment_id",
                    request.razorpayPaymentId()
            );

            attributes.put(
                    "razorpay_signature",
                    request.razorpaySignature()
            );

            // Verify HMAC SHA-256 signature.

            boolean validSignature =
                    Utils.verifyPaymentSignature(
                            attributes,
                            keySecret
                    );

            if (!validSignature) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid payment signature"
                );
            }

            // Handle repeated verification requests.

            if (payment.getStatus() == PaymentStatus.PAID
                    && request.razorpayPaymentId()
                    .equals(payment.getRazorpayPaymentId())) {

                return orderService.getMyOrder(
                        email,
                        order.getId()
                );
            }

            // Validate order and payment status.

            if (order.getStatus() != OrderStatus.PENDING
                    || payment.getStatus()
                    != PaymentStatus.PENDING) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment requires reconciliation"
                );
            }

            // Prevent duplicate successful payments.

            if (paymentRepository.existsByOrderIdAndStatus(
                    order.getId(),
                    PaymentStatus.PAID
            )) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Order is already paid"
                );
            }

            // Fetch actual payment from Razorpay.

            com.razorpay.Payment razorpayPayment =
                    razorpayClient.payments.fetch(
                            request.razorpayPaymentId()
                    );

            String providerOrderId =
                    razorpayPayment.get("order_id");

            String currency =
                    razorpayPayment.get("currency");

            String status =
                    razorpayPayment.get("status");

            Number providerAmount =
                    razorpayPayment.get("amount");

            long expectedAmount = order.getTotalAmount()
                    .movePointRight(2)
                    .longValueExact();

            // Validate actual payment details.

            if (!payment.getRazorpayOrderId()
                    .equals(providerOrderId)
                    || !"INR".equals(currency)
                    || providerAmount == null
                    || providerAmount.longValue()
                    != expectedAmount
                    || payment.getAmount().compareTo(
                    order.getTotalAmount()) != 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Payment details mismatch"
                );
            }

            // Confirm payment has been captured.

            if (!"captured".equals(status)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment has not been captured"
                );
            }

            // Prevent reuse of payment ID.

            if (paymentRepository.findByRazorpayPaymentId(
                    request.razorpayPaymentId()
            ).filter(existing ->
                    !existing.getId().equals(payment.getId())
            ).isPresent()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment ID already used"
                );
            }

            // Update local payment record.

            payment.setRazorpayPaymentId(
                    request.razorpayPaymentId()
            );

            payment.setStatus(PaymentStatus.PAID);

            paymentRepository.saveAndFlush(payment);

            // Confirm NEXORA order.

            order.setStatus(OrderStatus.CONFIRMED);

            orderRepository.saveAndFlush(order);

            // Return updated order response.

            return orderService.getMyOrder(
                    email,
                    order.getId()
            );

        } catch (RazorpayException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to verify payment"
            );
        }
    }
}
