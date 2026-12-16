package com.makersmarketplace.MakersMarketplace.dto.shopper;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Request body for PATCH /api/v1/shoppers/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted or sent as null is left unchanged.
 *  - phoneNumber and shippingAddress are cleared by sending "".
 *  - name and email cannot be blanked: "" → 400.
 */
public record PatchShopperRequest(
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 500, message = "Shipping address must not exceed 500 characters")
        String shippingAddress
) {}
