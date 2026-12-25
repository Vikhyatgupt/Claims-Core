package com.example.backend.documents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class DocumentValidatorTest {

    @Test
    void acceptsAPdfUnderTheSizeLimit() {
        byte[] pdf = "%PDF-1.4 sample".getBytes(StandardCharsets.US_ASCII);

        assertEquals(DocumentValidator.FileKind.PDF, DocumentValidator.validate(pdf));
    }

    @Test
    void acceptsAPngUnderTheSizeLimit() {
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};

        assertEquals(DocumentValidator.FileKind.PNG, DocumentValidator.validate(png));
    }

    @Test
    void refusesATextFilePretendingToBeAPdf() {
        byte[] fake = "just some text, not a pdf".getBytes(StandardCharsets.US_ASCII);

        assertThrows(InvalidDocumentException.class, () -> DocumentValidator.validate(fake));
    }

    @Test
    void refusesAFileOver15Mb() {
        byte[] big = new byte[15 * 1024 * 1024 + 1];
        byte[] header = "%PDF".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(header, 0, big, 0, header.length);

        assertThrows(InvalidDocumentException.class, () -> DocumentValidator.validate(big));
    }
}