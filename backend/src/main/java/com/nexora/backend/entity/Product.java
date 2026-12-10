package com.nexora.backend.entity;

// jakarta.persistence = the JPA standard. Hibernate is the library that
// implements these annotations and turns them into real SQL.
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ENTITY LAYER
 * An entity is a Java class that represents ONE TABLE in the database.
 * Each Product object = one ROW in the "products" table.
 * Each field = one COLUMN.
 *
 * Hibernate reads these annotations and (because ddl-auto=update) creates
 * the table automatically. You do not write CREATE TABLE yourself.
 */
@Entity                      // "This class is stored in the database."
@Table(name = "products")    // The table name. Without it, it would be "product".
public class Product {

    @Id   // This field is the PRIMARY KEY (unique id of each row).
    // IDENTITY = MySQL's AUTO_INCREMENT: the database picks 1, 2, 3...
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable = false -> NOT NULL column. length = 150 -> VARCHAR(150).
    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String brand;

    // Category "slug", e.g. "smartphones". In a later module this becomes a
    // relationship to a separate Category table.
    @Column(nullable = false, length = 60)
    private String category;

    @Column(length = 1000)
    private String description;

    // Money must use BigDecimal, never double: double has rounding errors
    // (0.1 + 0.2 = 0.30000000000000004). precision 12, scale 2 = DECIMAL(12,2).
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    // Price before discount. May be null when there is no discount.
    @Column(name = "original_price", precision = 12, scale = 2)
    private BigDecimal originalPrice;

    private Double rating;          // 0.0 to 5.0. Column name: rating

    @Column(name = "review_count")
    private Integer reviewCount;

    @Column(nullable = false)
    private Integer stock;          // how many units are available

    @Column(length = 40)
    private String badge;           // e.g. "New", "Bestseller" (optional)

    @Column(nullable = false)
    private boolean featured;       // shown on the homepage when true

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // Hibernate fills these automatically when the row is inserted/updated.
    // updatable = false -> createdAt never changes after the first insert.
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * JPA REQUIRES a no-argument constructor. Hibernate uses it to create an
     * empty object, then fills the fields with data read from the database.
     */
    public Product() {
    }

    // ---------------------------------------------------------------
    // Getters and setters.
    // Fields are "private" (hidden) - this is ENCAPSULATION. Other classes
    // read them through getX() and change them through setX().
    // Hibernate and Jackson also use these methods.
    // (IntelliJ can generate them: right-click > Generate > Getter and Setter)
    // ---------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getBadge() { return badge; }
    public void setBadge(String badge) { this.badge = badge; }

    // For boolean fields the getter is called isX() instead of getX().
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
