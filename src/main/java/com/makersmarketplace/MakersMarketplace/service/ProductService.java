package com.makersmarketplace.MakersMarketplace.service;

import com.makersmarketplace.MakersMarketplace.dto.product.*;
import com.makersmarketplace.MakersMarketplace.model.ProductCategory;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    /* The public catalogue: every PUBLISHED listing */
    List<ProductSummaryResponse> getPublishedProducts();

    /* 404 if the product does not exist */
    ProductResponse getProductById(Long id);

    /*
    Search PUBLISHED listings. Every filter is optional: text matches the name or
    description (case-insensitive), category is exact, prices are inclusive bounds.
     */
    List<ProductSummaryResponse> searchProducts(String query, ProductCategory category,
                                                BigDecimal minPrice, BigDecimal maxPrice);

    /* Every listing of a seller in any status (404 if the seller does not exist) */
    List<ProductSummaryResponse> getProductsBySellerId(Long sellerId);

    ProductResponse createProduct(CreateProductRequest request);

    ProductResponse replaceProduct(Long id, UpdateProductRequest request);

    ProductResponse updateProduct(Long id, PatchProductRequest request);
}
