package com.claims.service.claim.dto;

import jakarta.validation.constraints.*;

public record ClaimMessageRequest(

    @NotBlank
    @Size(max = 3000)
    String message

) {
}