package com.makersmarketplace.MakersMarketplace.dto.product;

import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;

import java.math.BigDecimal;

/**
 * Compact listing used in the catalogue, search and products-by-seller results.
 */
public record ProductSummaryResponse(
        Long id,
        String name,
        ProductCategory category,
        BigDecimal price,
        Integer stockQuantity,
        String photoUrl,
        ProductStatus status,
        Long sellerId,
        String shopName
) {}
