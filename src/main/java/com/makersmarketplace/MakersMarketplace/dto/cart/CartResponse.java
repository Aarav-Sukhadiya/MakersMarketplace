package com.makersmarketplace.MakersMarketplace.dto.cart;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A shopper's cart with totals calculated from current server-side prices.
 */
public record CartResponse(
        Long id,
        Long shopperId,
        List<CartItemResponse> items,
        int itemCount,
        BigDecimal subtotal,
        LocalDateTime updatedAt
) {}
