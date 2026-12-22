package com.nexora.payment.dto;

import jakarta.validation.constraints.*;

public record VerifyPaymentRequest(

    @NotNull
    @Positive
    Long orderId,

    @NotBlank
    @Size(max = 100)
    String razorpayOrderId,

    @NotBlank
    @Size(max = 100)
    String razorpayPaymentId,

    @NotBlank
    @Pattern(regexp = "[a-fA-F0-9]{64}")
    String razorpaySignature

) {}
