package com.pala.micronaut_lambda_demo.model.event;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;
import java.util.Map;

/**
 * Event model for Client-related events in the system.
 * Used for async communication between microservices.
 */
@Introspected
@Serdeable
public class ClientEvent {
    
    private String eventId;
    private String eventType;
    private String clientId;
    private String personId;
    private String source;
    private Instant timestamp;
    private Map<String, Object> data;
    private String correlationId;

    // Default constructor
    public ClientEvent() {
        this.timestamp = Instant.now();
    }

    // Constructor with required fields
    public ClientEvent(String eventType, String clientId, String personId, String source) {
        this();
        this.eventType = eventType;
        this.clientId = clientId;
        this.personId = personId;
        this.source = source;
    }

    // Static factory methods for common events
    public static ClientEvent clientCreated(String clientId, String personId, Map<String, Object> clientData) {
        ClientEvent event = new ClientEvent("CLIENT_CREATED", clientId, personId, "ClientService");
        event.setData(clientData);
        return event;
    }

    public static ClientEvent clientUpdated(String clientId, String personId, Map<String, Object> clientData) {
        ClientEvent event = new ClientEvent("CLIENT_UPDATED", clientId, personId, "ClientService");
        event.setData(clientData);
        return event;
    }

    public static ClientEvent clientDeleted(String clientId, String personId) {
        ClientEvent event = new ClientEvent("CLIENT_DELETED", clientId, personId, "ClientService");
        return event;
    }

    public static ClientEvent caregiverUpdated(String clientId, String personId, Map<String, Object> caregiverData) {
        ClientEvent event = new ClientEvent("CAREGIVER_UPDATED", clientId, personId, "ClientService");
        event.setData(caregiverData);
        return event;
    }

    public static ClientEvent caregiverRemoved(String clientId, String personId) {
        ClientEvent event = new ClientEvent("CAREGIVER_REMOVED", clientId, personId, "ClientService");
        return event;
    }

    // Getters and setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    @Override
    public String toString() {
        return "ClientEvent{" +
                "eventId='" + eventId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", clientId='" + clientId + '\'' +
                ", personId='" + personId + '\'' +
                ", source='" + source + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
