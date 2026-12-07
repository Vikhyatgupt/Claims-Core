package com.example.backend.claim.dto;

import java.time.Instant;

public record ClaimSummary(Long id, String claimNumber, String stage, Instant createdAt) {
}