package com.careerapp.exception;

/** Thrown when a log-in attempt fails (unknown email or wrong password). */
public class AuthenticationException extends CareerAppException {
    public AuthenticationException(String message) {
        super(message);
    }
}
