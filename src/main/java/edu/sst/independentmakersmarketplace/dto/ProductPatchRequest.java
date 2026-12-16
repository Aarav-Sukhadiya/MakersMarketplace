package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/listings/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted or sent as explicit null is left unchanged.
 *  - name and description cannot be blanked: "" → 400.
 *  - tags, when present, replaces the whole list; [] removes every tag.
 *  - ownerId, when present, must be an existing profile (404 otherwise).
 */
public record ProductPatchRequest(
        @Size(max = 150, message = "Name must not exceed 150 characters")
        String name,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags,

        Long ownerId
) {}
