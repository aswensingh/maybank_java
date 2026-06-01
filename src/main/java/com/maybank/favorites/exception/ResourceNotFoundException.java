package com.maybank.favorites.exception;

// Custom exception to indicate that a requested resource (e.g. a favorite place) was not found in the database
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
