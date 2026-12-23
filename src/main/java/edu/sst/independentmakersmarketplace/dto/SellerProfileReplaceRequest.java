package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.mapper.MappingUtils;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PUT /api/profiles/{id} (full replacement).
 *
 * Every field is required, with the same rules as create. [] removes every tag.
 * The ID and timestamps are taken from the path and the server, never the body.
 */
public record SellerProfileReplaceRequest(
        @NotBlank(message = "Shop name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
        String shopName,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 254, message = "Email must not exceed 254 characters")
        String email,

        @NotBlank(message = "Description is required and must not be blank")
        @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
        String description,

        @NotNull(message = "Tags are required; send [] for none")
        @Size(max = 10, message = "At most 10 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank")
             @Size(max = 40, message = "A tag must not exceed 40 characters") String> tags
) {

    public SellerProfileReplaceRequest {
        shopName = MappingUtils.trim(shopName);
        email = MappingUtils.trim(email);
        description = MappingUtils.trim(description);
        tags = MappingUtils.trimAll(tags);
    }
}
