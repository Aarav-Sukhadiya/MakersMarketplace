package com.makersmarketplace.MakersMarketplace.dto.order;

/**
 * Bounded summary of the seller who fulfils an order.
 */
public record OrderSellerResponse(
        Long id,
        String shopName
) {}
