package com.careerapp.exception;

/** Thrown when a signed-in user attempts an action their role does not permit. */
public class AuthorizationException extends CareerAppException {
    public AuthorizationException(String message) {
        super(message);
    }
}
