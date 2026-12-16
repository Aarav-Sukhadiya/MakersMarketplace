package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for product listings: binds input, delegates to ProductService and
 * returns DTOs. A missing listing or owner (404) is signalled by exceptions
 * thrown from the service layer.
 */
@RestController
@RequestMapping("/api/listings")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> replace(@PathVariable Long id,
                                                   @Valid @RequestBody ProductReplaceRequest request) {
        return ResponseEntity.ok(productService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductResponse> patch(@PathVariable Long id,
                                                 @Valid @RequestBody ProductPatchRequest request) {
        return ResponseEntity.ok(productService.patch(id, request));
    }

    // Query Parameter: /api/listings/search?tag=drinkware
    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(productService.searchByTag(tag));
    }

    // Every listing owned by one seller profile
    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<ProductResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(productService.findByOwnerId(ownerId));
    }
}
