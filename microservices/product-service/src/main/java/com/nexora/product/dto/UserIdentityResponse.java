package com.nexora.product.dto;

public record UserIdentityResponse(
        Long id,
        String name,
        String email,
        String role
) {
}
