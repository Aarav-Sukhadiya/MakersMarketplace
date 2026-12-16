package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.BadRequestException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.mapper.ProductMapper;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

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
    public List<ProductResponse> findAll() {
        return productRepository.findAll(Sort.by("id")).stream()
                .map(ProductMapper::toResponse)
                .toList();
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
        SellerProfile owner = request.ownerId() == null ? product.getOwner() : findOwner(request.ownerId());

        ProductMapper.applyPatch(request, product);
        product.setOwner(owner);
        product.setUpdatedAt(LocalDateTime.now());

        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        String wanted = trimToNull(tag);
        if (wanted == null) {
            throw new BadRequestException("tag must not be blank");
        }
        return productRepository.findDistinctByTag(wanted).stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        // An unknown owner is a 404; a known owner without listings is [].
        if (!sellerProfileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Seller profile", ownerId);
        }
        return productRepository.findByOwner_Id(ownerId).stream()
                .sorted(Comparator.comparing(Product::getId))
                .map(ProductMapper::toResponse)
                .toList();
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", id));
    }

    private SellerProfile findOwner(Long ownerId) {
        return sellerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile", ownerId));
    }
}
