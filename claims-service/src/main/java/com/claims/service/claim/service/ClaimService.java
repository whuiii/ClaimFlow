package com.claims.service.claim.service;

import com.claims.service.auth.ClaimAccessService;
import com.claims.service.auth.CurrentUserService;

import com.claims.service.claim.dto.*;
import com.claims.service.claim.entity.*;
import com.claims.service.claim.repository.ClaimRepository;
import com.claims.service.claim.repository.ClaimHistoryRepository;


import com.claims.service.policy.Policy;
import com.claims.service.policy.PolicyRepository;
import com.claims.service.config.MarketTimeZoneService;

import com.claims.service.user.User;

import com.claims.service.event.ClaimEventService;
import com.claims.service.event.ClaimEventType;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;

    private final ClaimHistoryRepository claimHistoryRepository;

    private final PolicyRepository policyRepository;

    private final CurrentUserService currentUserService;

    private final ClaimAccessService claimAccessService;

    private final ClaimEventService claimEventService;

    private final MarketTimeZoneService marketTimeZoneService;


    // =============================================
    // 1. CREATE CLAIM WITH IDEMPOTENCY
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('CLAIMANT')")
    public ClaimResponse createClaim(
            CreateClaimRequest request,
            UUID idempotencyKey) {

        User currentUser =
            currentUserService.getCurrentUser();

        Policy policy = policyRepository
            .findByIdForUpdate(request.policyId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Policy not found"
                )
            );

        // Validate policy ownership

        if (!policy.getClaimant().getId()
                .equals(currentUser.getId())) {

            throw new AccessDeniedException(
                "You do not own this policy"
            );
        }

        // Check existing idempotent submission

        var existingClaim = claimRepository
            .findByPolicy_IdAndIdempotencyKey(
                policy.getId(),
                idempotencyKey
            );

        if (existingClaim.isPresent()) {

            Claim existing = existingClaim.get();

            boolean sameRequest =
                existing.getIncidentDate()
                    .equals(request.incidentDate())

                && existing.getDescription()
                    .equals(request.description().trim())

                && existing.getClaimedAmount()
                    .compareTo(request.claimedAmount()) == 0;

            if (!sameRequest) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Idempotency key already used with different data"
                );
            }

            // Return existing claim without creating another event

            return ClaimResponse.from(existing);
        }

        // Validate policy eligibility

        validatePolicy(
            policy,
            request.incidentDate()
        );

        // Calculate initial estimated liability

        BigDecimal estimatedLiability =
            request.claimedAmount()
                .min(policy.getCoverageLimit());

        // Create claim

        Claim claim = new Claim();

        claim.setClaimNumber(generateClaimNumber());

        claim.setIdempotencyKey(idempotencyKey);

        claim.setPolicy(policy);

        claim.setClaimType(policy.getPolicyType());

        claim.setMarket(policy.getMarket());

        claim.setCurrency(policy.getCurrency());

        claim.setIncidentDate(request.incidentDate());

        claim.setDescription(
            request.description().trim()
        );

        claim.setClaimedAmount(
            request.claimedAmount()
        );

        claim.setEstimatedLiability(
            estimatedLiability
        );

        claim.setStatus(ClaimStatus.SUBMITTED);

        // Save claim

        Claim savedClaim = claimRepository.save(claim);

        // Record audit history

        recordHistory(
            savedClaim,
            currentUser,
            null,
            ClaimStatus.SUBMITTED,
            "Claim submitted successfully"
        );

        // Phase 7: Save transactional outbox event

        claimEventService.enqueue(
            savedClaim,
            ClaimEventType.CLAIM_SUBMITTED,
            currentUser.getId()
        );

        return ClaimResponse.from(savedClaim);
    }


    // =============================================
    // 2. RETRIEVE CLAIMANT'S OWN CLAIMS
    // =============================================

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CLAIMANT')")
    public PageResponse<ClaimResponse> getMyClaims(
            Pageable pageable) {

        User currentUser =
            currentUserService.getCurrentUser();

        Page<ClaimResponse> claims =
            claimRepository
                .findByPolicy_Claimant_Id(
                    currentUser.getId(),
                    pageable
                )
                .map(ClaimResponse::from);

        return PageResponse.from(claims);
    }


    // =============================================
    // 3. RETRIEVE CLAIM DETAILS
    // =============================================

    @Transactional(readOnly = true)
    @PreAuthorize(
        "hasAnyRole('CLAIMANT', 'OFFICER', 'MANAGER')"
    )
    public ClaimResponse getClaim(UUID claimId) {

        User currentUser =
            currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateReadAccess(
            currentUser,
            claim
        );

        return ClaimResponse.from(claim);
    }


    // =============================================
    // 4. RETRIEVE CLAIM AUDIT HISTORY
    // =============================================

    @Transactional(readOnly = true)
    @PreAuthorize(
        "hasAnyRole('CLAIMANT', 'OFFICER', 'MANAGER')"
    )
    public List<ClaimHistoryResponse> getClaimHistory(
            UUID claimId) {

        User currentUser =
            currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateReadAccess(
            currentUser,
            claim
        );

        return claimHistoryRepository
            .findByClaimIdOrderByCreatedAtAsc(claimId)
            .stream()
            .map(ClaimHistoryResponse::from)
            .toList();
    }


    // =============================================
    // PRIVATE HELPER METHODS
    // =============================================

    private Claim findClaim(UUID claimId) {

        return claimRepository.findById(claimId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Claim not found"
                )
            );
    }


    private void validatePolicy(
        Policy policy,
        LocalDate incidentDate) {

    if (!policy.isActive()) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Policy is inactive"
        );
    }

    if (incidentDate.isBefore(policy.getStartDate())
            || incidentDate.isAfter(policy.getEndDate())) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Incident occurred outside the coverage period"
        );
    }

    LocalDate marketToday =
        marketTimeZoneService.today(
            policy.getMarket()
        );

    if (incidentDate.isAfter(marketToday)) {

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Incident date cannot be in the future"
        );
    }
}


    private String generateClaimNumber() {

        return "CLM-" + UUID.randomUUID();
    }


    private void recordHistory(
            Claim claim,
            User actor,
            ClaimStatus previousStatus,
            ClaimStatus newStatus,
            String remarks) {

        ClaimHistory history = new ClaimHistory();

        history.setClaim(claim);

        history.setActor(actor);

        history.setPreviousStatus(previousStatus);

        history.setNewStatus(newStatus);

        history.setRemarks(remarks);

        claimHistoryRepository.save(history);
    }
}