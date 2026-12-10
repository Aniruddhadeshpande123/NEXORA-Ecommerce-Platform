package com.nexora.backend.controller;

import com.nexora.backend.dto.ProductRequest;
import com.nexora.backend.dto.ProductResponse;
import com.nexora.backend.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * CONTROLLER LAYER (the "front door" of the API).
 * Its only jobs:
 *   1. receive the HTTP request,
 *   2. read the inputs (URL path, query parameters, JSON body),
 *   3. call the service,
 *   4. return the HTTP response (status code + JSON).
 * No business rules and no database code here.
 *
 * @RestController = @Controller + @ResponseBody:
 *   every method's return value is converted to JSON automatically
 *   (by Jackson), instead of being treated as the name of an HTML page.
 *
 * @RequestMapping("/api/products"): every URL in this class starts with
 *   /api/products.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    // Constructor injection: Spring gives us the ProductServiceImpl bean.
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET /api/products
     * GET /api/products?search=orbit
     * GET /api/products?category=audio&featured=true
     *
     * @RequestParam reads a query parameter (the part after "?").
     * required = false -> the parameter is optional; it is null when missing.
     * ResponseEntity.ok(body) -> HTTP 200 OK with the list as JSON.
     */
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean featured) {
        return ResponseEntity.ok(productService.getProducts(search, category, featured));
    }

    /**
     * GET /api/products/5
     * @PathVariable takes the {id} part of the URL and converts it to a Long.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    /**
     * POST /api/products   (JSON body = the new product)
     *
     * @RequestBody: convert the JSON body into a ProductRequest object.
     * @Valid: run the validation rules in ProductRequest first. If they fail,
     *         this method is NOT called and the client gets 400 Bad Request.
     *
     * Returns 201 Created (the correct status for "a new thing was made")
     * plus a "Location" header with the new product's URL.
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.createProduct(request);

        // Builds e.g. http://localhost:8080/api/products/13
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /**
     * PUT /api/products/5   (JSON body = the full updated product)
     * PUT replaces all editable fields, so the client sends the complete product.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                         @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    /**
     * DELETE /api/products/5
     * Returns 204 No Content: "it worked, and there is nothing to send back".
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
