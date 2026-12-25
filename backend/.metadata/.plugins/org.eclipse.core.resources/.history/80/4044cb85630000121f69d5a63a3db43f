package com.example.backend.calculation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.backend.calculation.dto.BillCategory;
import com.example.backend.calculation.dto.BillLine;
import com.example.backend.calculation.dto.CalculationResult;
import com.example.backend.calculation.dto.DeductionReason;
import com.example.backend.calculation.dto.MemberTerms;
import com.example.backend.calculation.service.PayableCalculator;
import java.util.List;
import org.junit.jupiter.api.Test;


class PayableCalculatorTest {

    private final PayableCalculator calculator = new PayableCalculator();

    
    @Test
    void case1_nothingDeducted() {
        CalculationResult r = calculator.calculate(List.of(
                BillLine.roomRent("Room", BillCategory.ROOM, 250_000, 3),
                BillLine.of("Surgeon", BillCategory.PROFESSIONAL_FEES, 2_000_000),
                BillLine.of("Tests", BillCategory.INVESTIGATIONS, 650_000),
                BillLine.of("Medicines", BillCategory.PHARMACY, 420_000),
                BillLine.of("Items", BillCategory.CONSUMABLES, 180_000),
                BillLine.of("Other", BillCategory.OTHERS, 50_000)),
                new MemberTerms(30_000_000, null, 0, 30_000_000));

        assertEquals(4_050_000, r.billedTotalPaise());
        assertEquals(4_050_000, r.adminissibleTotalPaise());
        assertEquals(0, r.coPayPaise());
        assertEquals(4_050_000, r.finalApprovedPaise());
        assertEquals(0, r.patientPaysPaise());
        assertFalse(r.cappedByBalance());
    }

    
    @Test
    void case2_roomRentExcessNonPayableAndCoPay() {
        CalculationResult r = calculator.calculate(List.of(
                BillLine.roomRent("Room", BillCategory.ROOM, 600_000, 3),
                BillLine.of("Surgeon", BillCategory.PROFESSIONAL_FEES, 4_500_000),
                BillLine.of("Tests", BillCategory.INVESTIGATIONS, 1_200_000),
                BillLine.of("Medicines", BillCategory.PHARMACY, 900_000),
                BillLine.of("Items", BillCategory.CONSUMABLES, 350_000),
                BillLine.nonPayable("Admission kit", BillCategory.OTHERS, 80_000)),
                new MemberTerms(50_000_000, 400_000L, 10, 50_000_000));

        assertEquals(1_200_000, r.lines().get(0).admissiblePaise());
        assertEquals(600_000, r.lines().get(0).deductedPaise());
        assertEquals(DeductionReason.ROOM_RENT_EXCESS, r.lines().get(0).reason());
        assertEquals(3_000_000, r.lines().get(1).admissiblePaise());
        assertEquals(800_000, r.lines().get(2).admissiblePaise());
        assertEquals(900_000, r.lines().get(3).admissiblePaise());
        assertEquals(350_000, r.lines().get(4).admissiblePaise());
        assertEquals(0, r.lines().get(5).admissiblePaise());
        assertEquals(DeductionReason.NON_PAYABLE, r.lines().get(5).reason());

        assertEquals(8_830_000, r.billedTotalPaise());
        assertEquals(6_250_000, r.adminissibleTotalPaise());
        assertEquals(625_000, r.coPayPaise());
        assertEquals(5_625_000, r.finalApprovedPaise());
        assertEquals(3_205_000, r.patientPaysPaise());
    }

    
    @Test
    void case3_icuPercentLimitRupeeRoundingAndBalanceCap() {
        CalculationResult r = calculator.calculate(List.of(
                BillLine.roomRent("ICU", BillCategory.ICU, 750_000, 2),
                BillLine.of("Surgeon", BillCategory.PROFESSIONAL_FEES, 1_000_000),
                BillLine.of("Tests", BillCategory.INVESTIGATIONS, 333_300),
                BillLine.of("Medicines", BillCategory.PHARMACY, 400_100)),
                new MemberTerms(30_000_000, null, 20, 2_000_000));

        assertEquals(1_200_000, r.lines().get(0).admissiblePaise());
        assertEquals(800_000, r.lines().get(1).admissiblePaise());
        assertEquals(266_640, r.lines().get(2).admissiblePaise());
        assertEquals(400_100, r.lines().get(3).admissiblePaise());

        assertEquals(3_233_400, r.billedTotalPaise());
        assertEquals(2_666_740, r.adminissibleTotalPaise());
        assertEquals(533_300, r.coPayPaise());
        assertEquals(2_133_440, r.approvedBeforeCapPaise());
        assertTrue(r.cappedByBalance());
        assertEquals(2_000_000, r.finalApprovedPaise());
        assertEquals(1_233_400, r.patientPaysPaise());
    }

    @Test
    void pharmacyAndConsumablesAreNeverReducedInProportion() {
        CalculationResult r = calculator.calculate(List.of(
                BillLine.roomRent("Room", BillCategory.ROOM, 600_000, 1),
                BillLine.of("Medicines", BillCategory.PHARMACY, 100_000),
                BillLine.of("Items", BillCategory.CONSUMABLES, 100_000)),
                new MemberTerms(50_000_000, 300_000L, 0, 50_000_000));

        assertEquals(100_000, r.lines().get(1).admissiblePaise());
        assertEquals(100_000, r.lines().get(2).admissiblePaise());
        assertEquals(DeductionReason.NONE, r.lines().get(1).reason());
    }

    @Test
    void finalAmountNeverGoesAboveTheBalance() {
        CalculationResult r = calculator.calculate(List.of(
                BillLine.of("Surgeon", BillCategory.PROFESSIONAL_FEES, 1_000_000)),
                new MemberTerms(30_000_000, null, 0, 400_000));

        assertEquals(400_000, r.finalApprovedPaise());
        assertTrue(r.cappedByBalance());
    }

    @Test
    void roomLineMustEqualRateTimesDays() {
        assertThrows(IllegalArgumentException.class,
                () -> new BillLine("Room", BillCategory.ROOM, 100, 50, 3, false));
    }
}