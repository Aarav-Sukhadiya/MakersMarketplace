package edu.sst.independentmakersmarketplace.mapper;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import org.springframework.data.domain.Page;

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
        if (request.getName() != null) {
            product.setName(requireNotBlank(request.getName(), "name"));
        }
        if (request.getDescription() != null) {
            product.setDescription(requireNotBlank(request.getDescription(), "description"));
        }
        if (request.getTags() != null) {
            product.setTags(normalizeTags(request.getTags()));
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

    public static ProductPageResponse toPageResponse(Page<Product> page) {
        return new ProductPageResponse(
                page.getContent().stream().map(ProductMapper::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst() || page.getTotalPages() == 0,
                page.getNumber() >= page.getTotalPages() - 1
        );
    }
}
