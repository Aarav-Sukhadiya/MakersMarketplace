package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.BadRequestException;
import edu.sst.independentmakersmarketplace.exception.ConflictException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.mapper.SellerProfileMapper;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static edu.sst.independentmakersmarketplace.mapper.MappingUtils.*;

/**
 * Business rules for seller profiles: maps DTOs to entities, keeps contact
 * emails unique (409) and applies the PUT / PATCH update rules.
 */
@Service
@Transactional
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        SellerProfile profile = SellerProfileMapper.toEntity(request);
        ensureEmailAvailable(profile.getEmail(), null);

        return SellerProfileMapper.toResponse(sellerProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return sellerProfileRepository.findAll(Sort.by("id")).stream()
                .map(SellerProfileMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return SellerProfileMapper.toResponse(findProfile(id));
    }

    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = findProfile(id);

        // The email check runs before the managed entity is modified, so the
        // check query never auto-flushes a half-applied update.
        ensureEmailAvailable(normalizeEmail(request.email()), id);

        SellerProfileMapper.applyReplace(request, profile);
        profile.setUpdatedAt(LocalDateTime.now());

        return SellerProfileMapper.toResponse(sellerProfileRepository.save(profile));
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = findProfile(id);
        if (request.email() != null) {
            ensureEmailAvailable(normalizeEmail(requireNotBlank(request.email(), "email")), id);
        }

        SellerProfileMapper.applyPatch(request, profile);
        profile.setUpdatedAt(LocalDateTime.now());

        return SellerProfileMapper.toResponse(sellerProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        String wanted = trimToNull(tag);
        if (wanted == null) {
            throw new BadRequestException("tag must not be blank");
        }
        return sellerProfileRepository.findDistinctByTag(wanted).stream()
                .map(SellerProfileMapper::toResponse)
                .toList();
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private SellerProfile findProfile(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller profile", id));
    }

    /** 409 if another profile already uses this email (ignoring case). currentId is null on create. */
    private void ensureEmailAvailable(String email, Long currentId) {
        sellerProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ConflictException("A seller profile with email " + email + " already exists");
                });
    }
}
