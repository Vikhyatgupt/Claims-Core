package com.example.backend.calculation.dto;

public record LineResult(String description, BillCategory category, long billedPaise, long deductedPaise, DeductionReason reason, long admissiblePaise, String explanation) {

}
