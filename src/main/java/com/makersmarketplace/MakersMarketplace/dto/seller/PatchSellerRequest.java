package com.makersmarketplace.MakersMarketplace.dto.seller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Request body for PATCH /api/v1/sellers/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted or sent as null is left unchanged.
 *  - Optional text fields (phoneNumber, bio, city) are cleared by sending "".
 *  - Required fields (shopName, name, email) cannot be blanked: "" → 400.
 */
public record PatchSellerRequest(
        @Size(max = 100, message = "Shop name must not exceed 100 characters")
        String shopName,

        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city
) {}
