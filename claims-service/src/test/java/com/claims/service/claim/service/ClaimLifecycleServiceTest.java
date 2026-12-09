package com.claims.service.claim.service;

import com.claims.service.auth.ClaimAccessService;
import com.claims.service.auth.CurrentUserService;
import com.claims.service.claim.dto.ApproveClaimRequest;
import com.claims.service.claim.entity.*;
import com.claims.service.claim.repository.*;
import com.claims.service.event.ClaimEventService;
import com.claims.service.event.ClaimEventType;
import com.claims.service.policy.Policy;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimLifecycleServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private ClaimHistoryRepository claimHistoryRepository;

    @Mock
    private ClaimMessageRepository claimMessageRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private ClaimAccessService claimAccessService;

    @Mock
    private ClaimEventService claimEventService;

    @InjectMocks
    private ClaimLifecycleService lifecycleService;

    private Claim claim;

    private User officer;

    private User claimant;

    @BeforeEach
    void setUp() {

        officer = new User();

        officer.setId(UUID.randomUUID());
        officer.setName("Test Officer");
        officer.setRole(Role.OFFICER);
        officer.setMarket("MY");

        claimant = new User();

        claimant.setId(UUID.randomUUID());
        claimant.setRole(Role.CLAIMANT);
        claimant.setMarket("MY");

        Policy policy = new Policy();

        policy.setId(UUID.randomUUID());
        policy.setPolicyNumber("TEST-POL-001");
        policy.setClaimant(claimant);
        policy.setCoverageLimit(new BigDecimal("50000"));

        claim = new Claim();

        claim.setId(UUID.randomUUID());
        claim.setClaimNumber("TEST-CLM-001");
        claim.setPolicy(policy);
        claim.setMarket("MY");
        claim.setCurrency("MYR");
        claim.setClaimType(ClaimType.MOTOR);
        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        claim.setAssignedOfficer(officer);
        claim.setClaimedAmount(new BigDecimal("10000"));
        claim.setEstimatedLiability(new BigDecimal("8000"));

        when(currentUserService.getCurrentUser())
            .thenReturn(officer);

        when(claimRepository.findById(claim.getId()))
            .thenReturn(Optional.of(claim));
    }

    @Test
    void shouldAssignSubmittedClaim() {

        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setAssignedOfficer(null);

        when(claimRepository.saveAndFlush(claim))
            .thenReturn(claim);

        var result =
            lifecycleService.assignClaim(claim.getId());

        assertEquals(
            ClaimStatus.UNDER_REVIEW,
            result.status()
        );

        assertEquals(
            officer.getId(),
            claim.getAssignedOfficer().getId()
        );

        verify(claimEventService).enqueue(
            claim,
            ClaimEventType.CLAIM_ASSIGNED,
            claimant.getId()
        );
    }

    @Test
    void shouldRejectAssignmentOfClaimAlreadyUnderReview() {

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> lifecycleService.assignClaim(
                claim.getId()
            )
        );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verify(claimRepository, never())
            .saveAndFlush(any(Claim.class));

        verifyNoInteractions(claimEventService);
    }

    @Test
    void shouldApproveValidAmount() {

        when(claimRepository.saveAndFlush(claim))
            .thenReturn(claim);

        ApproveClaimRequest request =
            new ApproveClaimRequest(
                new BigDecimal("7500"),
                "Assessment completed"
            );

        var result = lifecycleService.approveClaim(
            claim.getId(),
            request
        );

        assertEquals(
            ClaimStatus.APPROVED,
            result.status()
        );

        assertEquals(
            0,
            new BigDecimal("7500")
                .compareTo(claim.getApprovedAmount())
        );

        verify(claimEventService).enqueue(
            claim,
            ClaimEventType.CLAIM_APPROVED,
            claimant.getId()
        );
    }

    @Test
    void shouldRejectApprovalExceedingClaimedAmount() {

        ApproveClaimRequest request =
            new ApproveClaimRequest(
                new BigDecimal("15000"),
                "Invalid approval amount"
            );

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> lifecycleService.approveClaim(
                claim.getId(),
                request
            )
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(claimRepository, never())
            .saveAndFlush(any(Claim.class));

        verifyNoInteractions(claimEventService);
    }

    @Test
    void shouldRejectSettlementBeforeApproval() {

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> lifecycleService.settleClaim(
                claim.getId()
            )
        );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verifyNoInteractions(claimEventService);
    }

    @Test
    void shouldSettleApprovedClaimAndClearLiability() {

        claim.setStatus(ClaimStatus.APPROVED);

        claim.setApprovedAmount(
            new BigDecimal("7500")
        );

        when(claimRepository.saveAndFlush(claim))
            .thenReturn(claim);

        var result =
            lifecycleService.settleClaim(claim.getId());

        assertEquals(
            ClaimStatus.SETTLED,
            result.status()
        );

        assertEquals(
            0,
            claim.getEstimatedLiability()
                .compareTo(BigDecimal.ZERO)
        );

        assertNotNull(claim.getSettledAt());

        verify(claimEventService).enqueue(
            claim,
            ClaimEventType.CLAIM_SETTLED,
            claimant.getId()
        );
    }

    @Test
    void shouldNotCreateEventWhenOptimisticLockFails() {

        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setAssignedOfficer(null);

        when(claimRepository.saveAndFlush(claim))
            .thenThrow(
                new ObjectOptimisticLockingFailureException(
                    Claim.class,
                    claim.getId()
                )
            );

        assertThrows(
            ObjectOptimisticLockingFailureException.class,
            () -> lifecycleService.assignClaim(
                claim.getId()
            )
        );

        verifyNoInteractions(claimEventService);

        verifyNoInteractions(claimHistoryRepository);
    }
}