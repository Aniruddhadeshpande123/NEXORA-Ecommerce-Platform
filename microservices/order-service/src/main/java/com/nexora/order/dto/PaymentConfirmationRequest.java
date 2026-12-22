package com.nexora.order.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentConfirmationRequest(

    @NotNull
    @Positive
    Long orderId,

    @NotNull
    @Positive
    Long userId,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 12, fraction = 2)
    BigDecimal amount,

    @NotBlank
    @Pattern(regexp = "INR")
    String currency,

    @NotBlank
    @Size(max = 100)
    @Pattern(regexp = "pay_[A-Za-z0-9]+")
    String razorpayPaymentId

) {}
