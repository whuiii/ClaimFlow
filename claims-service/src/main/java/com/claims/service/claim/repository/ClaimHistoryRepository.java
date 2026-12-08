package com.claims.service.claim.repository;

import com.claims.service.claim.entity.ClaimHistory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClaimHistoryRepository
        extends JpaRepository<ClaimHistory, UUID> {

    List<ClaimHistory>
        findByClaimIdOrderByCreatedAtAsc(
            UUID claimId
        );
}