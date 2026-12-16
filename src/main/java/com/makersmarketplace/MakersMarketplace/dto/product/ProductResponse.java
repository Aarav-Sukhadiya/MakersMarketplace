package com.makersmarketplace.MakersMarketplace.dto.product;

import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Full listing returned by GET /{id}, POST, PUT and PATCH.
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        ProductCategory category,
        BigDecimal price,
        Integer stockQuantity,
        String photoUrl,
        ProductStatus status,
        ProductSellerResponse seller,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
