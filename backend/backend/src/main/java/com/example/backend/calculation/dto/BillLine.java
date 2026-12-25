package com.example.backend.calculation.dto;

public record BillLine(String description, BillCategory category, long billedPaise, long ratePerDayPaise, int days, boolean nonPayable) {
	
	public BillLine {
		if(category == null) {
			throw new IllegalArgumentException("Bill category cannot be null");
		}
		if(billedPaise < 0) {
			throw new IllegalArgumentException("Billed amount cannot be negative");
		}
		if(description == null || description.isBlank()) {
			throw new IllegalArgumentException("Description cannot be null or blank");
		}
		if(category.isRoomRent()) {
			if(ratePerDayPaise <= 0 || days <= 0) {
				throw new IllegalArgumentException("Room and ICU lines need a daily rate and number of days");
			}
			if(Math.multiplyExact(ratePerDayPaise, (long) days) != billedPaise) {
				throw new IllegalArgumentException("Room and ICU billed amount must equal rate x days");
			}
		} else if(ratePerDayPaise != 0 || days != 0) {
			throw new IllegalArgumentException("Only room and ICU lines have a daily rate and days");
		}
	}
	
	public static BillLine of(String description, BillCategory category, long billedPaise) {
		return new BillLine(description, category, billedPaise, 0, 0, false);
	}
	
	public static BillLine nonPayable(String description, BillCategory category, long billedPaise) {
		return new BillLine(description, category, billedPaise, 0, 0, true);
	}
	
	public static BillLine roomRent(String description,  BillCategory category, long ratePerDayPaise, int days) {
		return new BillLine(description, category, Math.multiplyExact(ratePerDayPaise, (long) days), ratePerDayPaise, days, false);
	}
	
}
