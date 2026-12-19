package com.nexora.product.service.impl;

import com.nexora.product.dto.ProductResponse;
import com.nexora.product.mapper.ProductMapper;
import com.nexora.product.repository.ProductRepository;
import com.nexora.product.service.ProductService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<ProductResponse> getProducts(
            String search,
            String category,
            Boolean featured
    ) {
        return productRepository.search(
                blankToNull(search),
                blankToNull(category),
                featured
        )
        .stream()
        .map(ProductMapper::toResponse)
        .toList();
    }

    @Override
    public ProductResponse getProductById(Long id) {

        return productRepository.findById(id)
                .map(ProductMapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id " + id
                ));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}
