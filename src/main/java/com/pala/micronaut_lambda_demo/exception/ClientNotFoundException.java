package com.pala.micronaut_lambda_demo.exception;

/**
 * Exception thrown when a client is not found
 */
public class ClientNotFoundException extends RuntimeException {
    
    public ClientNotFoundException(String message) {
        super(message);
    }
    
    public ClientNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static ClientNotFoundException withId(String id) {
        return new ClientNotFoundException("Client not found with id: " + id);
    }
    
    public static ClientNotFoundException withEmail(String email) {
        return new ClientNotFoundException("Client not found with email: " + email);
    }
}
