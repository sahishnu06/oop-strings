package com.careerapp.exception;

/**
 * Base class for all checked exceptions raised by the application's business layer.
 * Subclasses describe a specific category of failure so the GUI can react appropriately.
 */
public abstract class CareerAppException extends Exception {
    protected CareerAppException(String message) {
        super(message);
    }

    protected CareerAppException(String message, Throwable cause) {
        super(message, cause);
    }
}
