package com.MaxSystem.MaxSystem.DTO;

public record JwtResponse(
        String accessToken,
        String refreshToken,
        long expiresAtEpochMillis,
        String rol
) {}
