package edu.sst.independentmakersmarketplace.mapper;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import org.springframework.data.domain.Page;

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

    /** PUT: every editable field is overwritten; tags may become empty. */
    public static void applyReplace(SellerProfileReplaceRequest request, SellerProfile profile) {
        profile.setShopName(trimToNull(request.shopName()));
        profile.setEmail(normalizeEmail(request.email()));
        profile.setDescription(trimToNull(request.description()));
        profile.setTags(normalizeTags(request.tags()));
    }

    /** PATCH: null means "leave unchanged". */
    public static void applyPatch(SellerProfilePatchRequest request, SellerProfile profile) {
        if (request.getShopName() != null) {
            profile.setShopName(requireNotBlank(request.getShopName(), "shopName"));
        }
        if (request.getEmail() != null) {
            profile.setEmail(normalizeEmail(requireNotBlank(request.getEmail(), "email")));
        }
        if (request.getDescription() != null) {
            profile.setDescription(requireNotBlank(request.getDescription(), "description"));
        }
        if (request.getTags() != null) {
            profile.setTags(normalizeTags(request.getTags()));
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

    public static SellerProfilePageResponse toPageResponse(Page<SellerProfile> page) {
        return new SellerProfilePageResponse(
                page.getContent().stream().map(SellerProfileMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst() || page.getTotalPages() == 0,
                page.getNumber() >= page.getTotalPages() - 1
        );
    }
}
