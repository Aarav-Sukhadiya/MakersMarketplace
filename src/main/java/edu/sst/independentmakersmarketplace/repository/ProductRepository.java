package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ─── Derived Query Method ─────────────────────────────────────

    /** Listings of one owner: SELECT ... WHERE owner_id = ?. */
    List<Product> findByOwner_Id(Long ownerId);

    // ─── Custom JPQL ──────────────────────────────────────────────

    /** Listings carrying the whole tag (case-insensitive), each listing once. */
    @Query("SELECT DISTINCT p FROM Product p JOIN p.tags t " +
            "WHERE LOWER(t) = LOWER(:tag) ORDER BY p.id")
    List<Product> findDistinctByTag(@Param("tag") String tag);
}
