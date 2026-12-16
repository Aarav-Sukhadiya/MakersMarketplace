package edu.sst.independentmakersmarketplace.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seller profile returned by every profile endpoint.
 * Listings are not nested here; they are available via
 * GET /api/listings/by-owner/{id}.
 */
public record SellerProfileResponse(
        Long id,
        String shopName,
        String email,
        String description,
        List<String> tags,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
