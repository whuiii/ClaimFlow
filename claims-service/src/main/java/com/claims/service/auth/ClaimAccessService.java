package com.claims.service.auth;

import com.claims.service.claim.entity.Claim;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class ClaimAccessService {

    public void validateReadAccess(User user, Claim claim) {

        switch (user.getRole()) {

            case CLAIMANT -> {
                if (!claim.getPolicy()
                          .getClaimant()
                          .getId()
                          .equals(user.getId())) {

                    throw new AccessDeniedException(
                        "You cannot access this claim"
                    );
                }
            }

            case OFFICER -> {
                validateMarketAccess(user, claim);
            }

            case MANAGER -> {
                // Managers have cross-market read access.
            }

            default -> throw new AccessDeniedException(
                "Access denied"
            );
        }
    }

    public void validateMarketAccess(User user, Claim claim) {

        if (!user.getMarket().equals(claim.getMarket())) {

            throw new AccessDeniedException(
                "You cannot access claims from another market"
            );
        }
    }

    public void validateOfficerAccess(User user, Claim claim) {

        if (user.getRole() != Role.OFFICER) {

            throw new AccessDeniedException(
                "Only officers can process claims"
            );
        }

        validateMarketAccess(user, claim);
    }

    public void validateAssignedOfficer(User user, Claim claim) {

        validateOfficerAccess(user, claim);

        if (claim.getAssignedOfficer() == null
                || !claim.getAssignedOfficer()
                         .getId()
                         .equals(user.getId())) {

            throw new AccessDeniedException(
                "This claim is not assigned to you"
            );
        }
    }
}