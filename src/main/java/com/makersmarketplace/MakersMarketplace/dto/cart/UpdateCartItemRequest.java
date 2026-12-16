package com.makersmarketplace.MakersMarketplace.dto.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request body for PUT /api/v1/shoppers/{shopperId}/cart/items/{productId}.
 * Sets the line's quantity. To remove a line, use DELETE instead of 0.
 */
public record UpdateCartItemRequest(
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be at least 1")
        Integer quantity
) {}
