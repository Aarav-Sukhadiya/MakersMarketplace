package com.makersmarketplace.MakersMarketplace.dto.shopper;

import java.time.LocalDateTime;

/**
 * Full shopper profile returned by GET /{id}, POST, PUT and PATCH.
 * The cart and order history have their own endpoints.
 */
public record ShopperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String shippingAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
