package com.makersmarketplace.MakersMarketplace.repository;

import com.makersmarketplace.MakersMarketplace.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /** A shopper's order history, newest first. */
    List<Order> findByShopper_IdOrderByPlacedAtDescIdDesc(Long shopperId);

    /** Orders a seller has to fulfil, newest first. */
    List<Order> findBySeller_IdOrderByPlacedAtDescIdDesc(Long sellerId);
}
