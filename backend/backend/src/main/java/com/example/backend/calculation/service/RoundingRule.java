package com.example.backend.calculation.service;

public final class RoundingRule {
	
	public static final long PAISE_PER_RUPEE = 100;
	
	private RoundingRule() {
		
	}
	
	public static long divideHalfUp (long numerator, long denominator) {
		if(numerator < 0 || denominator <= 0) {
			throw new IllegalArgumentException("Rounding need a non-negative numerator and a positive denominator");
		}
		
		return Math.addExact(Math.multiplyExact(numerator, 2L), denominator)/ Math.multiplyExact(denominator, 2L);
	}
	
	public static long scaleByRatio (long amountPaise, long numeratorPaise, long denominatorPaise) {
		return divideHalfUp(Math.multiplyExact(amountPaise, numeratorPaise), denominatorPaise);
	}
	
	public static long percentOfToPaise(long amountPaise, int percent) {
		return divideHalfUp(Math.multiplyExact(amountPaise, (long) percent), 100L);
	}
	
	public static long coPayToWholeRupee(long admissiblePaise, int percent) {
		long rupees = divideHalfUp(Math.multiplyExact(admissiblePaise, (long) percent), 10_000L);
		return Math.multiplyExact(rupees, PAISE_PER_RUPEE);
	}

	public static long divideHalfUp(int numerator, int denominator) {
		if(numerator < 0 || denominator <= 0) {
			throw new IllegalArgumentException("Rounding need a non-negative numerator and a positive denominator");
		}
		
		return Math.addExact(Math.multiplyExact(numerator, 2L), denominator)/ Math.multiplyExact(denominator, 2L);
	}
	
}
