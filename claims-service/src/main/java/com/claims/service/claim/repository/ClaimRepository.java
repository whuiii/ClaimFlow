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
}