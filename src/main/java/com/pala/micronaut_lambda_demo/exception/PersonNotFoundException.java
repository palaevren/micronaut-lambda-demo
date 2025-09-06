package com.pala.micronaut_lambda_demo.exception;

/**
 * Exception thrown when a person is not found.
 */
public class PersonNotFoundException extends RuntimeException {

    public PersonNotFoundException(String message) {
        super(message);
    }

    public PersonNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static PersonNotFoundException withId(String id) {
        return new PersonNotFoundException("Person not found with id: " + id);
    }

    public static PersonNotFoundException withEmail(String email) {
        return new PersonNotFoundException("Person not found with email: " + email);
    }
}
