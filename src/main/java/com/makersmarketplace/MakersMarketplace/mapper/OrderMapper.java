package com.makersmarketplace.MakersMarketplace.mapper;

import com.makersmarketplace.MakersMarketplace.dto.order.*;
import com.makersmarketplace.MakersMarketplace.model.Order;
import com.makersmarketplace.MakersMarketplace.model.OrderItem;

/**
 * Builds order responses from the prices and quantities stored at checkout.
 */
public final class OrderMapper {

    private OrderMapper() {}

    public static OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                new OrderShopperResponse(order.getShopper().getId(), order.getShopper().getName()),
                new OrderSellerResponse(order.getSeller().getId(), order.getSeller().getShopName()),
                order.getItems().stream().map(OrderMapper::toItemResponse).toList(),
                order.getTotalAmount(),
                order.getPlacedAt(),
                order.getShippedAt()
        );
    }

    public static OrderSummaryResponse toSummary(Order order) {
        return new OrderSummaryResponse(
                order.getId(),
                order.getStatus(),
                order.getShopper().getId(),
                order.getSeller().getId(),
                order.getSeller().getShopName(),
                order.getItems().stream().mapToInt(OrderItem::getQuantity).sum(),
                order.getTotalAmount(),
                order.getPlacedAt()
        );
    }

    private static OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal()
        );
    }
}
