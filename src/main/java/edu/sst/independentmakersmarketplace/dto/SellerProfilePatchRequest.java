package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/profiles/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted or sent as explicit null is left unchanged.
 *  - description is cleared by sending "".
 *  - shopName and email cannot be blanked: "" → 400.
 *  - tags, when present, replaces the whole list; [] removes every tag.
 */
public record SellerProfilePatchRequest(
        @Size(max = 100, message = "Shop name must not exceed 100 characters")
        String shopName,

        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags
) {}
