package com.makersmarketplace.MakersMarketplace.service.impl;

import com.makersmarketplace.MakersMarketplace.dto.seller.*;
import com.makersmarketplace.MakersMarketplace.exception.ConflictException;
import com.makersmarketplace.MakersMarketplace.exception.ResourceNotFoundException;
import com.makersmarketplace.MakersMarketplace.mapper.SellerMapper;
import com.makersmarketplace.MakersMarketplace.model.Seller;
import com.makersmarketplace.MakersMarketplace.repository.SellerRepository;
import com.makersmarketplace.MakersMarketplace.service.SellerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.*;

@Service
@Transactional
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;

    public SellerServiceImpl(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SellerSummaryResponse> getAllSellers() {
        return sellerRepository.findAllByOrderByIdAsc().stream()
                .map(SellerMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SellerResponse getSellerById(Long id) {
        return SellerMapper.toResponse(findSeller(id));
    }

    @Override
    public SellerResponse createSeller(CreateSellerRequest request) {
        Seller seller = SellerMapper.toEntity(request);

        if (sellerRepository.existsByEmail(seller.getEmail())) {
            throw new ConflictException("A seller with email " + seller.getEmail() + " already exists");
        }
        if (sellerRepository.existsByShopNameIgnoreCase(seller.getShopName())) {
            throw new ConflictException("A shop named '" + seller.getShopName() + "' already exists");
        }

        return SellerMapper.toResponse(sellerRepository.save(seller));
    }

    @Override
    public SellerResponse replaceSeller(Long id, UpdateSellerRequest request) {
        Seller seller = findSeller(id);

        // Uniqueness checks run before the managed entity is modified, so the
        // check queries never auto-flush a half-applied update.
        ensureEmailAvailable(normalizeEmail(request.email()), id);
        ensureShopNameAvailable(trimToNull(request.shopName()), id);

        SellerMapper.applyFullUpdate(request, seller);
        seller.setUpdatedAt(LocalDateTime.now());

        return SellerMapper.toResponse(sellerRepository.save(seller));
    }

    @Override
    public SellerResponse updateSeller(Long id, PatchSellerRequest request) {
        Seller seller = findSeller(id);

        if (request.email() != null) {
            ensureEmailAvailable(normalizeEmail(requireNotBlank(request.email(), "email")), id);
        }
        if (request.shopName() != null) {
            ensureShopNameAvailable(requireNotBlank(request.shopName(), "shopName"), id);
        }

        SellerMapper.applyPatch(request, seller);
        seller.setUpdatedAt(LocalDateTime.now());

        return SellerMapper.toResponse(sellerRepository.save(seller));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Seller findSeller(Long id) {
        return sellerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller", id));
    }

    private void ensureEmailAvailable(String email, Long id) {
        if (email != null && sellerRepository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("A seller with email " + email + " already exists");
        }
    }

    private void ensureShopNameAvailable(String shopName, Long id) {
        if (shopName != null && sellerRepository.existsByShopNameIgnoreCaseAndIdNot(shopName, id)) {
            throw new ConflictException("A shop named '" + shopName + "' already exists");
        }
    }
}
