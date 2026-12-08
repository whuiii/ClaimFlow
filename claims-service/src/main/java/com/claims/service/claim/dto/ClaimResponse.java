package com.claims.service.claim.dto;

import com.claims.service.claim.entity.Claim;
import com.claims.service.claim.entity.ClaimType;
import com.claims.service.claim.entity.ClaimStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ClaimResponse(
    UUID id,
    String claimNumber,
    UUID policyId,
    String policyNumber,
    ClaimType claimType,
    ClaimStatus status,
    String market,
    String currency,
    LocalDate incidentDate,
    String description,
    BigDecimal claimedAmount,
    BigDecimal estimatedLiability,
    BigDecimal approvedAmount,
    UUID assignedOfficerId,
    String assignedOfficerName,
    String rejectionReason,
    Instant createdAt,
    Instant updatedAt,
    Instant settledAt
) {

    public static ClaimResponse from(Claim claim) {

        return new ClaimResponse(
            claim.getId(),
            claim.getClaimNumber(),
            claim.getPolicy().getId(),
            claim.getPolicy().getPolicyNumber(),
            claim.getClaimType(),
            claim.getStatus(),
            claim.getMarket(),
            claim.getCurrency(),
            claim.getIncidentDate(),
            claim.getDescription(),
            claim.getClaimedAmount(),
            claim.getEstimatedLiability(),
            claim.getApprovedAmount(),

            claim.getAssignedOfficer() == null
                ? null
                : claim.getAssignedOfficer().getId(),

            claim.getAssignedOfficer() == null
                ? null
                : claim.getAssignedOfficer().getName(),

            claim.getRejectionReason(),
            claim.getCreatedAt(),
            claim.getUpdatedAt(),
            claim.getSettledAt()
        );
    }
}