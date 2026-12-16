package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PUT /api/profiles/{id} (full replacement).
 *
 * shopName and email are required. description that is omitted or null is
 * cleared, and an omitted or null tags list removes every tag.
 * The ID and timestamps are taken from the path and the server, never the body.
 */
public record SellerProfileReplaceRequest(
        @NotBlank(message = "Shop name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
        String shopName,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags
) {}
