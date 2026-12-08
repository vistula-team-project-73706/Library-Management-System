package com.library.exception;

/**
 * Thrown when a book or category with the given ID does not exist.
 * Shown to the user as a "404 Not Found" page.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
