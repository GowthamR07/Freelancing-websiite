package com.freelancer.platform.exception;

/** The requested user, freelancer or project does not exist. Returned to clients as 404. */
public class ResourceNotFoundException extends RuntimeException {

    /** @param message sent to the client, so it must never contain user input */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
