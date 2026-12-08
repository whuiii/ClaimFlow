package com.claims.service.claim.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateClaimRequest(

    @NotNull
    UUID policyId,

    @NotNull
    @PastOrPresent
    LocalDate incidentDate,

    @NotBlank
    @Size(max = 3000)
    String description,

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 17, fraction = 2)
    BigDecimal claimedAmount

) {
}