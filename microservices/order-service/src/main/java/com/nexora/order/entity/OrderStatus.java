package com.nexora.order.entity;

public enum OrderStatus {
    CREATING,
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCEL_PENDING,
    CANCELLED,
    FAILED,
    COMPENSATION_PENDING
}
