package com.claims.service.claim.service;

import com.claims.service.auth.ClaimAccessService;
import com.claims.service.auth.CurrentUserService;
import com.claims.service.claim.dto.CreateClaimRequest;
import com.claims.service.claim.entity.*;
import com.claims.service.claim.repository.*;
import com.claims.service.config.MarketTimeZoneService;
import com.claims.service.event.ClaimEventService;
import com.claims.service.event.ClaimEventType;
import com.claims.service.policy.Policy;
import com.claims.service.policy.PolicyRepository;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private ClaimHistoryRepository claimHistoryRepository;

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private ClaimAccessService claimAccessService;

    @Mock
    private ClaimEventService claimEventService;

    @Mock
    private MarketTimeZoneService marketTimeZoneService;

    @InjectMocks
    private ClaimService claimService;

    private User claimant;
    private Policy policy;

    private UUID idempotencyKey;

    private LocalDate today;

    private CreateClaimRequest request;

    @BeforeEach
    void setUp() {

        today = LocalDate.of(2026, 12, 9);

        idempotencyKey = UUID.randomUUID();

        claimant = new User();

        claimant.setId(UUID.randomUUID());
        claimant.setName("Test Claimant");
        claimant.setRole(Role.CLAIMANT);
        claimant.setMarket("MY");

        policy = new Policy();

        policy.setId(UUID.randomUUID());
        policy.setPolicyNumber("TEST-POL-001");
        policy.setClaimant(claimant);
        policy.setPolicyType(ClaimType.MOTOR);
        policy.setMarket("MY");
        policy.setCurrency("MYR");
        policy.setCoverageLimit(new BigDecimal("5000.00"));
        policy.setStartDate(today.minusYears(1));
        policy.setEndDate(today.plusYears(1));
        policy.setActive(true);

        request = new CreateClaimRequest(
            policy.getId(),
            today,
            "Vehicle accident",
            new BigDecimal("10000.00")
        );

        when(currentUserService.getCurrentUser())
            .thenReturn(claimant);

        when(policyRepository.findByIdForUpdate(policy.getId()))
            .thenReturn(Optional.of(policy));
    }

    @Test
    void shouldCreateClaimAndCapLiabilityAtCoverageLimit() {

        when(claimRepository.findByPolicy_IdAndIdempotencyKey(
            policy.getId(),
            idempotencyKey
        )).thenReturn(Optional.empty());

        when(marketTimeZoneService.today("MY"))
            .thenReturn(today);

        when(claimRepository.save(any(Claim.class)))
            .thenAnswer(invocation -> {

                Claim claim = invocation.getArgument(0);

                claim.setId(UUID.randomUUID());

                return claim;
            });

        var result = claimService.createClaim(
            request,
            idempotencyKey
        );

        assertEquals(
            ClaimStatus.SUBMITTED,
            result.status()
        );

        assertEquals(
            0,
            new BigDecimal("5000.00")
                .compareTo(result.estimatedLiability())
        );

        verify(claimRepository, times(1))
            .save(any(Claim.class));

        verify(claimHistoryRepository, times(1))
            .save(any(ClaimHistory.class));

        verify(claimEventService, times(1))
            .enqueue(
                any(Claim.class),
                eq(ClaimEventType.CLAIM_SUBMITTED),
                eq(claimant.getId())
            );
    }

    @Test
    void shouldReturnExistingClaimForSameIdempotencyKey() {

        Claim existing = createExistingClaim();

        when(claimRepository.findByPolicy_IdAndIdempotencyKey(
            policy.getId(),
            idempotencyKey
        )).thenReturn(Optional.of(existing));

        var result = claimService.createClaim(
            request,
            idempotencyKey
        );

        assertEquals(existing.getId(), result.id());

        verify(claimRepository, never())
            .save(any(Claim.class));

        verifyNoInteractions(claimEventService);

        verifyNoInteractions(claimHistoryRepository);
    }

    @Test
    void shouldRejectSameKeyWithDifferentRequestData() {

        Claim existing = createExistingClaim();

        existing.setClaimedAmount(
            new BigDecimal("2000.00")
        );

        when(claimRepository.findByPolicy_IdAndIdempotencyKey(
            policy.getId(),
            idempotencyKey
        )).thenReturn(Optional.of(existing));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> claimService.createClaim(
                request,
                idempotencyKey
            )
        );

        assertEquals(
            HttpStatus.CONFLICT,
            exception.getStatusCode()
        );

        verify(claimRepository, never())
            .save(any(Claim.class));

        verifyNoInteractions(claimEventService);
    }

    @Test
    void shouldRejectFutureIncidentDate() {

        when(claimRepository.findByPolicy_IdAndIdempotencyKey(
            policy.getId(),
            idempotencyKey
        )).thenReturn(Optional.empty());

        when(marketTimeZoneService.today("MY"))
            .thenReturn(today);

        CreateClaimRequest futureRequest =
            new CreateClaimRequest(
                policy.getId(),
                today.plusDays(1),
                "Future incident",
                new BigDecimal("1000.00")
            );

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> claimService.createClaim(
                futureRequest,
                idempotencyKey
            )
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(claimRepository, never())
            .save(any(Claim.class));

        verifyNoInteractions(claimEventService);
    }

    @Test
    void shouldRejectPolicyBelongingToAnotherClaimant() {

        User anotherUser = new User();

        anotherUser.setId(UUID.randomUUID());

        policy.setClaimant(anotherUser);

        assertThrows(
            AccessDeniedException.class,
            () -> claimService.createClaim(
                request,
                idempotencyKey
            )
        );

        verify(claimRepository, never())
            .save(any(Claim.class));

        verifyNoInteractions(claimEventService);
    }

    private Claim createExistingClaim() {

        Claim claim = new Claim();

        claim.setId(UUID.randomUUID());
        claim.setClaimNumber("TEST-CLM-001");
        claim.setPolicy(policy);
        claim.setClaimType(ClaimType.MOTOR);
        claim.setMarket("MY");
        claim.setCurrency("MYR");
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setIncidentDate(today);
        claim.setDescription(request.description());
        claim.setClaimedAmount(request.claimedAmount());

        claim.setEstimatedLiability(
            new BigDecimal("5000.00")
        );

        claim.setIdempotencyKey(idempotencyKey);

        return claim;
    }
}