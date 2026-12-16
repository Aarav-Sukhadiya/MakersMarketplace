package edu.sst.independentmakersmarketplace.mapper;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import static edu.sst.independentmakersmarketplace.mapper.MappingUtils.*;

/**
 * Converts between listing DTOs and the Product entity.
 * The owner is resolved from its ID by the service; this class maps the other
 * fields and flattens the owner into ownerId / ownerShopName for responses.
 */
public final class ProductMapper {

    private ProductMapper() {}

    public static Product toEntity(ProductCreateRequest request) {
        Product product = new Product();
        product.setName(trimToNull(request.name()));
        product.setDescription(trimToNull(request.description()));
        product.setTags(normalizeTags(request.tags()));
        return product;
    }

    /** PUT: every editable field is overwritten; tags may become empty. */
    public static void applyReplace(ProductReplaceRequest request, Product product) {
        product.setName(trimToNull(request.name()));
        product.setDescription(trimToNull(request.description()));
        product.setTags(normalizeTags(request.tags()));
    }

    /** PATCH: null means "leave unchanged". */
    public static void applyPatch(ProductPatchRequest request, Product product) {
        if (request.name() != null) {
            product.setName(requireNotBlank(request.name(), "name"));
        }
        if (request.description() != null) {
            product.setDescription(requireNotBlank(request.description(), "description"));
        }
        if (request.tags() != null) {
            product.setTags(normalizeTags(request.tags()));
        }
    }

    public static ProductResponse toResponse(Product product) {
        SellerProfile owner = product.getOwner();
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                tagList(product.getTags()),
                owner.getId(),
                owner.getShopName(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
