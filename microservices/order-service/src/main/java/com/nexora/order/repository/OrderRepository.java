package com.nexora.order.repository;

import com.nexora.order.entity.Order;
import com.nexora.order.entity.OrderStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository
        extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(
        Long userId
    );

    Optional<Order> findByIdAndUserId(
        Long id,
        Long userId
    );

    Optional<Order> findByUserIdAndRequestId(
        Long userId,
        String requestId
    );

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByStatusOrderByCreatedAtAsc(
        OrderStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdForUpdate(
        @Param("id") Long id
    );
}
