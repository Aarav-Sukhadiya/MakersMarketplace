package com.makersmarketplace.MakersMarketplace.controller;

import com.makersmarketplace.MakersMarketplace.dto.order.*;
import com.makersmarketplace.MakersMarketplace.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for orders: checkout, a single order, a shopper's order history
 * and a seller's orders.
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
        OrderResponse created = orderService.checkout(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/orders/{orderId}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    // Order history of one shopper, newest first
    @GetMapping("/shopper/{shopperId}")
    public ResponseEntity<List<OrderSummaryResponse>> getOrdersByShopperId(@PathVariable Long shopperId) {
        return ResponseEntity.ok(orderService.getOrdersByShopperId(shopperId));
    }

    // Orders placed with one seller, newest first
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<OrderSummaryResponse>> getOrdersBySellerId(@PathVariable Long sellerId) {
        return ResponseEntity.ok(orderService.getOrdersBySellerId(sellerId));
    }
}
