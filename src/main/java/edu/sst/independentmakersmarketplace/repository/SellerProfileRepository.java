package edu.sst.independentmakersmarketplace.repository;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // save, findById and findAll(Pageable) are reused as they are.

    // ─── Derived Query Method ─────────────────────────────────────

    /** Contact-email check: SELECT ... WHERE LOWER(email) = LOWER(?). */
    Optional<SellerProfile> findByEmailIgnoreCase(String email);

    // ─── Custom JPQL ──────────────────────────────────────────────
    // There is no single "tag" property (tags is a collection), so the method
    // name is kept with an explicit query. The whole tag must match, ignoring
    // case, and DISTINCT returns each profile once.

    @Query(value = "SELECT DISTINCT s FROM SellerProfile s JOIN s.tags t " +
            "WHERE LOWER(t) = LOWER(:tag)",
            countQuery = "SELECT COUNT(DISTINCT s) FROM SellerProfile s JOIN s.tags t " +
                    "WHERE LOWER(t) = LOWER(:tag)")
    Page<SellerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
