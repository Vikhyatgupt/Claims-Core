package com.example.backend.documents;

import java.util.List;

public class MissingDocumentsException extends RuntimeException {

    private final List<String> missing;

    public MissingDocumentsException(List<String> missing) {
        super("Required documents are missing: " + missing);
        this.missing = missing;
    }

    public List<String> getMissing() {
        return missing;
    }
}