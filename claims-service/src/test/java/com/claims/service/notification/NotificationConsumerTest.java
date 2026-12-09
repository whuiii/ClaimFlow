package com.claims.service.notification;

import com.claims.service.claim.entity.ClaimStatus;
import com.claims.service.event.ClaimEvent;
import com.claims.service.event.ClaimEventType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private NotificationConsumer consumer;

    @Test
    void shouldProcessClaimApprovedEvent() throws Exception {

        UUID eventId = UUID.randomUUID();

        UUID claimId = UUID.randomUUID();

        UUID recipientId = UUID.randomUUID();

        Instant occurredAt =
            Instant.parse("2026-12-09T02:00:00Z");

        ClaimEvent event = new ClaimEvent(
            eventId,
            ClaimEventType.CLAIM_APPROVED,
            claimId,
            "TEST-CLM-001",
            recipientId,
            ClaimStatus.APPROVED,
            occurredAt.toString(),
            1
        );

        String payload = "test-event";

        when(objectMapper.readValue(
            payload,
            ClaimEvent.class
        )).thenReturn(event);

        when(notificationRepository.insertIfAbsent(
            any(UUID.class),
            eq(eventId),
            eq(recipientId),
            eq(claimId),
            eq("Claim approved"),
            anyString(),
            eq(occurredAt)
        )).thenReturn(1);

        consumer.consume(payload);

        verify(notificationRepository).insertIfAbsent(
            any(UUID.class),
            eq(eventId),
            eq(recipientId),
            eq(claimId),
            eq("Claim approved"),
            eq("Your claim TEST-CLM-001 has been approved."),
            eq(occurredAt)
        );
    }

    @Test
    void shouldHandleDuplicateEventWithoutFailure()
            throws Exception {

        ClaimEvent event = new ClaimEvent(
            UUID.randomUUID(),
            ClaimEventType.CLAIM_APPROVED,
            UUID.randomUUID(),
            "TEST-CLM-002",
            UUID.randomUUID(),
            ClaimStatus.APPROVED,
            "2026-12-09T02:00:00Z",
            1
        );

        when(objectMapper.readValue(
            "duplicate-event",
            ClaimEvent.class
        )).thenReturn(event);

        when(notificationRepository.insertIfAbsent(
            any(UUID.class),
            eq(event.eventId()),
            eq(event.recipientId()),
            eq(event.claimId()),
            anyString(),
            anyString(),
            any(Instant.class)
        )).thenReturn(1, 0);

        assertDoesNotThrow(() -> {
            consumer.consume("duplicate-event");
            consumer.consume("duplicate-event");
        });

        verify(notificationRepository, times(2))
            .insertIfAbsent(
                any(UUID.class),
                eq(event.eventId()),
                eq(event.recipientId()),
                eq(event.claimId()),
                anyString(),
                anyString(),
                any(Instant.class)
            );
    }

    @Test
    void shouldRejectUnsupportedEventSchemaVersion()
            throws Exception {

        ClaimEvent event = new ClaimEvent(
            UUID.randomUUID(),
            ClaimEventType.CLAIM_APPROVED,
            UUID.randomUUID(),
            "TEST-CLM-003",
            UUID.randomUUID(),
            ClaimStatus.APPROVED,
            "2026-12-09T02:00:00Z",
            99
        );

        when(objectMapper.readValue(
            "unsupported-event",
            ClaimEvent.class
        )).thenReturn(event);

        assertThrows(
            IllegalArgumentException.class,
            () -> consumer.consume("unsupported-event")
        );

        verifyNoInteractions(notificationRepository);
    }
}