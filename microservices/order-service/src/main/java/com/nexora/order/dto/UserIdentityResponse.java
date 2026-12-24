package com.nexora.order.dto;

public record UserIdentityResponse(
    Long id,
    String name,
    String email,
    String role
) {
}
