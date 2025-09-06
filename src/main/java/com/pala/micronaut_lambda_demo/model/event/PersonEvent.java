package com.pala.micronaut_lambda_demo.model.event;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;
import java.util.Map;

/**
 * Event model for Person-related events in the system.
 * Used for async communication between microservices.
 */
@Introspected
@Serdeable
public class PersonEvent {
    
    private String eventId;
    private String eventType;
    private String personId;
    private String source;
    private Instant timestamp;
    private Map<String, Object> data;
    private String correlationId;

    // Default constructor
    public PersonEvent() {
        this.timestamp = Instant.now();
    }

    // Constructor with required fields
    public PersonEvent(String eventType, String personId, String source) {
        this();
        this.eventType = eventType;
        this.personId = personId;
        this.source = source;
    }

    // Static factory methods for common events
    public static PersonEvent personCreated(String personId, Map<String, Object> personData) {
        PersonEvent event = new PersonEvent("PERSON_CREATED", personId, "PersonService");
        event.setData(personData);
        return event;
    }

    public static PersonEvent personUpdated(String personId, Map<String, Object> personData) {
        PersonEvent event = new PersonEvent("PERSON_UPDATED", personId, "PersonService");
        event.setData(personData);
        return event;
    }

    public static PersonEvent personDeleted(String personId) {
        PersonEvent event = new PersonEvent("PERSON_DELETED", personId, "PersonService");
        return event;
    }

    public static PersonEvent contactAdded(String personId, Map<String, Object> contactData) {
        PersonEvent event = new PersonEvent("CONTACT_ADDED", personId, "PersonService");
        event.setData(contactData);
        return event;
    }

    public static PersonEvent contactDeleted(String personId, Map<String, Object> contactData) {
        PersonEvent event = new PersonEvent("CONTACT_DELETED", personId, "PersonService");
        event.setData(contactData);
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
        return "PersonEvent{" +
                "eventId='" + eventId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", personId='" + personId + '\'' +
                ", source='" + source + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
