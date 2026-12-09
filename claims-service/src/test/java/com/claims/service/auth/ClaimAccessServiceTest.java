package com.claims.service.auth;

import com.claims.service.claim.entity.Claim;
import com.claims.service.policy.Policy;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.access.AccessDeniedException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ClaimAccessServiceTest {

    private ClaimAccessService service;

    private User claimant;
    private User anotherClaimant;
    private User officerMY;
    private User officerSG;
    private User manager;

    private Claim claim;

    @BeforeEach
    void setUp() {

        service = new ClaimAccessService();

        claimant = createUser(Role.CLAIMANT, "MY");

        anotherClaimant =
            createUser(Role.CLAIMANT, "MY");

        officerMY = createUser(Role.OFFICER, "MY");

        officerSG = createUser(Role.OFFICER, "SG");

        manager = createUser(Role.MANAGER, "MY");

        Policy policy = new Policy();

        policy.setClaimant(claimant);
        policy.setMarket("MY");

        claim = new Claim();

        claim.setPolicy(policy);
        claim.setMarket("MY");
        claim.setAssignedOfficer(officerMY);
    }

    @Test
    void claimantCanAccessOwnClaim() {

        assertDoesNotThrow(() ->
            service.validateReadAccess(claimant, claim)
        );
    }

    @Test
    void claimantCannotAccessAnotherClaimantsClaim() {

        assertThrows(
            AccessDeniedException.class,
            () -> service.validateReadAccess(
                anotherClaimant,
                claim
            )
        );
    }

    @Test
    void officerCanAccessClaimInOwnMarket() {

        assertDoesNotThrow(() ->
            service.validateReadAccess(officerMY, claim)
        );
    }

    @Test
    void officerCannotAccessClaimInAnotherMarket() {

        assertThrows(
            AccessDeniedException.class,
            () -> service.validateReadAccess(
                officerSG,
                claim
            )
        );
    }

    @Test
    void managerCanReadClaimsAcrossMarkets() {

        claim.setMarket("SG");

        assertDoesNotThrow(() ->
            service.validateReadAccess(manager, claim)
        );
    }

    @Test
    void unassignedOfficerCannotModifyClaim() {

        User anotherOfficer =
            createUser(Role.OFFICER, "MY");

        assertThrows(
            AccessDeniedException.class,
            () -> service.validateAssignedOfficer(
                anotherOfficer,
                claim
            )
        );
    }

    @Test
    void assignedOfficerCanModifyClaim() {

        assertDoesNotThrow(() ->
            service.validateAssignedOfficer(
                officerMY,
                claim
            )
        );
    }

    @Test
    void managerCannotPerformOfficerOperation() {

        assertThrows(
            AccessDeniedException.class,
            () -> service.validateOfficerAccess(
                manager,
                claim
            )
        );
    }

    private User createUser(Role role, String market) {

        User user = new User();

        user.setId(UUID.randomUUID());
        user.setRole(role);
        user.setMarket(market);

        return user;
    }
}