package com.example.backend.registration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ClaimRegistrationServiceTest {

    private final ClaimRegistrationService service = new ClaimRegistrationService();

    @Test
    void registersClaimWhenCoverIsInForce() {
        LocalDate admission = LocalDate.of(2026, 12, 10);

        ClaimRegistrationService.RegisteredClaim claim =
                service.register(LocalDate.of(2026, 4, 1), LocalDate.of(2027, 3, 31), admission);

        assertEquals(admission, claim.admissionDate());
    }

    @Test
    void refusesClaimWhenCoverIsNotInForce() {
        assertThrows(CoverNotInForceException.class, () ->
                service.register(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 9, 30), LocalDate.of(2026, 12, 10)));
    }
}