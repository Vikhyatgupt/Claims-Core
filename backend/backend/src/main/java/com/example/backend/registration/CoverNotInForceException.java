package com.example.backend.registration;

public class CoverNotInForceException extends RuntimeException {
    public CoverNotInForceException(String message) {
        super(message);
    }
}