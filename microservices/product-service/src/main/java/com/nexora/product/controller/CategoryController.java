package com.nexora.product.controller;

import com.nexora.product.dto.ProductResponse;
import com.nexora.product.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

    // Category response structure
    public record CategoryResponse(
            Long id,
            String slug,
            String name,
            long productCount
    ) {}

    // GET /api/categories
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getCategories() {

        List<ProductResponse> products =
                productService.getProducts(null, null, null);

        List<CategoryResponse> categories = List.of(

                new CategoryResponse(
                        1L, "smartphones", "Smartphones",
                        countProducts(products, "smartphones")
                ),

                new CategoryResponse(
                        2L, "laptops", "Laptops",
                        countProducts(products, "laptops")
                ),

                new CategoryResponse(
                        3L, "audio", "Audio",
                        countProducts(products, "audio")
                ),

                new CategoryResponse(
                        4L, "wearables", "Wearables",
                        countProducts(products, "wearables")
                ),

                new CategoryResponse(
                        5L, "cameras", "Cameras",
                        countProducts(products, "cameras")
                ),

                new CategoryResponse(
                        6L, "home-living", "Home & Living",
                        countProducts(products, "home-living")
                )
        );

        return ResponseEntity.ok(categories);
    }

    // Calculate product count for each category
    private long countProducts(
            List<ProductResponse> products,
            String category
    ) {
        return products.stream()
                .filter(product ->
                        category.equalsIgnoreCase(product.category())
                )
                .count();
    }
}
