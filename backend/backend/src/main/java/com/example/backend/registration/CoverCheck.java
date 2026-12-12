package com.example.backend.registration;

import java.time.LocalDate;

public class CoverCheck {

    public static boolean isCovered(LocalDate coverStart, LocalDate coverEnd, LocalDate admissionDate) {
        return !admissionDate.isBefore(coverStart) && !admissionDate.isAfter(coverEnd);
    }
}