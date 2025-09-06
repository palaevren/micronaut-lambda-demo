package com.pala.micronaut_lambda_demo.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * DynamoDB entity wrapper for single-table design.
 * This class represents the actual structure stored in DynamoDB,
 * supporting both Person and Client entities with proper partitioning.
 * 
 * Single-table design pattern:
 * - PK (Partition Key): Entity type + ID (e.g., "PERSON#123", "CLIENT#456")
 * - SK (Sort Key): Entity type for main record, or relationship type for related data
 * - GSI1PK: For secondary access patterns (e.g., email lookup)
 * - GSI1SK: For secondary sorting/filtering
 */
@Introspected
@Serdeable
public class DynamoEntity {
    
    // Primary key components
    private String pk;  // Partition key: PERSON#{id} or CLIENT#{id}
    private String sk;  // Sort key: METADATA for main record, or relationship type
    
    // Global Secondary Index 1 - for email/phone lookups
    private String gsi1pk;  // GSI1 partition key
    private String gsi1sk;  // GSI1 sort key
    
    // Global Secondary Index 2 - for caregiver relationships
    private String gsi2pk;  // GSI2 partition key (caregiver person ID)
    private String gsi2sk;  // GSI2 sort key (client ID)
    
    // Entity metadata
    private String entityType;  // PERSON or CLIENT
    private String entityId;    // The actual entity ID
    
    // Common attributes
    private Instant createdAt;
    private Instant updatedAt;
    
    // Dynamic attributes stored as JSON strings or maps
    private Map<String, Object> attributes = new HashMap<>();

    // Default constructor
    public DynamoEntity() {
    }

    // Constructor for Person entity
    public static DynamoEntity forPerson(Person person) {
        DynamoEntity entity = new DynamoEntity();
        entity.setPk("PERSON#" + person.getId());
        entity.setSk("METADATA");
        entity.setEntityType("PERSON");
        entity.setEntityId(person.getId());
        entity.setCreatedAt(person.getCreatedAt());
        entity.setUpdatedAt(person.getUpdatedAt());
        
        // Set GSI1 for primary email lookup
        if (person.getPrimaryEmail() != null) {
            entity.setGsi1pk("EMAIL#" + person.getPrimaryEmail().getValue());
            entity.setGsi1sk("PERSON#" + person.getId());
        }
        
        // Store person attributes
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("firstName", person.getFirstName());
        attrs.put("lastName", person.getLastName());
        attrs.put("middleName", person.getMiddleName());
        attrs.put("address", person.getAddress());
        attrs.put("dateOfBirth", person.getDateOfBirth());
        attrs.put("emails", person.getEmails());
        attrs.put("phoneNumbers", person.getPhoneNumbers());
        entity.setAttributes(attrs);
        
        return entity;
    }

    // Constructor for Client entity
    public static DynamoEntity forClient(Client client) {
        DynamoEntity entity = new DynamoEntity();
        entity.setPk("CLIENT#" + client.getId());
        entity.setSk("METADATA");
        entity.setEntityType("CLIENT");
        entity.setEntityId(client.getId());
        entity.setCreatedAt(client.getCreatedAt());
        entity.setUpdatedAt(client.getUpdatedAt());
        
        // Set GSI1 for self person lookup
        entity.setGsi1pk("PERSON#" + client.getSelfPersonId());
        entity.setGsi1sk("CLIENT#" + client.getId());
        
        // Set GSI2 for caregiver relationship lookup
        if (client.getCaregiverRelationship() != null) {
            entity.setGsi2pk("CAREGIVER#" + client.getCaregiverRelationship().getCaregiverPersonId());
            entity.setGsi2sk("CLIENT#" + client.getId());
        }
        
        // Store client attributes
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("selfPersonId", client.getSelfPersonId());
        attrs.put("caregiverRelationship", client.getCaregiverRelationship());
        attrs.put("notes", client.getNotes());
        attrs.put("status", client.getStatus());
        entity.setAttributes(attrs);
        
        return entity;
    }

    // Constructor for contact info (stored as separate items for efficient querying)
    public static DynamoEntity forContactInfo(String personId, ContactInfo contactInfo) {
        DynamoEntity entity = new DynamoEntity();
        entity.setPk("PERSON#" + personId);
        entity.setSk("CONTACT#" + contactInfo.getType() + "#" + contactInfo.getId());
        entity.setEntityType("CONTACT");
        entity.setEntityId(contactInfo.getId());
        entity.setCreatedAt(contactInfo.getCreatedAt());
        entity.setUpdatedAt(contactInfo.getUpdatedAt());
        
        // Set GSI1 for contact value lookup (email/phone)
        entity.setGsi1pk(contactInfo.getType() + "#" + contactInfo.getValue());
        entity.setGsi1sk("PERSON#" + personId);
        
        // Store contact attributes
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("value", contactInfo.getValue());
        attrs.put("type", contactInfo.getType());
        attrs.put("label", contactInfo.getLabel());
        attrs.put("primary", contactInfo.isPrimary());
        attrs.put("verified", contactInfo.isVerified());
        entity.setAttributes(attrs);
        
        return entity;
    }

    // Getters and setters
    public String getPk() {
        return pk;
    }

    public void setPk(String pk) {
        this.pk = pk;
    }

    public String getSk() {
        return sk;
    }

    public void setSk(String sk) {
        this.sk = sk;
    }

    public String getGsi1pk() {
        return gsi1pk;
    }

    public void setGsi1pk(String gsi1pk) {
        this.gsi1pk = gsi1pk;
    }

    public String getGsi1sk() {
        return gsi1sk;
    }

    public void setGsi1sk(String gsi1sk) {
        this.gsi1sk = gsi1sk;
    }

    public String getGsi2pk() {
        return gsi2pk;
    }

    public void setGsi2pk(String gsi2pk) {
        this.gsi2pk = gsi2pk;
    }

    public String getGsi2sk() {
        return gsi2sk;
    }

    public void setGsi2sk(String gsi2sk) {
        this.gsi2sk = gsi2sk;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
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

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes != null ? attributes : new HashMap<>();
    }

    @Override
    public String toString() {
        return "DynamoEntity{" +
                "pk='" + pk + '\'' +
                ", sk='" + sk + '\'' +
                ", entityType='" + entityType + '\'' +
                ", entityId='" + entityId + '\'' +
                '}';
    }
}
