package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ─── Derived Query Method ─────────────────────────────────────

    /** Listings of one owner: SELECT ... WHERE owner_id = ?. */
    Page<Product> findByOwner_Id(Long ownerId, Pageable pageable);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /** Listings carrying the whole tag (case-insensitive), each listing once. */
    @Query(value = "SELECT DISTINCT p FROM Product p JOIN p.tags t " +
            "WHERE LOWER(t) = LOWER(:tag)",
            countQuery = "SELECT COUNT(DISTINCT p) FROM Product p JOIN p.tags t " +
                    "WHERE LOWER(t) = LOWER(:tag)")
    Page<Product> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
