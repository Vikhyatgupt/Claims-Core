package com.example.backend.documents;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RequiredDocumentCheckTest {

    private final Set<String> required = Set.of("DISCHARGE_SUMMARY", "FINAL_BILL");

    @Test
    void allowsMovingForwardWhenEveryRequiredDocumentIsUploaded() {
        Set<String> uploaded = Set.of("DISCHARGE_SUMMARY", "FINAL_BILL");

        assertDoesNotThrow(() -> RequiredDocumentCheck.assertCanMoveForward(required, uploaded));
    }

    @Test
    void refusesMovingForwardWhenADocumentIsMissing() {
        Set<String> uploaded = Set.of("DISCHARGE_SUMMARY");

        MissingDocumentsException error = assertThrows(MissingDocumentsException.class,
                () -> RequiredDocumentCheck.assertCanMoveForward(required, uploaded));

        assertEquals(List.of("FINAL_BILL"), error.getMissing());
    }
}