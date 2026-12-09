package com.claims.service.dashboard;

import java.util.UUID;

public record OfficerWorkloadResponse(

    UUID officerId,

    String officerName,

    String market,

    long totalAssigned,

    long activeClaims,

    long underReview,

    long awaitingInformation,

    long awaitingSettlement,

    long settledClaims,

    long rejectedClaims,

    long closedClaims,

    boolean currentUser

) {
}