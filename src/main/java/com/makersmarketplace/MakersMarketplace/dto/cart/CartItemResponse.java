package com.makersmarketplace.MakersMarketplace.dto.cart;

import com.makersmarketplace.MakersMarketplace.model.ProductStatus;

import java.math.BigDecimal;

/**
 * One cart line. unitPrice is the product's current price: the cart holds no
 * prices of its own, and the price is fixed only at checkout.
 */
public record CartItemResponse(
        Long productId,
        String productName,
        Long sellerId,
        String shopName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal,
        ProductStatus productStatus,
        Integer stockQuantity
) {}
