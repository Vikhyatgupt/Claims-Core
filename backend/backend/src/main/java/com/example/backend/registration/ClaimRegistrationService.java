package com.example.backend.registration;

import java.time.LocalDate;

public class ClaimRegistrationService {

    public RegisteredClaim register(LocalDate coverStart, LocalDate coverEnd, LocalDate admissionDate) {
        if (!CoverCheck.isCovered(coverStart, coverEnd, admissionDate)) {
            throw new CoverNotInForceException("Cover was not in force on the admission date " + admissionDate);
        }
        return new RegisteredClaim(admissionDate);
    }

    public record RegisteredClaim(LocalDate admissionDate) {
    }
}