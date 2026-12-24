package com.nexora.auth.dto;

import com.nexora.auth.entity.Role;

public record AuthResponse(
        Long id,
        String name,
        String email,
        Role role,
        String token
) {
}
