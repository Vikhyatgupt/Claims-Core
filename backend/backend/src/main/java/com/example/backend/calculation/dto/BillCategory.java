package com.example.backend.calculation.dto;

public enum BillCategory {
	ROOM, ICU, PROFESSIONAL_FEES, INVESTIGATIONS, PHARMACY, CONSUMABLES, OTHERS;
	
	public boolean isRoomRent() {
		return this == ROOM || this == ICU;
	}
}
