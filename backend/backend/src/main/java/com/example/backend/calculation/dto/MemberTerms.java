package com.example.backend.calculation.dto;

public record MemberTerms(long sumInsuredPaise , Long roomLimitPaise, int coPayPercent, long balancePaise) {
	public MemberTerms {
		if(sumInsuredPaise <= 0) {
			throw new IllegalArgumentException("Sum insured cannot be negative");
		}
		if(roomLimitPaise <= 0 && roomLimitPaise != null) {
			throw new IllegalArgumentException("Room limit cannot be negative");
		}
		if(coPayPercent < 0 || coPayPercent > 100) {
			throw new IllegalArgumentException("Co-pay percentage must be between 0 and 100");
		}
		if(balancePaise < 0) {
			throw new IllegalArgumentException("Balance cannot be negative");
		}
	}
}
