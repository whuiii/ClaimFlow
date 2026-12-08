package com.claims.service.config;

import com.claims.service.user.User;
import com.claims.service.user.Role;
import com.claims.service.user.UserRepository;

import com.claims.service.policy.Policy;
import com.claims.service.policy.PolicyRepository;
import com.claims.service.claim.entity.ClaimType;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PolicyRepository policyRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {

        User claimant1 = createUser(
            "Alice Tan",
            "alice@claimflow.test",
            Role.CLAIMANT,
            "MY"
        );

        User claimant2 = createUser(
            "Bob Lee",
            "bob@claimflow.test",
            Role.CLAIMANT,
            "SG"
        );

        createUser(
            "Officer One",
            "officer1@claimflow.test",
            Role.OFFICER,
            "MY"
        );

        createUser(
            "Officer Two",
            "officer2@claimflow.test",
            Role.OFFICER,
            "SG"
        );

        createUser(
            "Claims Manager",
            "manager@claimflow.test",
            Role.MANAGER,
            "MY"
        );

        createPolicy(
            "POL-MY-001",
            claimant1,
            ClaimType.MOTOR,
            "50000.00",
            "MYR",
            "MY"
        );

        createPolicy(
            "POL-MY-002",
            claimant1,
            ClaimType.PROPERTY,
            "150000.00",
            "MYR",
            "MY"
        );

        createPolicy(
            "POL-SG-001",
            claimant2,
            ClaimType.MOTOR,
            "80000.00",
            "SGD",
            "SG"
        );
    }

    private User createUser(
            String name,
            String email,
            Role role,
            String market) {

        return userRepository.findByEmail(email)
            .orElseGet(() -> {

                User user = new User();

                user.setName(name);
                user.setEmail(email);

                user.setPasswordHash(
                    passwordEncoder.encode("Demo1234!")
                );

                user.setRole(role);
                user.setMarket(market);

                return userRepository.save(user);
            });
    }

    private void createPolicy(
            String policyNumber,
            User claimant,
            ClaimType type,
            String coverage,
            String currency,
            String market) {

        if (policyRepository
                .findByPolicyNumber(policyNumber)
                .isPresent()) {
            return;
        }

        Policy policy = new Policy();

        policy.setPolicyNumber(policyNumber);
        policy.setClaimant(claimant);
        policy.setPolicyType(type);

        policy.setCoverageLimit(
            new BigDecimal(coverage)
        );

        policy.setCurrency(currency);
        policy.setMarket(market);

        policy.setStartDate(
            LocalDate.now().minusMonths(6)
        );

        policy.setEndDate(
            LocalDate.now().plusMonths(6)
        );

        policy.setActive(true);

        policyRepository.save(policy);
    }
}