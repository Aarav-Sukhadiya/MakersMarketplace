package com.makersmarketplace.MakersMarketplace.service.impl;

import com.makersmarketplace.MakersMarketplace.dto.product.*;
import com.makersmarketplace.MakersMarketplace.exception.BadRequestException;
import com.makersmarketplace.MakersMarketplace.exception.ResourceNotFoundException;
import com.makersmarketplace.MakersMarketplace.mapper.ProductMapper;
import com.makersmarketplace.MakersMarketplace.model.Product;
import com.makersmarketplace.MakersMarketplace.model.ProductCategory;
import com.makersmarketplace.MakersMarketplace.model.ProductStatus;
import com.makersmarketplace.MakersMarketplace.model.Seller;
import com.makersmarketplace.MakersMarketplace.repository.ProductRepository;
import com.makersmarketplace.MakersMarketplace.repository.SellerRepository;
import com.makersmarketplace.MakersMarketplace.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.trimToNull;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;

    public ProductServiceImpl(ProductRepository productRepository, SellerRepository sellerRepository) {
        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> getPublishedProducts() {
        return productRepository.findByStatusOrderByIdAsc(ProductStatus.PUBLISHED).stream()
                .map(ProductMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return ProductMapper.toResponse(findProduct(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> searchProducts(String query, ProductCategory category,
                                                       BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice != null && minPrice.signum() < 0) {
            throw new BadRequestException("minPrice cannot be negative");
        }
        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new BadRequestException("maxPrice cannot be negative");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("minPrice cannot be greater than maxPrice");
        }

        // An empty text filter matches every name (see ProductRepository.search).
        String text = trimToNull(query) == null ? "" : query.trim();
        return productRepository.search(ProductStatus.PUBLISHED, text, category, minPrice, maxPrice).stream()
                .map(ProductMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSummaryResponse> getProductsBySellerId(Long sellerId) {
        if (!sellerRepository.existsById(sellerId)) {
            throw new ResourceNotFoundException("Seller", sellerId);
        }
        return productRepository.findBySeller_IdOrderByIdAsc(sellerId).stream()
                .map(ProductMapper::toSummary)
                .toList();
    }

    @Override
    public ProductResponse createProduct(CreateProductRequest request) {
        Seller seller = sellerRepository.findById(request.sellerId())
                .orElseThrow(() -> new ResourceNotFoundException("Seller", request.sellerId()));

        Product product = ProductMapper.toEntity(request);
        product.setSeller(seller);

        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse replaceProduct(Long id, UpdateProductRequest request) {
        Product product = findProduct(id);

        ProductMapper.applyFullUpdate(request, product);
        product.setUpdatedAt(LocalDateTime.now());

        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse updateProduct(Long id, PatchProductRequest request) {
        Product product = findProduct(id);

        ProductMapper.applyPatch(request, product);
        product.setUpdatedAt(LocalDateTime.now());

        return ProductMapper.toResponse(productRepository.save(product));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
}
