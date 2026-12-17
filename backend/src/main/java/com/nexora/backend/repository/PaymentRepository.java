
package com.nexora.backend.repository;

import com.nexora.backend.entity.Payment;
import com.nexora.backend.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayOrderId(
            String razorpayOrderId
    );

    Optional<Payment> findByRazorpayPaymentId(
            String razorpayPaymentId
    );

    List<Payment> findByOrderIdOrderByCreatedAtDesc(
            Long orderId
    );

    boolean existsByOrderIdAndStatus(
            Long orderId,
            PaymentStatus status
    );

    List<Payment> findAllByOrderByCreatedAtDesc();

    long countByStatus(PaymentStatus status);

    // Filter payments by status
    List<Payment> findByStatusOrderByCreatedAtDesc(
            PaymentStatus status
    );

    // Calculate total payment amount by status
    @Query("SELECT COALESCE(SUM(p.amount), 0) " +
            "FROM Payment p WHERE p.status = :status")
    BigDecimal sumAmountByStatus(
            @Param("status") PaymentStatus status
    );
}
