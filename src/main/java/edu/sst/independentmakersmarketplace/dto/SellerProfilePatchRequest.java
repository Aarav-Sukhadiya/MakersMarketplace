package edu.sst.independentmakersmarketplace.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import edu.sst.independentmakersmarketplace.mapper.MappingUtils;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/profiles/{id} (partial update).
 *
 * Null handling:
 *  - A field that is omitted is left unchanged; explicit null → 400.
 *  - shopName, email and description cannot be blanked: "" → 400.
 *  - tags, when present, replaces the whole list; [] removes every tag.
 */
public class SellerProfilePatchRequest {

    @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
    private String shopName;

    @Email(message = "Email must be a valid email address")
    @Size(min = 1, max = 254, message = "Email must be between 1 and 254 characters")
    private String email;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private List<@NotBlank(message = "Tags must not be blank")
         @Size(max = 40, message = "A tag must not exceed 40 characters") String> tags;

    public String getShopName() {
        return shopName;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setShopName(String shopName) {
        this.shopName = MappingUtils.trim(shopName);
    }

    public String getEmail() {
        return email;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = MappingUtils.trim(email);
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

    public boolean hasNoChanges() {
        return shopName == null && email == null && description == null && tags == null;
    }
}
