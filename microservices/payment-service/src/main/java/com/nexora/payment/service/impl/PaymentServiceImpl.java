package com.nexora.payment.service.impl;

import com.nexora.payment.client.OrderServiceClient;
import com.nexora.payment.client.RazorpayGateway;
import com.nexora.payment.dto.*;
import com.nexora.payment.entity.PaymentStatus;
import com.nexora.payment.service.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentPersistenceService persistence;
    private final OrderServiceClient orderClient;
    private final RazorpayGateway razorpay;
    private final PaymentAmountCalculator calculator;
    private final PaymentSynchronizationService synchronization;

    public PaymentServiceImpl(
            PaymentPersistenceService persistence,
            OrderServiceClient orderClient,
            RazorpayGateway razorpay,
            PaymentAmountCalculator calculator,
            PaymentSynchronizationService synchronization
    ) {

        this.persistence = persistence;
        this.orderClient = orderClient;
        this.razorpay = razorpay;
        this.calculator = calculator;
        this.synchronization = synchronization;
    }

    @Override
    public synchronized CreatePaymentResponse createPayment(
            Long userId,
            String token,
            CreatePaymentRequest request
    ) {

        Long orderId = request.orderId();

        OrderDetailsResponse order =
            orderClient.getCustomerOrder(
                orderId,
                userId,
                token
            );

        orderClient.validatePaymentEligibility(order);

        long amount = calculator.toPaise(
            order.totalAmount()
        );

        Optional<PaymentResponse> existing =
            persistence.findByOrderId(orderId);

        if (existing.isPresent()) {

            PaymentResponse payment = existing.get();

            if (!userId.equals(payment.userId())) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Payment not found"
                );
            }

            if (payment.amount().compareTo(
                    order.totalAmount()) != 0) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment amount mismatch"
                );
            }

            if (payment.status() == PaymentStatus.PENDING &&
                payment.razorpayOrderId() != null) {

                return toCreateResponse(payment);
            }

            if (payment.status() == PaymentStatus.PAID) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order already paid"
                );
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Payment requires reconciliation"
            );
        }

        persistence.createPayment(order);

        try {

            String providerOrderId =
                razorpay.createOrder(orderId, amount);

            PaymentResponse payment =
                persistence.attachProviderOrder(
                    orderId,
                    providerOrderId
                );

            return toCreateResponse(payment);

        } catch (RuntimeException exception) {

            persistence.markCreationUncertain(orderId);

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Payment creation requires reconciliation"
            );
        }
    }

    @Override
    public synchronized PaymentResponse verifyPayment(
            Long userId,
            VerifyPaymentRequest request
    ) {

        PaymentResponse payment =
            persistence.getCustomerPayment(
                request.orderId(),
                userId
            );

        if (!request.razorpayOrderId().equals(
                payment.razorpayOrderId())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid provider order ID"
            );
        }

        boolean validSignature =
            razorpay.verifySignature(
                payment.razorpayOrderId(),
                request.razorpayPaymentId(),
                request.razorpaySignature()
            );

        if (!validSignature) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid payment signature"
            );
        }

        if (payment.status() == PaymentStatus.PAID) {

            if (request.razorpayPaymentId().equals(
                    payment.razorpayPaymentId())) {

                return synchronization.synchronizePayment(payment);
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order already paid"
            );
        }

        if (payment.status() != PaymentStatus.PENDING) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Payment is not pending"
            );
        }

        razorpay.verifyCapturedPayment(
            payment.razorpayOrderId(),
            request.razorpayPaymentId(),
            calculator.toPaise(payment.amount())
        );

        PaymentResponse paid = persistence.markPaid(
            request.orderId(),
            userId,
            payment.razorpayOrderId(),
            request.razorpayPaymentId()
        );

        return synchronization.synchronizePayment(paid);
    }

    @Override
    public PaymentResponse getMyPayment(
            Long userId,
            Long orderId
    ) {

        return persistence.getCustomerPayment(
            orderId,
            userId
        );
    }

    @Override
    public List<PaymentResponse> getMyPayments(
            Long userId
    ) {

        return persistence.getCustomerPayments(userId);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {

        return persistence.getAllPayments();
    }

    private CreatePaymentResponse toCreateResponse(
            PaymentResponse payment
    ) {

        return new CreatePaymentResponse(
            payment.orderId(),
            payment.razorpayOrderId(),
            razorpay.getKeyId(),
            calculator.toPaise(payment.amount()),
            payment.currency()
        );
    }
}
