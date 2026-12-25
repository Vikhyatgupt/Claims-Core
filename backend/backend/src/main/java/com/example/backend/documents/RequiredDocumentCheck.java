package com.example.backend.documents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class RequiredDocumentCheck {

    public static List<String> missing(Set<String> required, Set<String> uploaded) {
        List<String> missing = new ArrayList<>();
        for (String document : required) {
            if (!uploaded.contains(document)) {
                missing.add(document);
            }
        }
        Collections.sort(missing);
        return missing;
    }

    public static void assertCanMoveForward(Set<String> required, Set<String> uploaded) {
        List<String> missing = missing(required, uploaded);
        if (!missing.isEmpty()) {
            throw new MissingDocumentsException(missing);
        }
    }
}