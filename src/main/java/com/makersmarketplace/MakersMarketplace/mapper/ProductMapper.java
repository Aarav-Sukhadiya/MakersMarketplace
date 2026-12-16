package com.makersmarketplace.MakersMarketplace.mapper;

import com.makersmarketplace.MakersMarketplace.dto.product.*;
import com.makersmarketplace.MakersMarketplace.model.Product;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;
import com.makersmarketplace.MakersMarketplace.model.Seller;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.*;

/**
 * Converts between product DTOs and the Product entity.
 * The seller is resolved from its ID by the service; this class maps scalar
 * fields and flattens the seller into a bounded summary for responses.
 */
public final class ProductMapper {

    private ProductMapper() {}

    public static Product toEntity(CreateProductRequest request) {
        Product product = new Product();
        product.setName(trimToNull(request.name()));
        product.setDescription(trimToNull(request.description()));
        product.setCategory(request.category());
        product.setPrice(toMoney(request.price()));
        product.setStockQuantity(request.stockQuantity());
        product.setPhotoUrl(trimToNull(request.photoUrl()));
        product.setStatus(request.status() == null ? ProductStatus.DRAFT : request.status());
        return product;
    }

    /** PUT: every editable field is overwritten. */
    public static void applyFullUpdate(UpdateProductRequest request, Product product) {
        product.setName(trimToNull(request.name()));
        product.setDescription(trimToNull(request.description()));
        product.setCategory(request.category());
        product.setPrice(toMoney(request.price()));
        product.setStockQuantity(request.stockQuantity());
        product.setPhotoUrl(trimToNull(request.photoUrl()));
        product.setStatus(request.status());
    }

    /** PATCH: null means "leave unchanged"; "" clears photoUrl. */
    public static void applyPatch(PatchProductRequest request, Product product) {
        if (request.name() != null) {
            product.setName(requireNotBlank(request.name(), "name"));
        }
        if (request.description() != null) {
            product.setDescription(requireNotBlank(request.description(), "description"));
        }
        if (request.category() != null) {
            product.setCategory(request.category());
        }
        if (request.price() != null) {
            product.setPrice(toMoney(request.price()));
        }
        if (request.stockQuantity() != null) {
            product.setStockQuantity(request.stockQuantity());
        }
        if (request.photoUrl() != null) {
            product.setPhotoUrl(trimToNull(request.photoUrl()));
        }
        if (request.status() != null) {
            product.setStatus(request.status());
        }
    }

    public static ProductResponse toResponse(Product product) {
        Seller seller = product.getSeller();
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getPhotoUrl(),
                product.getStatus(),
                new ProductSellerResponse(seller.getId(), seller.getShopName()),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public static ProductSummaryResponse toSummary(Product product) {
        Seller seller = product.getSeller();
        return new ProductSummaryResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getPhotoUrl(),
                product.getStatus(),
                seller.getId(),
                seller.getShopName()
        );
    }
}
