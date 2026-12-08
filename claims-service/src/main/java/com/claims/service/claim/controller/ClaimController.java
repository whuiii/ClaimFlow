package com.claims.service.claim.controller;

import com.claims.service.claim.dto.*;
import com.claims.service.claim.service.ClaimService;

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
}