package com.makersmarketplace.MakersMarketplace.dto.cart;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request body for POST /api/v1/shoppers/{shopperId}/cart/items.
 * If the product is already in the cart, the quantity is added to the existing line.
 */
public record AddCartItemRequest(
        @NotNull(message = "productId is required")
        Long productId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be at least 1")
        Integer quantity
) {}
