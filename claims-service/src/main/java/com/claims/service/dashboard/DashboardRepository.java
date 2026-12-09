package com.claims.service.dashboard;

import com.claims.service.claim.entity.Claim;

import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface DashboardRepository
        extends Repository<Claim, UUID> {

    // =============================================
    // QUERY RESULT PROJECTIONS
    // =============================================

    interface StatusCount {

        String getStatus();

        Long getClaimCount();
    }


    interface SummaryMetrics {

        Long getUnassignedClaims();

        BigDecimal getAverageSettlementDays();
    }


    interface WorkloadMetrics {

        UUID getOfficerId();

        String getOfficerName();

        String getMarket();

        Long getTotalAssigned();

        Long getActiveClaims();

        Long getUnderReview();

        Long getAwaitingInformation();

        Long getAwaitingSettlement();

        Long getSettledClaims();

        Long getRejectedClaims();

        Long getClosedClaims();
    }


    interface LiabilityMetrics {

        String getMarket();

        String getCurrency();

        Long getOutstandingClaims();

        BigDecimal getEstimatedOutstanding();

        BigDecimal getApprovedOutstanding();

        BigDecimal getTotalOutstanding();
    }


    // =============================================
    // 1. CLAIM STATUS DISTRIBUTION
    // =============================================

    @Query(
        value = """
            SELECT
                c.status AS status,
                COUNT(*) AS "claimCount"
            FROM claims c
            WHERE (
                CAST(:market AS TEXT) IS NULL
                OR c.market = :market
            )
            GROUP BY c.status
            """,
        nativeQuery = true
    )
    List<StatusCount> countClaimsByStatus(
        @Param("market") String market
    );


    // =============================================
    // 2. ADDITIONAL SUMMARY METRICS
    // =============================================

    @Query(
        value = """
            SELECT

                COUNT(*) FILTER (
                    WHERE c.status = 'SUBMITTED'
                    AND c.assigned_officer_id IS NULL
                ) AS "unassignedClaims",

                ROUND(
                    AVG(
                        EXTRACT(
                            EPOCH FROM
                            (c.settled_at - c.created_at)
                        ) / 86400.0
                    ) FILTER (
                        WHERE c.status = 'SETTLED'
                        AND c.settled_at IS NOT NULL
                    ),
                    2
                ) AS "averageSettlementDays"

            FROM claims c

            WHERE (
                CAST(:market AS TEXT) IS NULL
                OR c.market = :market
            )
            """,
        nativeQuery = true
    )
    SummaryMetrics getSummaryMetrics(
        @Param("market") String market
    );


    // =============================================
    // 3. OFFICER WORKLOAD
    // =============================================

    @Query(
        value = """
            SELECT

                u.id AS "officerId",

                u.name AS "officerName",

                u.market AS market,

                COUNT(c.id) AS "totalAssigned",

                COUNT(c.id) FILTER (
                    WHERE c.status IN (
                        'UNDER_REVIEW',
                        'INFO_REQUIRED',
                        'APPROVED'
                    )
                ) AS "activeClaims",

                COUNT(c.id) FILTER (
                    WHERE c.status = 'UNDER_REVIEW'
                ) AS "underReview",

                COUNT(c.id) FILTER (
                    WHERE c.status = 'INFO_REQUIRED'
                ) AS "awaitingInformation",

                COUNT(c.id) FILTER (
                    WHERE c.status = 'APPROVED'
                ) AS "awaitingSettlement",

                COUNT(c.id) FILTER (
                    WHERE c.status = 'SETTLED'
                ) AS "settledClaims",

                COUNT(c.id) FILTER (
                    WHERE c.status = 'REJECTED'
                ) AS "rejectedClaims",

                COUNT(c.id) FILTER (
                    WHERE c.status IN (
                        'SETTLED',
                        'REJECTED'
                    )
                ) AS "closedClaims"

            FROM users u

            LEFT JOIN claims c
                ON c.assigned_officer_id = u.id
                AND c.market = u.market

            WHERE u.role = 'OFFICER'

            AND (
                CAST(:market AS TEXT) IS NULL
                OR u.market = :market
            )

            GROUP BY u.id, u.name, u.market

            ORDER BY
                "activeClaims" DESC,
                u.name ASC,
                u.id ASC
            """,
        nativeQuery = true
    )
    List<WorkloadMetrics> getOfficerWorkload(
        @Param("market") String market
    );


    // =============================================
    // 4. OUTSTANDING FINANCIAL LIABILITY
    // =============================================

    @Query(
        value = """
            SELECT

                c.market AS market,

                c.currency AS currency,

                COUNT(*) FILTER (
                    WHERE c.status IN (
                        'SUBMITTED',
                        'UNDER_REVIEW',
                        'INFO_REQUIRED',
                        'APPROVED'
                    )
                ) AS "outstandingClaims",

                SUM(
                    CASE
                        WHEN c.status IN (
                            'SUBMITTED',
                            'UNDER_REVIEW',
                            'INFO_REQUIRED'
                        )
                        THEN c.estimated_liability
                        ELSE 0
                    END
                ) AS "estimatedOutstanding",

                SUM(
                    CASE
                        WHEN c.status = 'APPROVED'
                        THEN c.approved_amount
                        ELSE 0
                    END
                ) AS "approvedOutstanding",

                SUM(
                    CASE
                        WHEN c.status = 'APPROVED'
                            THEN c.approved_amount

                        WHEN c.status IN (
                            'SUBMITTED',
                            'UNDER_REVIEW',
                            'INFO_REQUIRED'
                        )
                            THEN c.estimated_liability

                        ELSE 0
                    END
                ) AS "totalOutstanding"

            FROM claims c

            WHERE (
                CAST(:market AS TEXT) IS NULL
                OR c.market = :market
            )

            GROUP BY c.market, c.currency

            ORDER BY c.market, c.currency
            """,
        nativeQuery = true
    )
    List<LiabilityMetrics> getOutstandingLiability(
        @Param("market") String market
    );
}