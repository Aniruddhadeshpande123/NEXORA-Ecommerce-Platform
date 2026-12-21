package com.nexora.product.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO = Data Transfer Object: a simple object that carries data between the
 * client (Postman / React) and our API.
 *
 * WHY NOT USE THE ENTITY DIRECTLY?
 *  - The client must NOT be able to set id, createdAt or updatedAt.
 *  - We can change the database (entity) without breaking the API, and the
 *    other way round.
 *  - Validation rules for incoming data live here, in one place.
 *
 * This is a Java RECORD (Java 16+): a short way to write a class that only
 * holds data. Java automatically creates the constructor, the accessor
 * methods (name(), price()...), equals(), hashCode() and toString().
 *
 * The annotations are VALIDATION rules. They are checked when the controller
 * uses @Valid. If any rule fails, Spring rejects the request with 400 Bad
 * Request and our GlobalExceptionHandler returns the messages below.
 */
public record ProductRequest(

        @NotBlank(message = "Product name is required")          // not null, not "" and not "   "
        @Size(max = 150, message = "Product name must be at most 150 characters")
        String name,

        @NotBlank(message = "Brand is required")
        @Size(max = 80, message = "Brand must be at most 80 characters")
        String brand,

        @NotBlank(message = "Category is required")
        @Size(max = 60)
        // Regular expression: only lowercase letters, digits and hyphens, e.g. "home-living"
        @Pattern(regexp = "^[a-z0-9-]+$",
                message = "Category must be a lowercase slug like 'smartphones' or 'home-living'")
        String category,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Price can have at most 2 decimal places")
        BigDecimal price,

        // Optional (no @NotNull). Rules only apply when a value is sent.
        @DecimalMin(value = "0.01", message = "Original price must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Original price can have at most 2 decimal places")
        BigDecimal originalPrice,

        @DecimalMin(value = "0.0", message = "Rating must be between 0 and 5")
        @DecimalMax(value = "5.0", message = "Rating must be between 0 and 5")
        Double rating,

        @Min(value = 0, message = "Review count cannot be negative")
        Integer reviewCount,

        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock cannot be negative")
        Integer stock,

        @Size(max = 40, message = "Badge must be at most 40 characters")
        String badge,

        // Boolean (object) instead of boolean (primitive) so we can tell
        // "not sent" (null) apart from false.
        Boolean featured,

        @Size(max = 500, message = "Image URL must be at most 500 characters")
        String imageUrl
) {
}
