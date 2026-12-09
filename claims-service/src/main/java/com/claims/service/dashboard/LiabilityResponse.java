package com.claims.service.dashboard;

import java.math.BigDecimal;

public record LiabilityResponse(

    String market,

    String currency,

    long outstandingClaims,

    BigDecimal estimatedOutstanding,

    BigDecimal approvedOutstanding,

    BigDecimal totalOutstanding

) {
}