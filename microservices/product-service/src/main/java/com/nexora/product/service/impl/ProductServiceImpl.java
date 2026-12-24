package com.nexora.product.service.impl;

import com.nexora.product.dto.ProductRequest;
import com.nexora.product.dto.ProductResponse;
import com.nexora.product.entity.Product;
import com.nexora.product.entity.ReservationStatus;
import com.nexora.product.repository.StockReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.nexora.product.mapper.ProductMapper;
import com.nexora.product.repository.ProductRepository;
import com.nexora.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SERVICE LAYER - implementation.
 *
 * @Service tells Spring: "create ONE object (a bean) of this class at startup
 * and manage it". Spring will then inject it wherever a ProductService is
 * needed (our controller).
 */
@Service
public class ProductServiceImpl implements ProductService {

    // "final" = must be set once (in the constructor) and never changed.
    private final ProductRepository productRepository;
    private final StockReservationRepository reservationRepository;

    /**
     * CONSTRUCTOR INJECTION (Dependency Injection).
     * We do NOT write "new ProductRepository()" - we can't, it's an interface
     * whose implementation Spring generated. Instead we ASK for it here, and
     * Spring passes ("injects") the bean in when it creates this service.
     * With a single constructor, Spring does this automatically; the
     * @Autowired annotation is not needed.
     */
    public ProductServiceImpl(
            ProductRepository productRepository,
            StockReservationRepository reservationRepository) {
        this.productRepository = productRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Returns products, optionally filtered.
     * @Transactional(readOnly = true): runs inside a database transaction that
     * only reads data, which lets Hibernate skip some work (faster).
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProducts(String search, String category, Boolean featured) {
        List<Product> products = productRepository.search(
                blankToNull(search), blankToNull(category), featured);

        // Stream API: take each Product, convert it with the mapper,
        // and collect the results into a new List<ProductResponse>.
        // ProductMapper::toResponse is a "method reference" = p -> ProductMapper.toResponse(p)
        return products.stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return ProductMapper.toResponse(findProductOrThrow(id));
    }

    /**
     * @Transactional (read-write): if anything fails inside this method,
     * all database changes made in it are ROLLED BACK (undone), so the
     * database is never left half-updated.
     */
    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        // Business rule 1: no two products with the same name.
        if (productRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A product named '" + request.name().trim() + "' already exists");
        }
        // Business rule 2: discount prices must make sense.
        validatePrices(request);

        Product product = ProductMapper.toEntity(request);   // DTO -> Entity
        Product saved = productRepository.save(product);     // INSERT; MySQL assigns the id
        return ProductMapper.toResponse(saved);              // Entity -> DTO
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findByIdForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));            // 404 if missing

        if (productRepository.existsByNameIgnoreCaseAndIdNot(request.name().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Another product named '" + request.name().trim() + "' already exists");
        }
        validatePrices(request);

        if (reservationRepository.existsByProductIdAndStatus(
                id, ReservationStatus.RESERVED)
                && !java.util.Objects.equals(
                    product.getStock(), request.stock())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot modify stock while active reservations exist"
            );
        }

        ProductMapper.updateEntity(product, request);        // change the fields
        // save() on an entity that already has an id runs an UPDATE.
        // saveAndFlush sends it to MySQL now, so updatedAt is filled in the response.
        Product saved = productRepository.saveAndFlush(product);
        return ProductMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findByIdForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));            // 404 if missing
        if (reservationRepository.existsByProductIdAndStatus(
                id, ReservationStatus.RESERVED)
                || reservationRepository.existsByProductIdAndStatus(
                id, ReservationStatus.CONFIRMED)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete product with active or confirmed reservations"
            );
        }

        productRepository.delete(product);                   // DELETE FROM products WHERE id = ?
    }

    // ---------------- private helper methods ----------------

    /**
     * findById returns an Optional<Product>: a box that may or may not
     * contain a product. orElseThrow() gives us the product, or throws our
     * exception if the box is empty. The GlobalExceptionHandler turns that
     * exception into a 404 Not Found response.
     */
    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found with id " + id));
    }

    private void validatePrices(ProductRequest request) {
        // BigDecimal is compared with compareTo(), not with < or >.
        // a.compareTo(b) < 0 means a is less than b.
        if (request.originalPrice() != null
                && request.originalPrice().compareTo(request.price()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Original price must be greater than or equal to the selling price");
        }
    }

    // Treat "" or "   " the same as "no filter".
    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
