package com.example.backend.calculation.dto;

import java.util.List;

public record CalculationRequest(List<BillLine> lines, MemberTerms terms) {

}
