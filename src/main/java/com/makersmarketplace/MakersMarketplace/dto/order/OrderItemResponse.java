package com.makersmarketplace.MakersMarketplace.dto.order;

import java.math.BigDecimal;

/**
 * One purchased line, with the name and unit price as they were at checkout.
 */
public record OrderItemResponse(
        Long productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal
) {}
