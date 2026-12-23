package edu.sst.independentmakersmarketplace.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import edu.sst.independentmakersmarketplace.mapper.MappingUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/listings/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted is left unchanged; explicit null → 400.
 *  - name and description cannot be blanked: "" → 400.
 *  - tags, when present, replaces the whole list; [] removes every tag.
 *  - ownerId, when present, must be an existing profile (404 otherwise).
 */
public class ProductPatchRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private List<@NotBlank(message = "Tags must not be blank")
         @Size(max = 40, message = "A tag must not exceed 40 characters") String> tags;

    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    public String getName() {
        return name;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setName(String name) {
        this.name = MappingUtils.trim(name);
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDescription(String description) {
        this.description = MappingUtils.trim(description);
    }

    public List<String> getTags() {
        return tags;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = MappingUtils.trimAll(tags);
    }

    public Long getOwnerId() {
        return ownerId;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public boolean hasNoChanges() {
        return name == null && description == null && tags == null && ownerId == null;
    }
}
