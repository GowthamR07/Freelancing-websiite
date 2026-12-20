package com.freelancer.platform.exception;

/** A rule that annotations cannot express was broken. Mapped to HTTP 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
