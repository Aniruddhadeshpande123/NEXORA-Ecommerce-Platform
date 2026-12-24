package com.nexora.order.dto;

import com.nexora.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(

    @NotNull
    OrderStatus status

) {
}
