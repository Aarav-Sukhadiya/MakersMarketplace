package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.mapper.SellerProfileMapper;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDateTime;

import static edu.sst.independentmakersmarketplace.mapper.MappingUtils.*;

/**
 * Business rules for seller profiles: maps DTOs to entities, keeps contact
 * emails unique (409) and applies the PUT / PATCH update rules.
 */
@Service
@Transactional
public class SellerProfileService {

    private static final String UNIQUE_VIOLATION = "23505";

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        SellerProfile profile = SellerProfileMapper.toEntity(request);
        ensureEmailAvailable(profile.getEmail(), null);

        return SellerProfileMapper.toResponse(saveProfile(profile));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse findAll(int page, int size) {
        return SellerProfileMapper.toPageResponse(PageQueries.fetch(page, size, sellerProfileRepository::findAll));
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

        return SellerProfileMapper.toResponse(saveProfile(profile));
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = findProfile(id);
        if (request.hasNoChanges()) {
            return SellerProfileMapper.toResponse(profile);
        }
        if (request.getEmail() != null) {
            ensureEmailAvailable(normalizeEmail(requireNotBlank(request.getEmail(), "email")), id);
        }

        SellerProfileMapper.applyPatch(request, profile);
        profile.setUpdatedAt(LocalDateTime.now());

        return SellerProfileMapper.toResponse(saveProfile(profile));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse searchByTag(String tag, int page, int size) {
        String wanted = trimToNull(tag);
        if (wanted == null) {
            throw new InvalidRequestException("tag must not be blank");
        }
        return SellerProfileMapper.toPageResponse(PageQueries.fetch(page, size,
                pageable -> sellerProfileRepository.findDistinctByTag(wanted, pageable)));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private SellerProfile findProfile(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new SellerProfileNotFoundException(id));
    }

    private SellerProfile saveProfile(SellerProfile profile) {
        String email = profile.getEmail();
        try {
            return sellerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof SQLException cause
                    && UNIQUE_VIOLATION.equals(cause.getSQLState())) {
                throw new DuplicateSellerProfileEmailException(email, ex);
            }
            throw ex;
        }
    }

    /** 409 if another profile already uses this email (ignoring case). currentId is null on create. */
    private void ensureEmailAvailable(String email, Long currentId) {
        sellerProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateSellerProfileEmailException(email);
                });
    }
}
