package com.example.backend.calculation.dto;

import java.util.List;

public record CalculationResult(List<LineResult> lines, long billedTotalPaise, long adminissibleTotalPaise, String RoomRentProportion, int coPayPercent, long coPayPaise, long approvedBeforeCapPaise, long finalApprovedPaise, boolean cappedByBalance, long patientPaysPaise) {
	
}
