package com.nexora.payment.dto;

public record UserIdentityResponse(
    Long id,
    String name,
    String email,
    String role
) {
}
