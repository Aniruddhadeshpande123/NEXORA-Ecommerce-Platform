package com.nexora.backend.service;

import com.nexora.backend.dto.ProductRequest;
import com.nexora.backend.dto.ProductResponse;

import java.util.List;

/**
 * SERVICE LAYER - interface (the "contract").
 *
 * The service layer holds the BUSINESS LOGIC: the rules of our shop, such
 * as "a product name must be unique" or "the original price cannot be lower
 * than the selling price".
 *
 * Why an interface + a separate implementation class?
 *  - The controller depends on this interface, not on the concrete class
 *    ("program to an interface"). We can swap the implementation later
 *    (e.g. add caching) without touching the controller.
 *  - In unit tests we can easily replace it with a fake ("mock").
 */
public interface ProductService {

    List<ProductResponse> getProducts(String search, String category, Boolean featured);

    ProductResponse getProductById(Long id);

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
