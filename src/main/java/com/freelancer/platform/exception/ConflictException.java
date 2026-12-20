package com.freelancer.platform.exception;

/** The request is valid but clashes with current data. Mapped to HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
