package com.library.exception;

/**
 * Thrown when an action breaks a library rule,
 * for example a duplicate ISBN or deleting a category that still has books.
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
