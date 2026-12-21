package com.nexora.product.service;

import com.nexora.product.dto.ProductRequest;
import com.nexora.product.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    List<ProductResponse> getProducts(
            String search,
            String category,
            Boolean featured
    );

    ProductResponse getProductById(Long id);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(
            Long id,
            ProductRequest request
    );

    void deleteProduct(Long id);
}
