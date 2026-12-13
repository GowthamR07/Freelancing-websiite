package com.freelancer.platform.exception;

/** The email address already belongs to an account. Returned to clients as 409. */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException() {
        super("Email already registered");
    }
}
