package com.makersmarketplace.MakersMarketplace.dto.order;

import jakarta.validation.constraints.NotNull;

/**
 * Request body for POST /api/v1/orders/checkout.
 *
 * One checkout buys from one seller: the cart lines of sellerId become the
 * order. sellerId may be omitted when every line in the cart is from the same
 * seller. Payment is simulated, so no payment details are sent.
 */
public record CheckoutRequest(
        @NotNull(message = "shopperId is required")
        Long shopperId,

        Long sellerId
) {}
