package com.claims.service.claim.service;

import com.claims.service.auth.ClaimAccessService;
import com.claims.service.auth.CurrentUserService;

import com.claims.service.claim.dto.*;
import com.claims.service.claim.entity.*;
import com.claims.service.claim.repository.*;
import com.claims.service.event.ClaimEventService;
import com.claims.service.event.ClaimEventType;

import com.claims.service.user.User;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimLifecycleService {

    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final ClaimMessageRepository claimMessageRepository;

    private final CurrentUserService currentUserService;
    private final ClaimAccessService claimAccessService;
    private final ClaimEventService claimEventService;


    // =============================================
    // 1. ASSIGN CLAIM
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('OFFICER')")
    public ClaimResponse assignClaim(UUID claimId) {

        User officer = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateOfficerAccess(
            officer,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.SUBMITTED
        );

        if (claim.getAssignedOfficer() != null) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Claim is already assigned"
            );
        }

        claim.setAssignedOfficer(officer);

        return transition(
            claim,
            officer,
            ClaimStatus.UNDER_REVIEW,
            "Claim assigned to an officer"
        );
    }


    // =============================================
    // 2. UPDATE CLAIM ASSESSMENT
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('OFFICER')")
    public ClaimResponse updateAssessment(
            UUID claimId,
            AssessmentRequest request) {

        User officer = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateAssignedOfficer(
            officer,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.UNDER_REVIEW
        );

        validateAmount(
            claim,
            request.estimatedLiability(),
            true
        );

        claim.setEstimatedLiability(
            request.estimatedLiability()
        );

        return transition(
            claim,
            officer,
            ClaimStatus.UNDER_REVIEW,
            "Assessment updated: "
                + request.remarks().trim()
        );
    }


    // =============================================
    // 3. REQUEST ADDITIONAL INFORMATION
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('OFFICER')")
    public ClaimResponse requestInformation(
            UUID claimId,
            ClaimMessageRequest request) {

        User officer = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateAssignedOfficer(
            officer,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.UNDER_REVIEW
        );

        saveMessage(
            claim,
            officer,
            request.message()
        );

        return transition(
            claim,
            officer,
            ClaimStatus.INFO_REQUIRED,
            "Additional information requested"
        );
    }


    // =============================================
    // 4. CLAIMANT RESPONDS
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('CLAIMANT')")
    public ClaimResponse respondInformation(
            UUID claimId,
            ClaimMessageRequest request) {

        User claimant = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        // Verify the authenticated claimant owns the claim

        claimAccessService.validateReadAccess(
            claimant,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.INFO_REQUIRED
        );

        saveMessage(
            claim,
            claimant,
            request.message()
        );

        return transition(
            claim,
            claimant,
            ClaimStatus.UNDER_REVIEW,
            "Claimant provided additional information"
        );
    }


    // =============================================
    // 5. APPROVE CLAIM
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('OFFICER')")
    public ClaimResponse approveClaim(
            UUID claimId,
            ApproveClaimRequest request) {

        User officer = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateAssignedOfficer(
            officer,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.UNDER_REVIEW
        );

        validateAmount(
            claim,
            request.approvedAmount(),
            false
        );

        claim.setApprovedAmount(
            request.approvedAmount()
        );

        claim.setEstimatedLiability(
            request.approvedAmount()
        );

        return transition(
            claim,
            officer,
            ClaimStatus.APPROVED,
            request.remarks().trim()
        );
    }


    // =============================================
    // 6. REJECT CLAIM
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('OFFICER')")
    public ClaimResponse rejectClaim(
            UUID claimId,
            RejectClaimRequest request) {

        User officer = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateAssignedOfficer(
            officer,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.UNDER_REVIEW
        );

        claim.setRejectionReason(
            request.reason().trim()
        );

        claim.setEstimatedLiability(BigDecimal.ZERO);

        claim.setApprovedAmount(null);

        return transition(
            claim,
            officer,
            ClaimStatus.REJECTED,
            request.reason().trim()
        );
    }


    // =============================================
    // 7. RECORD CLAIM SETTLEMENT
    // =============================================

    @Transactional
    @PreAuthorize("hasRole('OFFICER')")
    public ClaimResponse settleClaim(UUID claimId) {

        User officer = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateAssignedOfficer(
            officer,
            claim
        );

        requireStatus(
            claim,
            ClaimStatus.APPROVED
        );

        if (claim.getApprovedAmount() == null
                || claim.getApprovedAmount().signum() <= 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Claim has no valid approved amount"
            );
        }

        claim.setSettledAt(Instant.now());

        claim.setEstimatedLiability(BigDecimal.ZERO);

        return transition(
            claim,
            officer,
            ClaimStatus.SETTLED,
            "Full claim settlement recorded"
        );
    }


    // =============================================
    // 8. RETRIEVE CLAIM MESSAGES
    // =============================================

    @Transactional(readOnly = true)
    @PreAuthorize(
        "hasAnyRole('CLAIMANT', 'OFFICER', 'MANAGER')"
    )
    public List<ClaimMessageResponse> getMessages(
            UUID claimId) {

        User user = currentUserService.getCurrentUser();

        Claim claim = findClaim(claimId);

        claimAccessService.validateReadAccess(
            user,
            claim
        );

        return claimMessageRepository
            .findByClaimIdOrderByCreatedAtAsc(claimId)
            .stream()
            .map(ClaimMessageResponse::from)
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


    private void requireStatus(
            Claim claim,
            ClaimStatus requiredStatus) {

        if (claim.getStatus() != requiredStatus) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Operation requires status "
                    + requiredStatus
                    + ", but current status is "
                    + claim.getStatus()
            );
        }
    }


    private void validateAmount(
            Claim claim,
            BigDecimal amount,
            boolean allowZero) {

        if (amount == null
                || amount.signum() < 0
                || (!allowZero && amount.signum() == 0)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid financial amount"
            );
        }

        BigDecimal maximumAmount =
            claim.getClaimedAmount()
                .min(
                    claim.getPolicy()
                         .getCoverageLimit()
                );

        if (amount.compareTo(maximumAmount) > 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Amount exceeds permitted claim limit"
            );
        }
    }


    private ClaimResponse transition(

        Claim claim,

        User actor,

        ClaimStatus newStatus,

        String remarks) {

    ClaimStatus previousStatus = claim.getStatus();

    claim.setStatus(newStatus);

    claim.setUpdatedAt(Instant.now());

    Claim savedClaim =
        claimRepository.saveAndFlush(claim);

    recordHistory(

        savedClaim,

        actor,

        previousStatus,

        newStatus,

        remarks
    );

    publishTransitionEvent(

        savedClaim,

        previousStatus,

        newStatus
    );

    return ClaimResponse.from(savedClaim);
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


    private void saveMessage(
            Claim claim,
            User sender,
            String content) {

        ClaimMessage message = new ClaimMessage();

        message.setClaim(claim);
        message.setSender(sender);
        message.setMessage(content.trim());

        claimMessageRepository.save(message);
    }

    private void publishTransitionEvent(
        Claim claim,
        ClaimStatus previousStatus,
        ClaimStatus newStatus) {

    // Ignore assessments that do not change status

    if (previousStatus == newStatus) {
        return;
    }

    ClaimEventType eventType = switch (newStatus) {

        case UNDER_REVIEW ->
            previousStatus == ClaimStatus.INFO_REQUIRED
                ? ClaimEventType.INFORMATION_PROVIDED
                : ClaimEventType.CLAIM_ASSIGNED;

        case INFO_REQUIRED ->
            ClaimEventType.INFORMATION_REQUESTED;

        case APPROVED ->
            ClaimEventType.CLAIM_APPROVED;

        case REJECTED ->
            ClaimEventType.CLAIM_REJECTED;

        case SETTLED ->
            ClaimEventType.CLAIM_SETTLED;

        case SUBMITTED ->
            ClaimEventType.CLAIM_SUBMITTED;
    };

    UUID recipientId;

    if (eventType == ClaimEventType.INFORMATION_PROVIDED) {

        recipientId =
            claim.getAssignedOfficer().getId();

    } else {

        recipientId =
            claim.getPolicy()
                .getClaimant()
                .getId();
    }

    claimEventService.enqueue(
        claim,
        eventType,
        recipientId
    );
}
}