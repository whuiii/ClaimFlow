package com.claims.service.claim.entity;

import com.claims.service.user.User;
import com.claims.service.policy.Policy;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
    name = "claims",

    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_claim_policy_idempotency",
            columnNames = {
                "policy_id",
                "idempotency_key"
            }
        )
    },

    indexes = {
        @Index(
            name = "idx_claim_policy",
            columnList = "policy_id"
        ),
        @Index(
            name = "idx_claim_assigned_officer",
            columnList = "assigned_officer_id"
        ),
        @Index(
            name = "idx_claim_market_status",
            columnList = "market, status"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String claimNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_officer_id")
    private User assignedOfficer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType claimType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status = ClaimStatus.SUBMITTED;

    @Column(nullable = false)
    private String market;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private LocalDate incidentDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal claimedAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedLiability;

    @Column(precision = 19, scale = 2)
    private BigDecimal approvedAmount;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant settledAt;

    @Column(
    name = "idempotency_key",
    updatable = false
)
private UUID idempotencyKey;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}