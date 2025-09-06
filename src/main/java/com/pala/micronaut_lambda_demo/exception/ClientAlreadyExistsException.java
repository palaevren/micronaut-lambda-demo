package com.pala.micronaut_lambda_demo.exception;

/**
 * Exception thrown when attempting to create a client that already exists
 */
public class ClientAlreadyExistsException extends RuntimeException {
    
    public ClientAlreadyExistsException(String message) {
        super(message);
    }
    
    public ClientAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static ClientAlreadyExistsException withEmail(String email) {
        return new ClientAlreadyExistsException("Client already exists with email: " + email);
    }
    
    public static ClientAlreadyExistsException withId(String id) {
        return new ClientAlreadyExistsException("Client already exists with id: " + id);
    }

    public static ClientAlreadyExistsException withPersonId(String personId) {
        return new ClientAlreadyExistsException("Client already exists for person: " + personId);
    }
}
