package com.claims.service.claim.dto;

import com.claims.service.claim.entity.ClaimMessage;
import com.claims.service.user.Role;

import java.time.Instant;
import java.util.UUID;

public record ClaimMessageResponse(
    UUID id,
    String senderName,
    Role senderRole,
    String message,
    Instant createdAt
) {

    public static ClaimMessageResponse from(
            ClaimMessage message) {

        return new ClaimMessageResponse(
            message.getId(),
            message.getSender().getName(),
            message.getSender().getRole(),
            message.getMessage(),
            message.getCreatedAt()
        );
    }
}