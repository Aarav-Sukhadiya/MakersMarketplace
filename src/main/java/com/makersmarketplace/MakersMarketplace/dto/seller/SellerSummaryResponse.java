package com.makersmarketplace.MakersMarketplace.dto.seller;

/**
 * Compact seller entry used in list results.
 */
public record SellerSummaryResponse(
        Long id,
        String shopName,
        String name,
        String city
) {}
