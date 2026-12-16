package com.makersmarketplace.MakersMarketplace.dto.product;

import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Request body for PATCH /api/v1/products/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted or sent as null is left unchanged.
 *  - photoUrl is cleared by sending "".
 *  - name and description cannot be blanked: "" → 400.
 *  - Send {"status": "ARCHIVED"} to archive a listing; its order history is kept.
 */
public record PatchProductRequest(
        @Size(max = 150, message = "Name must not exceed 150 characters")
        String name,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        ProductCategory category,

        @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
        @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 digits and 2 decimals")
        BigDecimal price,

        @PositiveOrZero(message = "Stock quantity cannot be negative")
        Integer stockQuantity,

        @Size(max = 500, message = "Photo URL must not exceed 500 characters")
        String photoUrl,

        ProductStatus status
) {}
