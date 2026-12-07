package com.example.backend.auth.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        String username,
        String fullName,
        String role,
        Long companyId,
        String companyName) {
}