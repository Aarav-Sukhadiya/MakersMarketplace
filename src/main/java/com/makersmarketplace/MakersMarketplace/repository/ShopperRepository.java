package com.makersmarketplace.MakersMarketplace.repository;

import com.makersmarketplace.MakersMarketplace.model.Shopper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShopperRepository extends JpaRepository<Shopper, Long> {

    /** SELECT * FROM shoppers ORDER BY id — stable ordering for list responses. */
    List<Shopper> findAllByOrderByIdAsc();

    /** Duplicate check on create: is this email already used? */
    boolean existsByEmail(String email);

    /** Duplicate check on update: is this email used by a *different* shopper? */
    boolean existsByEmailAndIdNot(String email, Long id);
}
