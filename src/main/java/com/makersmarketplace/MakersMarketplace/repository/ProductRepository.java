package com.makersmarketplace.MakersMarketplace.repository;

import com.makersmarketplace.MakersMarketplace.model.Product;
import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /** The public catalogue: SELECT * FROM products WHERE status = ? ORDER BY id. */
    List<Product> findByStatusOrderByIdAsc(ProductStatus status);

    /** Every listing of one seller, in any status (the seller's own view). */
    List<Product> findBySeller_IdOrderByIdAsc(Long sellerId);

    // ─── Custom JPQL ──────────────────────────────────────────────
    // Each filter is optional: a null category or price bound matches everything.
    // The text filter is never null; the service passes "" to match every name.

    @Query("SELECT p FROM Product p " +
            "WHERE p.status = :status " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR p.price <= :maxPrice) " +
            "AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "     OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "ORDER BY p.id")
    List<Product> search(@Param("status") ProductStatus status,
                         @Param("query") String query,
                         @Param("category") ProductCategory category,
                         @Param("minPrice") BigDecimal minPrice,
                         @Param("maxPrice") BigDecimal maxPrice);
}
