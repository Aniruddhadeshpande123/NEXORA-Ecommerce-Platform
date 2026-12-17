package com.nexora.backend.service;


import com.nexora.backend.dto.AdminPaymentResponse;
import com.nexora.backend.dto.AdminPaymentSummaryResponse;
import com.nexora.backend.entity.Payment;
import com.nexora.backend.entity.PaymentStatus;
import com.nexora.backend.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminPaymentService {

    private final PaymentRepository paymentRepository;

    // Constructor Dependency Injection
    public AdminPaymentService(
            PaymentRepository paymentRepository
    ) {
        this.paymentRepository = paymentRepository;
    }

    // Retrieve all payments or filter by status
    public List<AdminPaymentResponse> getAllPayments(
            PaymentStatus status
    ) {

        List<Payment> payments;

        if (status == null) {

            payments = paymentRepository
                    .findAllByOrderByCreatedAtDesc();

        } else {

            payments = paymentRepository
                    .findByStatusOrderByCreatedAtDesc(status);
        }

        return payments.stream()
                .map(this::toResponse)
                .toList();
    }

    // Calculate payment dashboard statistics
    public AdminPaymentSummaryResponse getPaymentSummary() {

        return new AdminPaymentSummaryResponse(

                paymentRepository.count(),

                paymentRepository.countByStatus(
                        PaymentStatus.PAID
                ),

                paymentRepository.countByStatus(
                        PaymentStatus.PENDING
                ),

                paymentRepository.countByStatus(
                        PaymentStatus.FAILED
                ),

                paymentRepository.countByStatus(
                        PaymentStatus.REFUND_PENDING
                ),

                paymentRepository.countByStatus(
                        PaymentStatus.REFUNDED
                ),

                paymentRepository.sumAmountByStatus(
                        PaymentStatus.PAID
                ),

                paymentRepository.sumAmountByStatus(
                        PaymentStatus.REFUNDED
                )
        );
    }

    // Convert Payment entity into DTO
    private AdminPaymentResponse toResponse(
            Payment payment
    ) {

        return new AdminPaymentResponse(

                payment.getId(),

                payment.getOrder().getId(),

                payment.getOrder().getUser().getName(),

                payment.getOrder().getUser().getEmail(),

                payment.getRazorpayOrderId(),

                payment.getRazorpayPaymentId(),

                payment.getAmount(),

                payment.getCurrency(),

                payment.getStatus(),

                payment.getCreatedAt(),

                payment.getUpdatedAt()
        );
    }
}
