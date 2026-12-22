package com.nexora.payment.service;

import com.nexora.payment.dto.OrderDetailsResponse;
import com.nexora.payment.dto.PaymentResponse;
import com.nexora.payment.entity.Payment;
import com.nexora.payment.entity.PaymentStatus;
import com.nexora.payment.repository.PaymentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentPersistenceService {

    private final PaymentRepository repository;

    public PaymentPersistenceService(
            PaymentRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Optional<PaymentResponse> findByOrderId(
            Long orderId
    ) {
        return repository.findByOrderId(orderId)
            .map(PaymentMapper::toResponse);
    }

    @Transactional
    public PaymentResponse createPayment(
            OrderDetailsResponse order
    ) {

        if (repository.findByOrderId(order.id()).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Payment record already exists"
            );
        }

        Payment payment = new Payment();

        payment.setOrderId(order.id());
        payment.setUserId(order.userId());
        payment.setAmount(order.totalAmount());
        payment.setCurrency("INR");
        payment.setStatus(PaymentStatus.CREATING);

        return PaymentMapper.toResponse(
            repository.saveAndFlush(payment)
        );
    }

    @Transactional
    public PaymentResponse attachProviderOrder(
            Long orderId,
            String providerOrderId
    ) {

        Payment payment = findLockedPayment(orderId);

        if (payment.getStatus() == PaymentStatus.PENDING &&
            providerOrderId.equals(payment.getRazorpayOrderId())) {

            return PaymentMapper.toResponse(payment);
        }

        if (payment.getStatus() != PaymentStatus.CREATING) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Invalid payment state"
            );
        }

        payment.setRazorpayOrderId(providerOrderId);
        payment.setStatus(PaymentStatus.PENDING);

        return PaymentMapper.toResponse(
            repository.saveAndFlush(payment)
        );
    }

    @Transactional
    public void markCreationUncertain(Long orderId) {

        Payment payment = findLockedPayment(orderId);

        if (payment.getStatus() == PaymentStatus.CREATING) {

            payment.setStatus(
                PaymentStatus.RECONCILIATION_PENDING
            );

            repository.saveAndFlush(payment);
        }
    }

    @Transactional(readOnly = true)
    public PaymentResponse getCustomerPayment(
            Long orderId,
            Long userId
    ) {

        Payment payment = repository.findByOrderId(orderId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Payment not found"
            ));

        if (!userId.equals(payment.getUserId())) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Payment not found"
            );
        }

        return PaymentMapper.toResponse(payment);
    }

    @Transactional
    public PaymentResponse markPaid(
            Long orderId,
            Long userId,
            String providerOrderId,
            String providerPaymentId
    ) {

        Payment payment = findLockedPayment(orderId);

        if (!userId.equals(payment.getUserId())) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Payment not found"
            );
        }

        if (!providerOrderId.equals(payment.getRazorpayOrderId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Provider order mismatch"
            );
        }

        if (payment.getStatus() == PaymentStatus.PAID) {

            if (providerPaymentId.equals(
                    payment.getRazorpayPaymentId())) {

                return PaymentMapper.toResponse(payment);
            }

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Order already paid"
            );
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Payment is not pending"
            );
        }

        repository.findByRazorpayPaymentId(providerPaymentId)
            .ifPresent(existing -> {

                if (!existing.getId().equals(payment.getId())) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Payment ID already used"
                    );
                }
            });

        payment.setRazorpayPaymentId(providerPaymentId);
        payment.setStatus(PaymentStatus.PAID);
        payment.setOrderSynchronized(false);

        return PaymentMapper.toResponse(
            repository.saveAndFlush(payment)
        );
    }

    @Transactional
    public PaymentResponse markOrderSynchronized(
            Long orderId
    ) {

        Payment payment = findLockedPayment(orderId);

        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Payment is not paid"
            );
        }

        payment.setOrderSynchronized(true);

        return PaymentMapper.toResponse(
            repository.saveAndFlush(payment)
        );
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(
            Long userId
    ) {

        return repository
            .findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(PaymentMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {

        return repository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(PaymentMapper::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getUnsynchronizedPayments() {

        return repository
            .findByStatusAndOrderSynchronizedFalseOrderByCreatedAtAsc(
                PaymentStatus.PAID
            )
            .stream()
            .map(PaymentMapper::toResponse)
            .toList();
    }

    private Payment findLockedPayment(Long orderId) {

        return repository.findByOrderIdForUpdate(orderId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Payment not found"
            ));
    }
}
