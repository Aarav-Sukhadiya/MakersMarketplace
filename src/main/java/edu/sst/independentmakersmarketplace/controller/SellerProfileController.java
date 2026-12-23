package edu.sst.independentmakersmarketplace.controller;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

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

    @InitBinder
    void trimParameters(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(false));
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
    public ResponseEntity<SellerProfilePageResponse> findAll(
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "page must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must be at most 100") int size) {
        return ResponseEntity.ok(sellerProfileService.findAll(page, size));
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> findById(
            @PathVariable @Positive(message = "id must be a positive integer") Long id) {
        return ResponseEntity.ok(sellerProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> replace(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody SellerProfileReplaceRequest request) {
        return ResponseEntity.ok(sellerProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SellerProfileResponse> patch(
            @PathVariable @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody SellerProfilePatchRequest request) {
        return ResponseEntity.ok(sellerProfileService.patch(id, request));
    }

    // Query Parameter: /api/profiles/search?tag=ceramics
    @GetMapping("/search")
    public ResponseEntity<SellerProfilePageResponse> searchByTag(
            @RequestParam @NotBlank(message = "tag must not be blank")
            @Size(max = 40, message = "tag must not exceed 40 characters") String tag,
            @RequestParam(defaultValue = "0") @PositiveOrZero(message = "page must be 0 or greater") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must be at most 100") int size) {
        return ResponseEntity.ok(sellerProfileService.searchByTag(tag, page, size));
    }
}
