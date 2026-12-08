package com.claims.service.policy;

import com.claims.service.user.User;
import com.claims.service.claim.entity.ClaimType;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
    name = "policies",
    indexes = {
        @Index(
            name = "idx_policy_claimant",
            columnList = "claimant_id"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String policyNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "claimant_id",
        nullable = false,
        updatable = false
    )
    private User claimant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType policyType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal coverageLimit;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private String market;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean active = true;
}