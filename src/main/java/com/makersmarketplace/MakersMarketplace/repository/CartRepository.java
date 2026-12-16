package com.makersmarketplace.MakersMarketplace.repository;

import com.makersmarketplace.MakersMarketplace.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /** Each shopper owns exactly one cart. */
    Optional<Cart> findByShopper_Id(Long shopperId);
}
