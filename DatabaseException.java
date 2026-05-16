package com.parwana.exception;

/**
 * Custom unchecked exception for database operations.
 * Replaces silently swallowed SQLExceptions so callers can
 * show meaningful error messages to the user.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
