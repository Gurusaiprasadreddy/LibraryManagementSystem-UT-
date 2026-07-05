package com.library.exception;

/**
 * Exception thrown when a book cannot be found in the system.
 */
public class BookNotFoundException extends LibraryException {
    public BookNotFoundException(String message) {
        super(message);
    }
}
