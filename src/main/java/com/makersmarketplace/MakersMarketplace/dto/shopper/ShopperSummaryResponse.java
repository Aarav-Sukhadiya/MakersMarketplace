package com.makersmarketplace.MakersMarketplace.dto.shopper;

/**
 * Compact shopper entry used in list results.
 */
public record ShopperSummaryResponse(
        Long id,
        String name,
        String email
) {}
