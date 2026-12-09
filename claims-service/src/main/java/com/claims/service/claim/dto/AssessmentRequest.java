package com.claims.service.claim.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AssessmentRequest(

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 17, fraction = 2)
    BigDecimal estimatedLiability,

    @NotBlank
    @Size(max = 2000)
    String remarks

) {
}