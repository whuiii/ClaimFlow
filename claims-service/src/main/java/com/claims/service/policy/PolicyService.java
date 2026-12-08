package com.claims.service.policy;

import com.claims.service.auth.CurrentUserService;
import com.claims.service.user.User;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CLAIMANT')")
    public List<PolicyResponse> getMyPolicies() {

        User user = currentUserService.getCurrentUser();

        return policyRepository
            .findByClaimantId(user.getId())
            .stream()
            .map(PolicyResponse::from)
            .toList();
    }
}