package com.nexora.order.dto;

import com.nexora.order.entity.PaymentMethod;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record PlaceOrderRequest(

    @NotBlank
    @Size(max = 64)
    @Pattern(regexp = "[A-Za-z0-9_-]+")
    String requestId,

    @NotEmpty
    @Size(max = 50)
    List<@NotNull @Valid OrderItemRequest> items,

    @NotBlank
    @Size(max = 1000)
    String shippingAddress,

    @NotNull
    PaymentMethod paymentMethod

) {
}
