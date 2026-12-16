package com.makersmarketplace.MakersMarketplace.controller;

import com.makersmarketplace.MakersMarketplace.dto.product.*;
import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

/**
 * HTTP layer for product listings: binds input, delegates to ProductService and
 * returns DTOs. Shoppers see PUBLISHED listings only; a seller's own view
 * (/seller/{sellerId}) includes drafts and archived listings.
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductSummaryResponse>> getPublishedProducts() {
        return ResponseEntity.ok(productService.getPublishedProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // Query Parameters, all optional: /api/v1/products/search?q=mug&category=CERAMICS&minPrice=10&maxPrice=50
    @GetMapping("/search")
    public ResponseEntity<List<ProductSummaryResponse>> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(productService.searchProducts(q, category, minPrice, maxPrice));
    }

    // Every listing of one seller, in any status
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ProductSummaryResponse>> getProductsBySellerId(@PathVariable Long sellerId) {
        return ResponseEntity.ok(productService.getProductsBySellerId(sellerId));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = productService.createProduct(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> replaceProduct(@PathVariable Long id,
                                                          @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(productService.replaceProduct(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
                                                         @Valid @RequestBody PatchProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }
}
