package com.library.exception;

/**
 * Exception thrown when a member cannot be found in the system.
 */
public class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String message) {
        super(message);
    }
}
