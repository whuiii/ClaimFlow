package com.claims.service.policy;

import com.claims.service.claim.entity.ClaimType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PolicyResponse(
    UUID id,
    String policyNumber,
    ClaimType policyType,
    BigDecimal coverageLimit,
    String currency,
    String market,
    LocalDate startDate,
    LocalDate endDate,
    boolean active
) {
    public static PolicyResponse from(Policy policy) {
        return new PolicyResponse(
            policy.getId(),
            policy.getPolicyNumber(),
            policy.getPolicyType(),
            policy.getCoverageLimit(),
            policy.getCurrency(),
            policy.getMarket(),
            policy.getStartDate(),
            policy.getEndDate(),
            policy.isActive()
        );
    }
}