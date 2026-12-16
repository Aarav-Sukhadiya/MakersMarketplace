package com.makersmarketplace.MakersMarketplace.controller;

import com.makersmarketplace.MakersMarketplace.dto.shopper.*;
import com.makersmarketplace.MakersMarketplace.service.ShopperService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for shoppers: binds input, delegates to ShopperService and
 * returns DTOs. The shopper's cart lives at /api/v1/shoppers/{id}/cart (CartController).
 */
@RestController
@RequestMapping("/api/v1/shoppers")
public class ShopperController {

    private final ShopperService shopperService;

    public ShopperController(ShopperService shopperService) {
        this.shopperService = shopperService;
    }

    @GetMapping
    public ResponseEntity<List<ShopperSummaryResponse>> getAllShoppers() {
        return ResponseEntity.ok(shopperService.getAllShoppers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShopperResponse> getShopperById(@PathVariable Long id) {
        return ResponseEntity.ok(shopperService.getShopperById(id));
    }

    @PostMapping
    public ResponseEntity<ShopperResponse> createShopper(@Valid @RequestBody CreateShopperRequest request) {
        ShopperResponse created = shopperService.createShopper(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShopperResponse> replaceShopper(@PathVariable Long id,
                                                          @Valid @RequestBody UpdateShopperRequest request) {
        return ResponseEntity.ok(shopperService.replaceShopper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ShopperResponse> updateShopper(@PathVariable Long id,
                                                         @Valid @RequestBody PatchShopperRequest request) {
        return ResponseEntity.ok(shopperService.updateShopper(id, request));
    }
}
