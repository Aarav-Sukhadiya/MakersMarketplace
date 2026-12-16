package com.makersmarketplace.MakersMarketplace.service;

import com.makersmarketplace.MakersMarketplace.dto.order.*;

import java.util.List;

public interface OrderService {

    /*
    Turns the shopper's cart lines from one seller into an order. Every line is
    checked before anything changes; on success stock is reduced and the purchased
    lines leave the cart, all in one transaction.
     */
    OrderResponse checkout(CheckoutRequest request);

    /* 404 if the order does not exist */
    OrderResponse getOrderById(Long orderId);

    /* A shopper's order history, newest first (404 if the shopper does not exist) */
    List<OrderSummaryResponse> getOrdersByShopperId(Long shopperId);

    /* Orders placed with a seller, newest first (404 if the seller does not exist) */
    List<OrderSummaryResponse> getOrdersBySellerId(Long sellerId);
}
