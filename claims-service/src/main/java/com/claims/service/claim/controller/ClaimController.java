package com.claims.service.claim.controller;

import com.claims.service.claim.dto.*;
import com.claims.service.claim.service.ClaimService;
import com.claims.service.claim.service.ClaimLifecycleService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;
    private final ClaimLifecycleService claimLifecycleService;

    @PostMapping
public ResponseEntity<ClaimResponse> createClaim(

        @RequestHeader("Idempotency-Key")
        UUID idempotencyKey,

        @Valid @RequestBody
        CreateClaimRequest request) {

    ClaimResponse response =
        claimService.createClaim(
            request,
            idempotencyKey
        );

    return ResponseEntity
        .created(
            URI.create("/api/claims/" + response.id())
        )
        .body(response);
}

    @GetMapping("/my")
    public PageResponse<ClaimResponse> getMyClaims(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        int safePage = Math.max(page, 0);

        int safeSize = Math.min(
            Math.max(size, 1),
            100
        );

        Pageable pageable = PageRequest.of(
            safePage,
            safeSize,
            Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
            )
        );

        return claimService.getMyClaims(pageable);
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(
            @PathVariable UUID id) {

        return claimService.getClaim(id);
    }

    @GetMapping("/{id}/history")
    public List<ClaimHistoryResponse> getClaimHistory(
            @PathVariable UUID id) {

        return claimService.getClaimHistory(id);
    }

        // Assign claim to authenticated officer

    @PostMapping("/{id}/assign")
    public ClaimResponse assignClaim(
            @PathVariable UUID id) {

        return claimLifecycleService.assignClaim(id);
    }


    // Update claim assessment

    @PatchMapping("/{id}/assessment")
    public ClaimResponse updateAssessment(
            @PathVariable UUID id,
            @Valid @RequestBody AssessmentRequest request) {

        return claimLifecycleService.updateAssessment(
            id,
            request
        );
    }


    // Request additional information

    @PostMapping("/{id}/request-info")
    public ClaimResponse requestInformation(
            @PathVariable UUID id,
            @Valid @RequestBody ClaimMessageRequest request) {

        return claimLifecycleService.requestInformation(
            id,
            request
        );
    }


    // Claimant responds to information request

    @PostMapping("/{id}/respond-info")
    public ClaimResponse respondInformation(
            @PathVariable UUID id,
            @Valid @RequestBody ClaimMessageRequest request) {

        return claimLifecycleService.respondInformation(
            id,
            request
        );
    }


    // Approve claim

    @PostMapping("/{id}/approve")
    public ClaimResponse approveClaim(
            @PathVariable UUID id,
            @Valid @RequestBody ApproveClaimRequest request) {

        return claimLifecycleService.approveClaim(
            id,
            request
        );
    }


    // Reject claim

    @PostMapping("/{id}/reject")
    public ClaimResponse rejectClaim(
            @PathVariable UUID id,
            @Valid @RequestBody RejectClaimRequest request) {

        return claimLifecycleService.rejectClaim(
            id,
            request
        );
    }


    // Record claim settlement

    @PostMapping("/{id}/settle")
    public ClaimResponse settleClaim(
            @PathVariable UUID id) {

        return claimLifecycleService.settleClaim(id);
    }


    // Retrieve communication history

    @GetMapping("/{id}/messages")
    public List<ClaimMessageResponse> getMessages(
            @PathVariable UUID id) {

        return claimLifecycleService.getMessages(id);
    }
}