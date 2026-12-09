package com.claims.service.claim.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ApproveClaimRequest(

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 17, fraction = 2)
    BigDecimal approvedAmount,

    @NotBlank
    @Size(max = 2000)
    String remarks

) {
}