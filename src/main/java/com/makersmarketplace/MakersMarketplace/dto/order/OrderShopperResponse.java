package com.makersmarketplace.MakersMarketplace.dto.order;

/**
 * Bounded summary of the shopper who placed an order.
 */
public record OrderShopperResponse(
        Long id,
        String name
) {}
