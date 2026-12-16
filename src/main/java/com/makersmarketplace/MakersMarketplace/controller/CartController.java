package com.makersmarketplace.MakersMarketplace.controller;

import com.makersmarketplace.MakersMarketplace.dto.cart.*;
import com.makersmarketplace.MakersMarketplace.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * HTTP layer for a shopper's cart. Every endpoint returns the whole cart, with
 * totals calculated from current server-side prices.
 */
@RestController
@RequestMapping("/api/v1/shoppers/{shopperId}/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@PathVariable Long shopperId) {
        return ResponseEntity.ok(cartService.getCart(shopperId));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@PathVariable Long shopperId,
                                                @Valid @RequestBody AddCartItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(shopperId, request));
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateItem(@PathVariable Long shopperId,
                                                   @PathVariable Long productId,
                                                   @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(cartService.updateItem(shopperId, productId, request));
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(@PathVariable Long shopperId,
                                                   @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeItem(shopperId, productId));
    }
}
