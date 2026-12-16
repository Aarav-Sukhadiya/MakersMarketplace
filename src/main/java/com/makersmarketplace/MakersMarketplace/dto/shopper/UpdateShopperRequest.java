package com.makersmarketplace.MakersMarketplace.dto.shopper;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for PUT /api/v1/shoppers/{id} (full replacement).
 *
 * name and email are required. phoneNumber and shippingAddress that are
 * omitted or null are cleared.
 */
public record UpdateShopperRequest(
        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 500, message = "Shipping address must not exceed 500 characters")
        String shippingAddress
) {}
