package com.makersmarketplace.MakersMarketplace.controller;

import com.makersmarketplace.MakersMarketplace.dto.seller.*;
import com.makersmarketplace.MakersMarketplace.service.SellerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for sellers: binds input, delegates to SellerService and
 * returns DTOs. Missing resources (404) and duplicates (409) are signalled by
 * exceptions thrown from the service layer.
 */
@RestController
@RequestMapping("/api/v1/sellers")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @GetMapping
    public ResponseEntity<List<SellerSummaryResponse>> getAllSellers() {
        return ResponseEntity.ok(sellerService.getAllSellers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SellerResponse> getSellerById(@PathVariable Long id) {
        return ResponseEntity.ok(sellerService.getSellerById(id));
    }

    @PostMapping
    public ResponseEntity<SellerResponse> createSeller(@Valid @RequestBody CreateSellerRequest request) {
        SellerResponse created = sellerService.createSeller(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerResponse> replaceSeller(@PathVariable Long id,
                                                        @Valid @RequestBody UpdateSellerRequest request) {
        return ResponseEntity.ok(sellerService.replaceSeller(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerResponse> updateSeller(@PathVariable Long id,
                                                       @Valid @RequestBody PatchSellerRequest request) {
        return ResponseEntity.ok(sellerService.updateSeller(id, request));
    }
}
