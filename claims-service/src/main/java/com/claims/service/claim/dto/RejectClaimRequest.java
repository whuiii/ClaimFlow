package com.claims.service.claim.dto;

import jakarta.validation.constraints.*;

public record RejectClaimRequest(

    @NotBlank
    @Size(max = 2000)
    String reason

) {
}