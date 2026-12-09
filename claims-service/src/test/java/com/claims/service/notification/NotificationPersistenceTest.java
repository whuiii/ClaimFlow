package com.claims.service.notification;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class NotificationPersistenceTest {

    @Autowired
    private NotificationRepository repository;

    @Test
    void shouldPersistOnlyOneNotificationForSameEventId() {

        UUID eventId = UUID.randomUUID();

        UUID recipientId = UUID.randomUUID();

        UUID claimId = UUID.randomUUID();

        Instant createdAt = Instant.now();

        int firstInsert = repository.insertIfAbsent(
            UUID.randomUUID(),
            eventId,
            recipientId,
            claimId,
            "Test notification",
            "Integration testing",
            createdAt
        );

        int duplicateInsert = repository.insertIfAbsent(
            UUID.randomUUID(),
            eventId,
            recipientId,
            claimId,
            "Test notification",
            "Integration testing",
            createdAt
        );

        assertEquals(1, firstInsert);

        assertEquals(0, duplicateInsert);

        long notificationCount = repository.findAll()
            .stream()
            .filter(notification ->
                eventId.equals(notification.getEventId())
            )
            .count();

        assertEquals(1L, notificationCount);
    }
}