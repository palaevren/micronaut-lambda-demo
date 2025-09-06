package com.pala.micronaut_lambda_demo.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * Client entity representing a client in the system.
 * A client must have a self person (non-nullable) and may have a caregiver person.
 * For adults who can legally represent themselves, caregiverRelationship should be null.
 * For children/adults who can't legally self-represent, caregiverRelationship should not be null.
 */
@Introspected
@Serdeable
public class Client {

    private String id;

    @NotBlank(message = "Self person ID is required")
    private String selfPersonId;

    @Valid
    private CaregiverRelationship caregiverRelationship;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    private ClientStatus status = ClientStatus.ACTIVE;

    private Instant createdAt;
    private Instant updatedAt;

    // Default constructor
    public Client() {
    }

    // Constructor for creating new clients with self person
    public Client(String selfPersonId) {
        this.id = UUID.randomUUID().toString();
        this.selfPersonId = selfPersonId;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    // Constructor for creating new clients with self person and caregiver
    public Client(String selfPersonId, CaregiverRelationship caregiverRelationship) {
        this.id = UUID.randomUUID().toString();
        this.selfPersonId = selfPersonId;
        this.caregiverRelationship = caregiverRelationship;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    // Full constructor
    public Client(String id, String selfPersonId, CaregiverRelationship caregiverRelationship,
                  String notes, ClientStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.selfPersonId = selfPersonId;
        this.caregiverRelationship = caregiverRelationship;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSelfPersonId() {
        return selfPersonId;
    }

    public void setSelfPersonId(String selfPersonId) {
        this.selfPersonId = selfPersonId;
    }

    public CaregiverRelationship getCaregiverRelationship() {
        return caregiverRelationship;
    }

    public void setCaregiverRelationship(CaregiverRelationship caregiverRelationship) {
        this.caregiverRelationship = caregiverRelationship;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public ClientStatus getStatus() {
        return status;
    }

    public void setStatus(ClientStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper methods
    public void updateTimestamp() {
        this.updatedAt = Instant.now();
    }

    public boolean hasCaregiver() {
        return caregiverRelationship != null && caregiverRelationship.isActive();
    }

    public boolean isActive() {
        return status == ClientStatus.ACTIVE;
    }

    @Override
    public String toString() {
        return "Client{" +
                "id='" + id + '\'' +
                ", selfPersonId='" + selfPersonId + '\'' +
                ", hasCaregiver=" + hasCaregiver() +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
