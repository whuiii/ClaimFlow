package com.claims.service.claim.repository;

import com.claims.service.claim.entity.ClaimMessage;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ClaimMessageRepository
        extends JpaRepository<ClaimMessage, UUID> {

    List<ClaimMessage> findByClaimIdOrderByCreatedAtAsc(
        UUID claimId
    );
}