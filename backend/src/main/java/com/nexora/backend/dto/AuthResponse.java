package com.nexora.backend.dto;

import com.nexora.backend.entity.Role;

public record AuthResponse(
        Long id,
        String name,
        String email,
        Role role,
        String token
) {
}