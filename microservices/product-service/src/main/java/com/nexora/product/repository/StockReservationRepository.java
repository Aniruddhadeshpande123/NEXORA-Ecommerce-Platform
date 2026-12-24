package com.nexora.product.repository;

import com.nexora.product.entity.StockReservation;
import com.nexora.product.entity.ReservationStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation> findByOrderIdAndProductId(
            Long orderId,
            Long productId
    );

    List<StockReservation> findByOrderId(Long orderId);

    boolean existsByProductIdAndStatus(
            Long productId,
            ReservationStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM StockReservation r
        WHERE r.orderId = :orderId
        AND r.productId = :productId
        """)
    Optional<StockReservation> findForUpdate(
            @Param("orderId") Long orderId,
            @Param("productId") Long productId
    );
}
