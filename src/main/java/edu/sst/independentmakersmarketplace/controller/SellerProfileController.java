package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for seller profiles: binds input, delegates to SellerProfileService
 * and returns DTOs. Missing records (404) and duplicate emails (409) are signalled
 * by exceptions thrown from the service layer.
 */
@RestController
@RequestMapping("/api/profiles")
public class SellerProfileController {

    private final SellerProfileService sellerProfileService;

    public SellerProfileController(SellerProfileService sellerProfileService) {
        this.sellerProfileService = sellerProfileService;
    }

    @PostMapping
    public ResponseEntity<SellerProfileResponse> create(@Valid @RequestBody SellerProfileCreateRequest request) {
        SellerProfileResponse created = sellerProfileService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<SellerProfileResponse>> findAll() {
        return ResponseEntity.ok(sellerProfileService.findAll());
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(sellerProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> replace(@PathVariable Long id,
                                                         @Valid @RequestBody SellerProfileReplaceRequest request) {
        return ResponseEntity.ok(sellerProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> patch(@PathVariable Long id,
                                                       @Valid @RequestBody SellerProfilePatchRequest request) {
        return ResponseEntity.ok(sellerProfileService.patch(id, request));
    }

    // Query Parameter: /api/profiles/search?tag=ceramics
    @GetMapping("/search")
    public ResponseEntity<List<SellerProfileResponse>> searchByTag(@RequestParam String tag) {
        return ResponseEntity.ok(sellerProfileService.searchByTag(tag));
    }
}
