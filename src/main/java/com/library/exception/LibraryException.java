package com.library.exception;

/**
 * Base exception class for all Library Management System errors.
 */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
