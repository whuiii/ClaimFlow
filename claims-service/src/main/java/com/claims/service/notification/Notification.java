package com.claims.service.notification;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "notifications",
    indexes = {
        @Index(
            name = "idx_notification_recipient_created",
            columnList = "recipient_id, created_at"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    private UUID id;

    @Column(
        nullable = false,
        unique = true,
        updatable = false
    )
    private UUID eventId;

    @Column(nullable = false, updatable = false)
    private UUID recipientId;

    @Column(nullable = false, updatable = false)
    private UUID claimId;

    @Column(nullable = false)
    private String title;

    @Column(
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String message;

    @Column(nullable = false)
    private boolean readFlag = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}