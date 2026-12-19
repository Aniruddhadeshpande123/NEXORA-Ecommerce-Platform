package com.nexora.product.service;

import com.nexora.product.dto.ProductResponse;
import java.util.List;

public interface ProductService {

    List<ProductResponse> getProducts(
            String search,
            String category,
            Boolean featured
    );

    ProductResponse getProductById(Long id);
}
