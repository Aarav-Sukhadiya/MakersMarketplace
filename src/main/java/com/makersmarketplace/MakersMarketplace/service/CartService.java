package com.makersmarketplace.MakersMarketplace.service;

import com.makersmarketplace.MakersMarketplace.dto.cart.*;

public interface CartService {

    /* The shopper's cart with current prices (404 if the shopper does not exist) */
    CartResponse getCart(Long shopperId);

    /* Adds a PUBLISHED product, or increases the quantity of an existing line. Does not reserve stock. */
    CartResponse addItem(Long shopperId, AddCartItemRequest request);

    /* Sets the quantity of a line already in the cart */
    CartResponse updateItem(Long shopperId, Long productId, UpdateCartItemRequest request);

    /* Removes a line from the cart */
    CartResponse removeItem(Long shopperId, Long productId);
}
