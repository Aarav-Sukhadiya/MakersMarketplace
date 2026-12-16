package com.makersmarketplace.MakersMarketplace.repository;

import com.makersmarketplace.MakersMarketplace.model.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SellerRepository extends JpaRepository<Seller, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // save, findById, findAll, existsById, findAllById ... need no implementation.

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.

    /** SELECT * FROM sellers ORDER BY id — stable ordering for list responses. */
    List<Seller> findAllByOrderByIdAsc();

    /** Duplicate check on create: is this email already used? */
    boolean existsByEmail(String email);

    /** Duplicate check on update: is this email used by a *different* seller? */
    boolean existsByEmailAndIdNot(String email, Long id);

    /** Shop names are unique regardless of case ("Clay Corner" = "clay corner"). */
    boolean existsByShopNameIgnoreCase(String shopName);

    boolean existsByShopNameIgnoreCaseAndIdNot(String shopName, Long id);
}
