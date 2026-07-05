package com.library.exception;

/**
 * Exception thrown when attempting to issue a book that is not AVAILABLE.
 */
public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String message) {
        super(message);
    }
}
