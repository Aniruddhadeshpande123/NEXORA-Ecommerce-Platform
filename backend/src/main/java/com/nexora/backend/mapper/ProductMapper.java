package com.nexora.backend.mapper;

import com.nexora.backend.dto.ProductRequest;
import com.nexora.backend.dto.ProductResponse;
import com.nexora.backend.entity.Product;

/**
 * A MAPPER copies data between DTOs and entities, so the conversion code is
 * written once instead of being repeated in the service.
 *
 * All methods are "static": we call them on the class itself
 * (ProductMapper.toResponse(p)) without creating an object, because the
 * mapper has no state of its own.
 */
public final class ProductMapper {   // final = no other class can extend it

    // Private constructor: nobody can write "new ProductMapper()".
    private ProductMapper() {
    }

    /** Request DTO -> new Entity (used by CREATE). */
    public static Product toEntity(ProductRequest request) {
        Product product = new Product();
        copyFields(request, product);
        return product;
    }

    /** Copies request values onto an EXISTING entity (used by UPDATE). */
    public static void updateEntity(Product product, ProductRequest request) {
        copyFields(request, product);
    }

    /** Entity -> Response DTO (used by every endpoint that returns a product). */
    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getBrand(),
                product.getCategory(),
                product.getDescription(),
                product.getPrice(),
                product.getOriginalPrice(),
                product.getRating(),
                product.getReviewCount(),
                product.getStock(),
                product.getBadge(),
                product.isFeatured(),
                product.getImageUrl(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    // Shared by toEntity and updateEntity. trim() removes spaces at the ends.
    private static void copyFields(ProductRequest request, Product product) {
        product.setName(request.name().trim());
        product.setBrand(request.brand().trim());
        product.setCategory(request.category().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setOriginalPrice(request.originalPrice());
        // "condition ? a : b" = if condition is true use a, otherwise b.
        // Default values are used when the client does not send these fields.
        product.setRating(request.rating() != null ? request.rating() : 0.0);
        product.setReviewCount(request.reviewCount() != null ? request.reviewCount() : 0);
        product.setStock(request.stock());
        product.setBadge(request.badge());
        product.setFeatured(Boolean.TRUE.equals(request.featured())); // null -> false
        product.setImageUrl(request.imageUrl());
    }
}
