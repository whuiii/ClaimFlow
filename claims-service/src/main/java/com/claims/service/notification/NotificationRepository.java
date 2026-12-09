package com.claims.service.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository
        extends JpaRepository<Notification, UUID> {

    Page<Notification> findByRecipientId(
        UUID recipientId,
        Pageable pageable
    );

    Optional<Notification> findByIdAndRecipientId(
        UUID id,
        UUID recipientId
    );

    long countByRecipientIdAndReadFlagFalse(
        UUID recipientId
    );

    @Modifying
    @Query(
        value = """
            INSERT INTO notifications (
                id,
                event_id,
                recipient_id,
                claim_id,
                title,
                message,
                read_flag,
                created_at
            )
            VALUES (
                :id,
                :eventId,
                :recipientId,
                :claimId,
                :title,
                :message,
                false,
                :createdAt
            )
            ON CONFLICT (event_id) DO NOTHING
            """,
        nativeQuery = true
    )
    int insertIfAbsent(

        @Param("id") UUID id,

        @Param("eventId") UUID eventId,

        @Param("recipientId") UUID recipientId,

        @Param("claimId") UUID claimId,

        @Param("title") String title,

        @Param("message") String message,

        @Param("createdAt") Instant createdAt
    );
}