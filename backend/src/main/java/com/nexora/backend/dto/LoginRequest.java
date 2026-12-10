package com.nexora.backend.dto;

import jakarta.validation.constraints.NotBlank;

/** The JSON a person sends to log in. */
public record LoginRequest(

        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {
}
