package com.claims.service.dashboard;

import com.claims.service.claim.entity.ClaimStatus;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardSummaryResponse(

    String market,

    long totalClaims,

    long openClaims,

    long closedClaims,

    long unassignedClaims,

    long settledClaims,

    long rejectedClaims,

    BigDecimal closedClaimRate,

    BigDecimal averageSettlementDays,

    Map<ClaimStatus, Long> claimsByStatus

) {
}