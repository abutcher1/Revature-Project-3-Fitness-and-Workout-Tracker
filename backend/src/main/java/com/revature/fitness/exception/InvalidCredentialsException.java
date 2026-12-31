package com.revature.fitness.exception;

/** Thrown when a username/password check fails. Maps to 401. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
