package com.nexora.backend.dto;


import com.nexora.backend.entity.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record OrderRequest(

        @NotBlank
        @Size(max = 100)
        String fullName,

        @NotBlank
        @Pattern(regexp = "^[6-9][0-9]{9}$")
        String phone,

        @NotBlank
        @Size(max = 500)
        String address,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Size(max = 100)
        String state,

        @NotBlank
        @Pattern(regexp = "^[1-9][0-9]{5}$")
        String pinCode,

        @NotNull
        PaymentMethod paymentMethod,

        @NotEmpty
        List<@NotNull @Valid OrderItemRequest> items

) {
}
