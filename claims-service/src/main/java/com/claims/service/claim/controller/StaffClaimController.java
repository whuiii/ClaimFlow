package com.claims.service.claim.controller;

import com.claims.service.claim.dto.ClaimResponse;
import com.claims.service.claim.dto.PageResponse;
import com.claims.service.claim.entity.ClaimStatus;
import com.claims.service.claim.service.StaffClaimService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff/claims")
@RequiredArgsConstructor
public class StaffClaimController {

    private final StaffClaimService staffClaimService;

    @GetMapping
    public PageResponse<ClaimResponse> getClaims(

            @RequestParam(required = false)
            ClaimStatus status,

            @RequestParam(required = false)
            String market,

            @RequestParam(defaultValue = "false")
            boolean unassignedOnly,

            @RequestParam(defaultValue = "false")
            boolean assignedToMe,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        Pageable pageable = PageRequest.of(
            Math.max(page, 0),
            Math.min(Math.max(size, 1), 100),
            Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
            )
        );

        return staffClaimService.getClaims(
            status,
            market,
            unassignedOnly,
            assignedToMe,
            pageable
        );
    }
}