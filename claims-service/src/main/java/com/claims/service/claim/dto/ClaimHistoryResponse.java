package com.claims.service.claim.dto;

import com.claims.service.claim.entity.ClaimHistory;
import com.claims.service.claim.entity.ClaimStatus;

import java.time.Instant;
import java.util.UUID;

public record ClaimHistoryResponse(
    UUID id,
    ClaimStatus previousStatus,
    ClaimStatus newStatus,
    String actorName,
    String remarks,
    Instant createdAt
) {

    public static ClaimHistoryResponse from(
            ClaimHistory history) {

        return new ClaimHistoryResponse(
            history.getId(),
            history.getPreviousStatus(),
            history.getNewStatus(),
            history.getActor().getName(),
            history.getRemarks(),
            history.getCreatedAt()
        );
    }
}