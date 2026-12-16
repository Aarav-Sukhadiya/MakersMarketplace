package edu.sst.independentmakersmarketplace.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Listing returned by every listing endpoint. The owner appears as its ID and
 * shop name only, never as a nested SellerProfile entity.
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        List<String> tags,
        Long ownerId,
        String ownerShopName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
