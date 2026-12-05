package com.careerapp.exception;

/**
 * Unchecked wrapper for database failures ({@link java.sql.SQLException}).
 * Kept unchecked so that data-access code stays readable; the GUI catches it at the boundary.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
