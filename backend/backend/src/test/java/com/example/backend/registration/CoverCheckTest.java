package com.example.backend.registration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CoverCheckTest {

    @Test
    void coveredWhenAdmissionIsInsideCoverPeriod() {
        assertTrue(CoverCheck.isCovered(
                LocalDate.of(2026, 4, 1), LocalDate.of(2027, 3, 31), LocalDate.of(2026, 12, 10)));
    }

    @Test
    void notCoveredWhenCoverEndedBeforeAdmission() {
        assertFalse(CoverCheck.isCovered(
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 9, 30), LocalDate.of(2026, 12, 10)));
    }
}