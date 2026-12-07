package com.example.backend.claim.dto;

import java.util.List;

public record ClaimListResponse(
        Long companyId,
        String companyName,
        long total,
        int page,
        int size,
        List<ClaimSummary> items) {
}