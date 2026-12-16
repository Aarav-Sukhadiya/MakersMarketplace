package com.makersmarketplace.MakersMarketplace.mapper;

import com.makersmarketplace.MakersMarketplace.dto.cart.CartItemResponse;
import com.makersmarketplace.MakersMarketplace.dto.cart.CartResponse;
import com.makersmarketplace.MakersMarketplace.model.Cart;
import com.makersmarketplace.MakersMarketplace.model.CartItem;
import com.makersmarketplace.MakersMarketplace.model.Product;

import java.math.BigDecimal;
import java.util.List;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.lineTotal;

/**
 * Builds cart responses. Prices and totals always come from the products'
 * current server-side prices, never from the client.
 */
public final class CartMapper {

    private CartMapper() {}

    public static CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(CartMapper::toItemResponse)
                .toList();
        BigDecimal subtotal = items.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int itemCount = items.stream().mapToInt(CartItemResponse::quantity).sum();

        return new CartResponse(
                cart.getId(),
                cart.getShopper().getId(),
                items,
                itemCount,
                subtotal,
                cart.getUpdatedAt()
        );
    }

    private static CartItemResponse toItemResponse(CartItem item) {
        Product product = item.getProduct();
        return new CartItemResponse(
                product.getId(),
                product.getName(),
                product.getSeller().getId(),
                product.getSeller().getShopName(),
                product.getPrice(),
                item.getQuantity(),
                lineTotal(product.getPrice(), item.getQuantity()),
                product.getStatus(),
                product.getStockQuantity()
        );
    }
}
