package com.makersmarketplace.MakersMarketplace.dto.order;

import com.makersmarketplace.MakersMarketplace.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Full order returned by GET /{orderId} and by checkout.
 */
public record OrderResponse(
        Long id,
        OrderStatus status,
        OrderShopperResponse shopper,
        OrderSellerResponse seller,
        List<OrderItemResponse> items,
        BigDecimal totalAmount,
        LocalDateTime placedAt,
        LocalDateTime shippedAt
) {}
