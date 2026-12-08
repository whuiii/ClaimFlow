package com.claims.service.policy;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @GetMapping("/my")
    public List<PolicyResponse> getMyPolicies() {
        return policyService.getMyPolicies();
    }
}