package com.revature.fitness.exception;

/** Thrown when a unique value (e.g. username or email) is already taken. Maps to 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
