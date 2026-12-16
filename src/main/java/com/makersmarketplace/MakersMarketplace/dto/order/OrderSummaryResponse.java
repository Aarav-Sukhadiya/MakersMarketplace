package com.makersmarketplace.MakersMarketplace.dto.order;

import com.makersmarketplace.MakersMarketplace.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Compact order entry used in shopper order history and seller order lists.
 */
public record OrderSummaryResponse(
        Long id,
        OrderStatus status,
        Long shopperId,
        Long sellerId,
        String shopName,
        int itemCount,
        BigDecimal totalAmount,
        LocalDateTime placedAt
) {}
