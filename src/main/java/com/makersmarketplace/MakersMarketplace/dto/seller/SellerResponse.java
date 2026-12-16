package com.makersmarketplace.MakersMarketplace.dto.seller;

import java.time.LocalDateTime;

/**
 * Full seller profile returned by GET /{id}, POST, PUT and PATCH.
 * Listings are available via GET /api/v1/products/seller/{id} rather than nested here.
 */
public record SellerResponse(
        Long id,
        String shopName,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
