package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for POST /api/listings.
 * The owner is referenced by the ID of an existing seller profile.
 */
public record ProductCreateRequest(
        @NotBlank(message = "Name is required and must not be blank")
        @Size(max = 150, message = "Name must not exceed 150 characters")
        String name,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        // Category tags, e.g. ["drinkware"]. Stored lower-cased; duplicates are dropped.
        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags,

        @NotNull(message = "ownerId is required")
        Long ownerId
) {}
