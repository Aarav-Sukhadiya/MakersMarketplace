package com.makersmarketplace.MakersMarketplace.dto.product;

import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Request body for POST /api/v1/products.
 * The seller is referenced by ID. status is optional and defaults to DRAFT,
 * so a listing is only visible to shoppers once it is PUBLISHED.
 */
public record CreateProductRequest(
        @NotBlank(message = "Name is required and must not be blank")
        @Size(max = 150, message = "Name must not exceed 150 characters")
        String name,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @NotNull(message = "Category is required")
        ProductCategory category,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
        @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 digits and 2 decimals")
        BigDecimal price,

        @NotNull(message = "Stock quantity is required")
        @PositiveOrZero(message = "Stock quantity cannot be negative")
        Integer stockQuantity,

        @Size(max = 500, message = "Photo URL must not exceed 500 characters")
        String photoUrl,

        ProductStatus status,

        @NotNull(message = "sellerId is required")
        Long sellerId
) {}
