package com.claims.service.claim.service;

import com.claims.service.auth.CurrentUserService;
import com.claims.service.claim.dto.ClaimResponse;
import com.claims.service.claim.dto.PageResponse;
import com.claims.service.claim.entity.Claim;
import com.claims.service.claim.entity.ClaimStatus;
import com.claims.service.claim.repository.ClaimRepository;
import com.claims.service.user.Role;
import com.claims.service.user.User;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StaffClaimService {

    private final ClaimRepository claimRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('OFFICER', 'MANAGER')")
    public PageResponse<ClaimResponse> getClaims(
            ClaimStatus status,
            String market,
            boolean unassignedOnly,
            boolean assignedToMe,
            Pageable pageable) {

        User user = currentUserService.getCurrentUser();

        Page<Claim> claims;

        if (unassignedOnly && assignedToMe) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Conflicting claim filters"
            );
        }

        if (unassignedOnly
                && status != null
                && status != ClaimStatus.SUBMITTED) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unassigned claims must be SUBMITTED"
            );
        }

        if (user.getRole() == Role.OFFICER) {

            // Officer cannot override their assigned market

            if (market != null
                    && !market.equals(user.getMarket())) {

                throw new AccessDeniedException(
                    "Cannot access another market"
                );
            }

            String effectiveMarket = user.getMarket();

            if (assignedToMe) {

                if (status != null) {

                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Combined assignment and status filter "
                        + "is not supported"
                    );
                }

                claims = claimRepository
                    .findByMarketAndAssignedOfficer_Id(
                        effectiveMarket,
                        user.getId(),
                        pageable
                    );

            } else if (unassignedOnly) {

                claims = claimRepository
                    .findByMarketAndStatusAndAssignedOfficerIsNull(
                        effectiveMarket,
                        ClaimStatus.SUBMITTED,
                        pageable
                    );

            } else if (status != null) {

                claims = claimRepository
                    .findByMarketAndStatus(
                        effectiveMarket,
                        status,
                        pageable
                    );

            } else {

                claims = claimRepository.findByMarket(
                    effectiveMarket,
                    pageable
                );
            }

        } else {

            // Managers have cross-market read-only access

            if (assignedToMe) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Managers do not have assigned claims"
                );
            }

            if (market != null) {

                if (unassignedOnly) {

                    claims = claimRepository
                        .findByMarketAndStatusAndAssignedOfficerIsNull(
                            market,
                            ClaimStatus.SUBMITTED,
                            pageable
                        );

                } else if (status != null) {

                    claims = claimRepository
                        .findByMarketAndStatus(
                            market,
                            status,
                            pageable
                        );

                } else {

                    claims = claimRepository.findByMarket(
                        market,
                        pageable
                    );
                }

            } else if (unassignedOnly) {

                claims = claimRepository
                    .findByStatusAndAssignedOfficerIsNull(
                        ClaimStatus.SUBMITTED,
                        pageable
                    );

            } else if (status != null) {

                claims = claimRepository.findByStatus(
                    status,
                    pageable
                );

            } else {

                claims = claimRepository.findAll(pageable);
            }
        }

        return PageResponse.from(
            claims.map(ClaimResponse::from)
        );
    }
}