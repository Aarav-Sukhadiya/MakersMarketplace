package com.makersmarketplace.MakersMarketplace.dto.seller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for PUT /api/v1/sellers/{id} (full replacement).
 *
 * shopName, name and email are required. Optional fields (phoneNumber, bio,
 * city) that are omitted or null are cleared.
 */
public record UpdateSellerRequest(
        @NotBlank(message = "Shop name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
        String shopName,

        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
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
