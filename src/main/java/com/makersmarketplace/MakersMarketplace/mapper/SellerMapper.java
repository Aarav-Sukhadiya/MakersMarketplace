package com.makersmarketplace.MakersMarketplace.mapper;

import com.makersmarketplace.MakersMarketplace.dto.seller.*;
import com.makersmarketplace.MakersMarketplace.model.Seller;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.*;

/**
 * Converts between seller DTOs and the Seller entity.
 */
public final class SellerMapper {

    private SellerMapper() {}

    public static Seller toEntity(CreateSellerRequest request) {
        Seller seller = new Seller();
        seller.setShopName(trimToNull(request.shopName()));
        seller.setName(trimToNull(request.name()));
        seller.setEmail(normalizeEmail(request.email()));
        seller.setPhoneNumber(trimToNull(request.phoneNumber()));
        seller.setBio(trimToNull(request.bio()));
        seller.setCity(trimToNull(request.city()));
        return seller;
    }

    /** PUT: every editable field is overwritten; optional fields may become null. */
    public static void applyFullUpdate(UpdateSellerRequest request, Seller seller) {
        seller.setShopName(trimToNull(request.shopName()));
        seller.setName(trimToNull(request.name()));
        seller.setEmail(normalizeEmail(request.email()));
        seller.setPhoneNumber(trimToNull(request.phoneNumber()));
        seller.setBio(trimToNull(request.bio()));
        seller.setCity(trimToNull(request.city()));
    }

    /** PATCH: null means "leave unchanged"; "" clears optional text fields. */
    public static void applyPatch(PatchSellerRequest request, Seller seller) {
        if (request.shopName() != null) {
            seller.setShopName(requireNotBlank(request.shopName(), "shopName"));
        }
        if (request.name() != null) {
            seller.setName(requireNotBlank(request.name(), "name"));
        }
        if (request.email() != null) {
            seller.setEmail(normalizeEmail(requireNotBlank(request.email(), "email")));
        }
        if (request.phoneNumber() != null) {
            seller.setPhoneNumber(trimToNull(request.phoneNumber()));
        }
        if (request.bio() != null) {
            seller.setBio(trimToNull(request.bio()));
        }
        if (request.city() != null) {
            seller.setCity(trimToNull(request.city()));
        }
    }

    public static SellerResponse toResponse(Seller seller) {
        return new SellerResponse(
                seller.getId(),
                seller.getShopName(),
                seller.getName(),
                seller.getEmail(),
                seller.getPhoneNumber(),
                seller.getBio(),
                seller.getCity(),
                seller.getCreatedAt(),
                seller.getUpdatedAt()
        );
    }

    public static SellerSummaryResponse toSummary(Seller seller) {
        return new SellerSummaryResponse(
                seller.getId(),
                seller.getShopName(),
                seller.getName(),
                seller.getCity()
        );
    }
}
