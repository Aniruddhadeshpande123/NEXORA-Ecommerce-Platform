package com.nexora.payment.repository;

import com.nexora.payment.entity.Payment;
import com.nexora.payment.entity.PaymentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    Optional<Payment> findByRazorpayOrderId(
        String razorpayOrderId
    );

    Optional<Payment> findByRazorpayPaymentId(
        String razorpayPaymentId
    );

    List<Payment> findByUserIdOrderByCreatedAtDesc(
        Long userId
    );

    List<Payment> findAllByOrderByCreatedAtDesc();

    List<Payment>
        findByStatusAndOrderSynchronizedFalseOrderByCreatedAtAsc(
            PaymentStatus status
        );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.orderId = :orderId")
    Optional<Payment> findByOrderIdForUpdate(
        @Param("orderId") Long orderId
    );
}
