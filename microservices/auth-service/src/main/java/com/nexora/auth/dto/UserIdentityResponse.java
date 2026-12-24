package com.nexora.auth.dto;

public record UserIdentityResponse(
        Long id,
        String name,
        String email,
        String role
) {
}
