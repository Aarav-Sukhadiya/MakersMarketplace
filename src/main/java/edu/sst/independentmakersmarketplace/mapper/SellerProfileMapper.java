package edu.sst.independentmakersmarketplace.mapper;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import static edu.sst.independentmakersmarketplace.mapper.MappingUtils.*;

/**
 * Converts between seller profile DTOs and the SellerProfile entity.
 */
public final class SellerProfileMapper {

    private SellerProfileMapper() {}

    public static SellerProfile toEntity(SellerProfileCreateRequest request) {
        SellerProfile profile = new SellerProfile();
        profile.setShopName(trimToNull(request.shopName()));
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(trimToNull(request.description()));
        profile.setTags(normalizeTags(request.tags()));
        return profile;
    }

    /** PUT: every editable field is overwritten; description and tags may become empty. */
    public static void applyReplace(SellerProfileReplaceRequest request, SellerProfile profile) {
        profile.setShopName(trimToNull(request.shopName()));
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(trimToNull(request.description()));
        profile.setTags(normalizeTags(request.tags()));
    }

    /** PATCH: null means "leave unchanged"; "" clears description. */
    public static void applyPatch(SellerProfilePatchRequest request, SellerProfile profile) {
        if (request.shopName() != null) {
            profile.setShopName(requireNotBlank(request.shopName(), "shopName"));
        }
        if (request.email() != null) {
            profile.setEmail(normalizeEmail(requireNotBlank(request.email(), "email")));
        }
        if (request.description() != null) {
            profile.setDescription(trimToNull(request.description()));
        }
        if (request.tags() != null) {
            profile.setTags(normalizeTags(request.tags()));
        }
    }

    public static SellerProfileResponse toResponse(SellerProfile profile) {
        return new SellerProfileResponse(
                profile.getId(),
                profile.getShopName(),
                profile.getEmail(),
                profile.getDescription(),
                tagList(profile.getTags()),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
