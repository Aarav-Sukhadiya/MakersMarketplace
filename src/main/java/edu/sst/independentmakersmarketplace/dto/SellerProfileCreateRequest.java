package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for POST /api/profiles.
 * The ID and the createdAt/updatedAt timestamps are server-controlled and are
 * therefore not part of this contract.
 */
public record SellerProfileCreateRequest(
        @NotBlank(message = "Shop name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
        String shopName,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        // Maker categories, e.g. ["ceramics"]. Stored lower-cased; duplicates are dropped.
        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags
) {}
