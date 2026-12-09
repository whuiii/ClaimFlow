package com.claims.service.dashboard;

import com.claims.service.auth.CurrentUserService;
import com.claims.service.claim.entity.ClaimStatus;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private DashboardRepository dashboardRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private DashboardService dashboardService;

    private User officer;

    @BeforeEach
    void setUp() {

        officer = new User();

        officer.setId(UUID.randomUUID());
        officer.setRole(Role.OFFICER);
        officer.setMarket("MY");

        when(currentUserService.getCurrentUser())
            .thenReturn(officer);
    }

   @Test
void shouldCalculateCorrectClaimSummary() {

    // Arrange: prepare mock projection objects first

    List<DashboardRepository.StatusCount> statusRows =
        List.of(
            statusCount("SUBMITTED", 2L),
            statusCount("UNDER_REVIEW", 3L),
            statusCount("APPROVED", 1L),
            statusCount("SETTLED", 3L),
            statusCount("REJECTED", 1L)
        );

    // Stub repository after all projection mocks are ready

    when(dashboardRepository.countClaimsByStatus("MY"))
        .thenReturn(statusRows);

    var metrics = mock(
        DashboardRepository.SummaryMetrics.class
    );

    when(metrics.getUnassignedClaims())
        .thenReturn(2L);

    when(metrics.getAverageSettlementDays())
        .thenReturn(new BigDecimal("2.50"));

    when(dashboardRepository.getSummaryMetrics("MY"))
        .thenReturn(metrics);

    // Act

    var result = dashboardService.getSummary(null);

    // Assert

    assertEquals("MY", result.market());

    assertEquals(10L, result.totalClaims());

    assertEquals(6L, result.openClaims());

    assertEquals(4L, result.closedClaims());

    assertEquals(2L, result.unassignedClaims());

    assertEquals(
        new BigDecimal("40.00"),
        result.closedClaimRate()
    );

    assertEquals(
        new BigDecimal("2.50"),
        result.averageSettlementDays()
    );

    assertEquals(
        0L,
        result.claimsByStatus()
            .get(ClaimStatus.INFO_REQUIRED)
            .longValue()
    );
}

    @Test
    void shouldRejectOfficerCrossMarketDashboardAccess() {

        assertThrows(
            AccessDeniedException.class,
            () -> dashboardService.getSummary("SG")
        );

        verifyNoInteractions(dashboardRepository);
    }

    @Test
    void shouldAllowManagerToViewAllMarkets() {

        officer.setRole(Role.MANAGER);

        when(dashboardRepository.getOfficerWorkload(null))
            .thenReturn(List.of());

        dashboardService.getWorkload(null);

        verify(dashboardRepository)
            .getOfficerWorkload(null);
    }

    @Test
    void shouldKeepLiabilityCurrenciesSeparate() {

        officer.setRole(Role.MANAGER);

        var malaysia = mock(
            DashboardRepository.LiabilityMetrics.class
        );

        when(malaysia.getMarket()).thenReturn("MY");
        when(malaysia.getCurrency()).thenReturn("MYR");
        when(malaysia.getOutstandingClaims()).thenReturn(2L);

        when(malaysia.getEstimatedOutstanding())
            .thenReturn(new BigDecimal("8000"));

        when(malaysia.getApprovedOutstanding())
            .thenReturn(new BigDecimal("2000"));

        when(malaysia.getTotalOutstanding())
            .thenReturn(new BigDecimal("10000"));

        var singapore = mock(
            DashboardRepository.LiabilityMetrics.class
        );

        when(singapore.getMarket()).thenReturn("SG");
        when(singapore.getCurrency()).thenReturn("SGD");
        when(singapore.getOutstandingClaims()).thenReturn(1L);

        when(singapore.getEstimatedOutstanding())
            .thenReturn(new BigDecimal("5000"));

        when(singapore.getApprovedOutstanding())
            .thenReturn(BigDecimal.ZERO);

        when(singapore.getTotalOutstanding())
            .thenReturn(new BigDecimal("5000"));

        when(dashboardRepository.getOutstandingLiability(null))
            .thenReturn(List.of(malaysia, singapore));

        var result = dashboardService.getLiability(null);

        assertEquals(2, result.size());

        assertEquals("MYR", result.get(0).currency());

        assertEquals(
            new BigDecimal("10000"),
            result.get(0).totalOutstanding()
        );

        assertEquals("SGD", result.get(1).currency());

        assertEquals(
            new BigDecimal("5000"),
            result.get(1).totalOutstanding()
        );
    }

    private DashboardRepository.StatusCount statusCount(
            String status,
            Long count) {

        var row = mock(
            DashboardRepository.StatusCount.class
        );

        when(row.getStatus()).thenReturn(status);

        when(row.getClaimCount()).thenReturn(count);

        return row;
    }
}