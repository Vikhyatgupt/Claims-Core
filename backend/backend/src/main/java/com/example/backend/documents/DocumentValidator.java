package com.example.backend.documents;

public class DocumentValidator {

    public static final long MAX_SIZE_BYTES = 15L * 1024 * 1024;

    public enum FileKind { PDF, JPEG, PNG }

    public static FileKind validate(byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidDocumentException("The file is empty");
        }
        if (content.length > MAX_SIZE_BYTES) {
            throw new InvalidDocumentException("The file is larger than 15 MB");
        }
        FileKind kind = detect(content);
        if (kind == null) {
            throw new InvalidDocumentException("Only PDF, JPEG and PNG files are allowed");
        }
        return kind;
    }

    private static FileKind detect(byte[] c) {
        if (startsWith(c, 0x25, 0x50, 0x44, 0x46)) {
            return FileKind.PDF;
        }
        if (startsWith(c, 0xFF, 0xD8, 0xFF)) {
            return FileKind.JPEG;
        }
        if (startsWith(c, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) {
            return FileKind.PNG;
        }
        return null;
    }

    private static boolean startsWith(byte[] c, int... signature) {
        if (c.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((c[i] & 0xFF) != signature[i]) {
                return false;
            }
        }
        return true;
    }
}