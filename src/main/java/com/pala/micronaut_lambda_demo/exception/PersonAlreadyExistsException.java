package com.pala.micronaut_lambda_demo.exception;

/**
 * Exception thrown when attempting to create a person that already exists.
 */
public class PersonAlreadyExistsException extends RuntimeException {

    public PersonAlreadyExistsException(String message) {
        super(message);
    }

    public PersonAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public static PersonAlreadyExistsException withEmail(String email) {
        return new PersonAlreadyExistsException("Person already exists with email: " + email);
    }

    public static PersonAlreadyExistsException withId(String id) {
        return new PersonAlreadyExistsException("Person already exists with id: " + id);
    }
}
