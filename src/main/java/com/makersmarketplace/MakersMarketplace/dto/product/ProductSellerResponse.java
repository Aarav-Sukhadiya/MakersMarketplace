package com.makersmarketplace.MakersMarketplace.dto.product;

/**
 * Bounded summary of the seller who owns a listing.
 */
public record ProductSellerResponse(
        Long id,
        String shopName
) {}
