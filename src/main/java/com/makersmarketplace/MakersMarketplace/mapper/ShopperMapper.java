package com.makersmarketplace.MakersMarketplace.mapper;

import com.makersmarketplace.MakersMarketplace.dto.shopper.*;
import com.makersmarketplace.MakersMarketplace.model.Shopper;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.*;

/**
 * Converts between shopper DTOs and the Shopper entity.
 */
public final class ShopperMapper {

    private ShopperMapper() {}

    public static Shopper toEntity(CreateShopperRequest request) {
        Shopper shopper = new Shopper();
        shopper.setName(trimToNull(request.name()));
        shopper.setEmail(normalizeEmail(request.email()));
        shopper.setPhoneNumber(trimToNull(request.phoneNumber()));
        shopper.setShippingAddress(trimToNull(request.shippingAddress()));
        return shopper;
    }

    /** PUT: every editable field is overwritten; optional fields may become null. */
    public static void applyFullUpdate(UpdateShopperRequest request, Shopper shopper) {
        shopper.setName(trimToNull(request.name()));
        shopper.setEmail(normalizeEmail(request.email()));
        shopper.setPhoneNumber(trimToNull(request.phoneNumber()));
        shopper.setShippingAddress(trimToNull(request.shippingAddress()));
    }

    /** PATCH: null means "leave unchanged"; "" clears optional text fields. */
    public static void applyPatch(PatchShopperRequest request, Shopper shopper) {
        if (request.name() != null) {
            shopper.setName(requireNotBlank(request.name(), "name"));
        }
        if (request.email() != null) {
            shopper.setEmail(normalizeEmail(requireNotBlank(request.email(), "email")));
        }
        if (request.phoneNumber() != null) {
            shopper.setPhoneNumber(trimToNull(request.phoneNumber()));
        }
        if (request.shippingAddress() != null) {
            shopper.setShippingAddress(trimToNull(request.shippingAddress()));
        }
    }

    public static ShopperResponse toResponse(Shopper shopper) {
        return new ShopperResponse(
                shopper.getId(),
                shopper.getName(),
                shopper.getEmail(),
                shopper.getPhoneNumber(),
                shopper.getShippingAddress(),
                shopper.getCreatedAt(),
                shopper.getUpdatedAt()
        );
    }

    public static ShopperSummaryResponse toSummary(Shopper shopper) {
        return new ShopperSummaryResponse(
                shopper.getId(),
                shopper.getName(),
                shopper.getEmail()
        );
    }
}
