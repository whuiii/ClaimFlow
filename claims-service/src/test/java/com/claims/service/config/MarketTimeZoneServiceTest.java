package com.claims.service.config;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class MarketTimeZoneServiceTest {

    @Test
    void shouldUseMarketDateInsteadOfUtcDate() {

        // Arrange: simulate a specific UTC time

        Clock fixedClock = Clock.fixed(
            Instant.parse("2026-12-08T16:30:00Z"),
            ZoneOffset.UTC
        );

        MarketTimeZoneService service =
            new MarketTimeZoneService(fixedClock);

        LocalDate incidentDate =
            LocalDate.of(2026, 12, 9);

        // Act

        LocalDate serverToday =
            LocalDate.now(fixedClock);

        LocalDate marketToday =
            service.today("MY");

        // Assert

        assertEquals(
            LocalDate.of(2026, 12, 8),
            serverToday
        );

        assertEquals(
            LocalDate.of(2026, 12, 9),
            marketToday
        );

        // Previous validation would reject the incident date

        assertTrue(
            incidentDate.isAfter(serverToday)
        );

        // New validation correctly accepts the incident date

        assertFalse(
            incidentDate.isAfter(marketToday)
        );
    }
}