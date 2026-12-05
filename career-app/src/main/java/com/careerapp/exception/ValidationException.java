package com.careerapp.exception;

/** Thrown when user input or a domain object fails a validation rule. */
public class ValidationException extends CareerAppException {
    public ValidationException(String message) {
        super(message);
    }
}
