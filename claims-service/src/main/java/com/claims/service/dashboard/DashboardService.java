package com.claims.service.dashboard;

import com.claims.service.auth.CurrentUserService;
import com.claims.service.claim.entity.ClaimStatus;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OFFICER', 'MANAGER')")
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    private final CurrentUserService currentUserService;


    // =============================================
    // 1. CLAIM SUMMARY
    // =============================================

    @Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
    )
    public DashboardSummaryResponse getSummary(
            String requestedMarket) {

        User user = currentUserService.getCurrentUser();

        String market = resolveMarket(
            user,
            requestedMarket
        );

        Map<ClaimStatus, Long> counts =
            new EnumMap<>(ClaimStatus.class);

        // Ensure every status appears in the response,
        // even if its current count is zero.

        for (ClaimStatus status : ClaimStatus.values()) {
            counts.put(status, 0L);
        }

        dashboardRepository
            .countClaimsByStatus(market)
            .forEach(row -> {

                ClaimStatus status =
                    ClaimStatus.valueOf(row.getStatus());

                counts.put(
                    status,
                    row.getClaimCount()
                );
            });

        long totalClaims = counts.values()
            .stream()
            .mapToLong(Long::longValue)
            .sum();

        long settledClaims =
            counts.get(ClaimStatus.SETTLED);

        long rejectedClaims =
            counts.get(ClaimStatus.REJECTED);

        long closedClaims =
            settledClaims + rejectedClaims;

        long openClaims =
            totalClaims - closedClaims;

        BigDecimal closedClaimRate =
            calculatePercentage(
                closedClaims,
                totalClaims
            );

        var metrics =
            dashboardRepository.getSummaryMetrics(market);

        return new DashboardSummaryResponse(

            market == null ? "ALL" : market,

            totalClaims,

            openClaims,

            closedClaims,

            metrics.getUnassignedClaims(),

            settledClaims,

            rejectedClaims,

            closedClaimRate,

            metrics.getAverageSettlementDays(),

            counts
        );
    }


    // =============================================
    // 2. OFFICER WORKLOAD
    // =============================================

    @Transactional(readOnly = true)
    public List<OfficerWorkloadResponse> getWorkload(
            String requestedMarket) {

        User user = currentUserService.getCurrentUser();

        String market = resolveMarket(
            user,
            requestedMarket
        );

        return dashboardRepository
            .getOfficerWorkload(market)
            .stream()
            .map(row -> new OfficerWorkloadResponse(

                row.getOfficerId(),

                row.getOfficerName(),

                row.getMarket(),

                row.getTotalAssigned(),

                row.getActiveClaims(),

                row.getUnderReview(),

                row.getAwaitingInformation(),

                row.getAwaitingSettlement(),

                row.getSettledClaims(),

                row.getRejectedClaims(),

                row.getClosedClaims(),

                row.getOfficerId().equals(user.getId())

            ))
            .toList();
    }


    // =============================================
    // 3. OUTSTANDING LIABILITY
    // =============================================

    @Transactional(readOnly = true)
    public List<LiabilityResponse> getLiability(
            String requestedMarket) {

        User user = currentUserService.getCurrentUser();

        String market = resolveMarket(
            user,
            requestedMarket
        );

        return dashboardRepository
            .getOutstandingLiability(market)
            .stream()
            .map(row -> new LiabilityResponse(

                row.getMarket(),

                row.getCurrency(),

                row.getOutstandingClaims(),

                zeroIfNull(
                    row.getEstimatedOutstanding()
                ),

                zeroIfNull(
                    row.getApprovedOutstanding()
                ),

                zeroIfNull(
                    row.getTotalOutstanding()
                )

            ))
            .toList();
    }


    // =============================================
    // PRIVATE HELPER METHODS
    // =============================================

    private String resolveMarket(
            User user,
            String requestedMarket) {

        String normalizedMarket = null;

        if (requestedMarket != null
                && !requestedMarket.isBlank()) {

            normalizedMarket = requestedMarket
                .trim()
                .toUpperCase(Locale.ROOT);
        }

        if (user.getRole() == Role.OFFICER) {

            if (normalizedMarket != null
                    && !normalizedMarket.equals(
                        user.getMarket()
                    )) {

                throw new AccessDeniedException(
                    "Cannot access another market"
                );
            }

            return user.getMarket();
        }

        if (user.getRole() == Role.MANAGER) {

            // null means all markets

            return normalizedMarket;
        }

        throw new AccessDeniedException(
            "Dashboard access is restricted to staff"
        );
    }


    private BigDecimal calculatePercentage(
            long numerator,
            long denominator) {

        if (denominator == 0) {
            return BigDecimal.ZERO.setScale(2);
        }

        return BigDecimal.valueOf(numerator)
            .multiply(BigDecimal.valueOf(100))
            .divide(
                BigDecimal.valueOf(denominator),
                2,
                RoundingMode.HALF_UP
            );
    }


    private BigDecimal zeroIfNull(BigDecimal amount) {

        return amount == null
            ? BigDecimal.ZERO
            : amount;
    }
}