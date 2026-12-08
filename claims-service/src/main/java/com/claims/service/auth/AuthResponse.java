package com.claims.service.auth;

import com.claims.service.user.Role;

import java.util.UUID;

public record AuthResponse(
    UUID id,
    String name,
    String email,
    Role role,
    String market
) {
}