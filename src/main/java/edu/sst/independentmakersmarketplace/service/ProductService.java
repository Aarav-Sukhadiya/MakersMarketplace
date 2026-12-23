package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.mapper.ProductMapper;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static edu.sst.independentmakersmarketplace.mapper.MappingUtils.trimToNull;

/**
 * Business rules for listings: maps DTOs to entities, checks that the owner
 * profile exists (404) and applies the PUT / PATCH update rules.
 */
@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final SellerProfileRepository sellerProfileRepository;

    public ProductService(ProductRepository productRepository,
                          SellerProfileRepository sellerProfileRepository) {
        this.productRepository = productRepository;
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public ProductResponse create(ProductCreateRequest request) {
        SellerProfile owner = findOwner(request.ownerId());

        Product product = ProductMapper.toEntity(request);
        product.setOwner(owner);

        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(int page, int size) {
        return ProductMapper.toPageResponse(PageQueries.fetch(page, size, productRepository::findAll));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductMapper.toResponse(findProduct(id));
    }

    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = findProduct(id);
        SellerProfile owner = findOwner(request.ownerId());

        ProductMapper.applyReplace(request, product);
        product.setOwner(owner);
        product.setUpdatedAt(LocalDateTime.now());

        return ProductMapper.toResponse(productRepository.save(product));
    }

    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = findProduct(id);
        if (request.hasNoChanges()) {
            return ProductMapper.toResponse(product);
        }
        SellerProfile owner = request.getOwnerId() == null ? product.getOwner() : findOwner(request.getOwnerId());

        ProductMapper.applyPatch(request, product);
        product.setOwner(owner);
        product.setUpdatedAt(LocalDateTime.now());

        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchByTag(String tag, int page, int size) {
        String wanted = trimToNull(tag);
        if (wanted == null) {
            throw new InvalidRequestException("tag must not be blank");
        }
        return ProductMapper.toPageResponse(PageQueries.fetch(page, size,
                pageable -> productRepository.findDistinctByTag(wanted, pageable)));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findByOwnerId(Long ownerId, int page, int size) {
        // An unknown owner is a 404; a known owner without listings is an empty page.
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new SellerProfileNotFoundException(ownerId);
        }
        return ProductMapper.toPageResponse(PageQueries.fetch(page, size,
                pageable -> productRepository.findByOwner_Id(ownerId, pageable)));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private SellerProfile findOwner(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new SellerProfileNotFoundException(ownerId));
    }
}
