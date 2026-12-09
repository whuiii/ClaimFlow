package com.claims.service.claim.repository;

import com.claims.service.claim.entity.Claim;
import com.claims.service.claim.entity.ClaimStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClaimRepository
        extends JpaRepository<Claim, UUID> {

Optional<Claim> findByPolicy_IdAndIdempotencyKey(
    UUID policyId,
    UUID idempotencyKey
);

    Optional<Claim> findByClaimNumber(
        String claimNumber
    );

    Page<Claim> findByPolicy_Claimant_Id(
        UUID claimantId,
        Pageable pageable
    );

    List<Claim> findByAssignedOfficerId(
        UUID officerId
    );

    List<Claim> findByStatus(
        ClaimStatus status
    );

    List<Claim> findByStatusAndAssignedOfficerIsNull(
        ClaimStatus status
    );

    long countByStatus(
        ClaimStatus status
    );

    // Market-based claim retrieval

    Page<Claim> findByMarket(
        String market,
        Pageable pageable
    );

    Page<Claim> findByMarketAndStatus(
        String market,
        ClaimStatus status,
        Pageable pageable
    );

    Page<Claim> findByMarketAndStatusAndAssignedOfficerIsNull(
        String market,
        ClaimStatus status,
        Pageable pageable
    );

    Page<Claim> findByMarketAndAssignedOfficer_Id(
        String market,
        UUID officerId,
        Pageable pageable
    );

    Page<Claim> findByStatus(
        ClaimStatus status,
        Pageable pageable
    );

    Page<Claim> findByStatusAndAssignedOfficerIsNull(
        ClaimStatus status,
        Pageable pageable
    );

    long countByMarketAndStatus(
        String market,
        ClaimStatus status
    );
}