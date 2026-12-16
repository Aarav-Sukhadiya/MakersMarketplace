package com.makersmarketplace.MakersMarketplace.service.impl;

import com.makersmarketplace.MakersMarketplace.dto.shopper.*;
import com.makersmarketplace.MakersMarketplace.exception.ConflictException;
import com.makersmarketplace.MakersMarketplace.exception.ResourceNotFoundException;
import com.makersmarketplace.MakersMarketplace.mapper.ShopperMapper;
import com.makersmarketplace.MakersMarketplace.model.Cart;
import com.makersmarketplace.MakersMarketplace.model.Shopper;
import com.makersmarketplace.MakersMarketplace.repository.ShopperRepository;
import com.makersmarketplace.MakersMarketplace.service.ShopperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.makersmarketplace.MakersMarketplace.mapper.MappingUtils.*;

@Service
@Transactional
public class ShopperServiceImpl implements ShopperService {

    private final ShopperRepository shopperRepository;

    public ShopperServiceImpl(ShopperRepository shopperRepository) {
        this.shopperRepository = shopperRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopperSummaryResponse> getAllShoppers() {
        return shopperRepository.findAllByOrderByIdAsc().stream()
                .map(ShopperMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ShopperResponse getShopperById(Long id) {
        return ShopperMapper.toResponse(findShopper(id));
    }

    @Override
    public ShopperResponse createShopper(CreateShopperRequest request) {
        Shopper shopper = ShopperMapper.toEntity(request);

        if (shopperRepository.existsByEmail(shopper.getEmail())) {
            throw new ConflictException("A shopper with email " + shopper.getEmail() + " already exists");
        }

        // The cart is saved together with the shopper (CascadeType.ALL).
        shopper.setCart(new Cart(shopper));
        return ShopperMapper.toResponse(shopperRepository.save(shopper));
    }

    @Override
    public ShopperResponse replaceShopper(Long id, UpdateShopperRequest request) {
        Shopper shopper = findShopper(id);
        ensureEmailAvailable(normalizeEmail(request.email()), id);

        ShopperMapper.applyFullUpdate(request, shopper);
        shopper.setUpdatedAt(LocalDateTime.now());

        return ShopperMapper.toResponse(shopperRepository.save(shopper));
    }

    @Override
    public ShopperResponse updateShopper(Long id, PatchShopperRequest request) {
        Shopper shopper = findShopper(id);
        if (request.email() != null) {
            ensureEmailAvailable(normalizeEmail(requireNotBlank(request.email(), "email")), id);
        }

        ShopperMapper.applyPatch(request, shopper);
        shopper.setUpdatedAt(LocalDateTime.now());

        return ShopperMapper.toResponse(shopperRepository.save(shopper));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Shopper findShopper(Long id) {
        return shopperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shopper", id));
    }

    private void ensureEmailAvailable(String email, Long id) {
        if (email != null && shopperRepository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("A shopper with email " + email + " already exists");
        }
    }
}
