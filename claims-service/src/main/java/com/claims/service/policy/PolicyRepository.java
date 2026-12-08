package com.claims.service.policy;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PolicyRepository
        extends JpaRepository<Policy, UUID> {

    List<Policy> findByClaimantId(UUID claimantId);

    Optional<Policy> findByPolicyNumber(
        String policyNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Policy p WHERE p.id = :id")
Optional<Policy> findByIdForUpdate(
    @Param("id") UUID id
);
}