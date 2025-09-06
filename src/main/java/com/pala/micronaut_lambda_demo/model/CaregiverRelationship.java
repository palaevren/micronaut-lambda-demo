package com.pala.micronaut_lambda_demo.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents the relationship between a client and their caregiver.
 * This entity captures the type of relationship and any additional metadata.
 */
@Introspected
@Serdeable
public class CaregiverRelationship {
    
    @NotBlank(message = "Caregiver person ID is required")
    private String caregiverPersonId;
    
    @NotNull(message = "Relationship type is required")
    private RelationshipType relationshipType;
    
    private String notes;
    private boolean isLegalGuardian = false;
    private Instant effectiveFrom;
    private Instant effectiveTo;
    private Instant createdAt;
    private Instant updatedAt;

    // Default constructor
    public CaregiverRelationship() {
    }

    // Constructor with required fields
    public CaregiverRelationship(String caregiverPersonId, RelationshipType relationshipType) {
        this.caregiverPersonId = caregiverPersonId;
        this.relationshipType = relationshipType;
    }

    // Getters and setters
    public String getCaregiverPersonId() {
        return caregiverPersonId;
    }

    public void setCaregiverPersonId(String caregiverPersonId) {
        this.caregiverPersonId = caregiverPersonId;
    }

    public RelationshipType getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(RelationshipType relationshipType) {
        this.relationshipType = relationshipType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isLegalGuardian() {
        return isLegalGuardian;
    }

    public void setLegalGuardian(boolean legalGuardian) {
        isLegalGuardian = legalGuardian;
    }

    public Instant getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(Instant effectiveFrom) {
        this.effectiveFrom = effectiveFrom;
    }

    public Instant getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(Instant effectiveTo) {
        this.effectiveTo = effectiveTo;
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
    public boolean isActive() {
        Instant now = Instant.now();
        return (effectiveFrom == null || !effectiveFrom.isAfter(now)) &&
               (effectiveTo == null || !effectiveTo.isBefore(now));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CaregiverRelationship that = (CaregiverRelationship) o;
        return Objects.equals(caregiverPersonId, that.caregiverPersonId) &&
               relationshipType == that.relationshipType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(caregiverPersonId, relationshipType);
    }

    @Override
    public String toString() {
        return "CaregiverRelationship{" +
                "caregiverPersonId='" + caregiverPersonId + '\'' +
                ", relationshipType=" + relationshipType +
                ", isLegalGuardian=" + isLegalGuardian +
                ", isActive=" + isActive() +
                '}';
    }
}
