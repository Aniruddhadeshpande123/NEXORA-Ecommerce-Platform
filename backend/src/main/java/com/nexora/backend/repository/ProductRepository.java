
package com.nexora.backend.repository;

import com.nexora.backend.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, Long> {

    // Search products with optional filters
    @Query("""
            SELECT p FROM Product p
            WHERE (:category IS NULL OR p.category = :category)
              AND (:featured IS NULL OR p.featured = :featured)
              AND (:search IS NULL
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.category) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY p.id ASC
            """)
    List<Product> search(
            @Param("search") String search,
            @Param("category") String category,
            @Param("featured") Boolean featured
    );

    // Check duplicate product name
    boolean existsByNameIgnoreCase(String name);

    // Check duplicate name while updating
    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            Long id
    );

    // Lock product during order placement
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(
            @Param("id") Long id
    );
}
