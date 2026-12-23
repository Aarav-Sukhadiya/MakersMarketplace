package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.mapper.MappingUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PUT /api/listings/{id} (full replacement).
 *
 * Every field is required, with the same rules as create. [] removes every tag.
 * ownerId may move the listing to another existing profile.
 */
public record ProductReplaceRequest(
        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
        String description,

        @NotNull(message = "Tags are required; send [] for none")
        @Size(max = 10, message = "At most 10 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 40, message = "A tag must not exceed 40 characters") String> tags,

        @NotNull(message = "ownerId is required")
        @Positive(message = "ownerId must be a positive integer")
        Long ownerId
) {

    public ProductReplaceRequest {
        name = MappingUtils.trim(name);
        description = MappingUtils.trim(description);
        tags = MappingUtils.trimAll(tags);
    }
}
