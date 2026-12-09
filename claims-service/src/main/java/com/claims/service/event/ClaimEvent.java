package com.claims.service.event;

import com.claims.service.claim.entity.ClaimStatus;

import java.util.UUID;

public record ClaimEvent(

    UUID eventId,

    ClaimEventType eventType,

    UUID claimId,

    String claimNumber,

    UUID recipientId,

    ClaimStatus status,

    String occurredAt,

    int schemaVersion

) {
}