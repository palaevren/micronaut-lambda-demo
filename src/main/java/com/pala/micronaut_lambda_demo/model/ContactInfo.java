package com.pala.micronaut_lambda_demo.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Objects;

/**
 * Contact information entity for storing email addresses and phone numbers.
 * This entity supports multiple contact methods per person with primary designation.
 */
@Introspected
@Serdeable
public class ContactInfo {
    
    private String id;
    
    @NotBlank(message = "Contact value is required")
    @Size(max = 100, message = "Contact value must not exceed 100 characters")
    private String value;
    
    private ContactType type;
    
    @Size(max = 50, message = "Label must not exceed 50 characters")
    private String label; // e.g., "work", "home", "mobile"
    
    private boolean primary = false;
    private boolean verified = false;
    
    private Instant createdAt;
    private Instant updatedAt;

    // Default constructor
    public ContactInfo() {
    }

    // Constructor for email
    public static ContactInfo createEmail(String email, String label, boolean primary) {
        ContactInfo contactInfo = new ContactInfo();
        contactInfo.setValue(email);
        contactInfo.setType(ContactType.EMAIL);
        contactInfo.setLabel(label);
        contactInfo.setPrimary(primary);
        return contactInfo;
    }

    // Constructor for phone
    public static ContactInfo createPhone(String phone, String label, boolean primary) {
        ContactInfo contactInfo = new ContactInfo();
        contactInfo.setValue(phone);
        contactInfo.setType(ContactType.PHONE);
        contactInfo.setLabel(label);
        contactInfo.setPrimary(primary);
        return contactInfo;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public ContactType getType() {
        return type;
    }

    public void setType(ContactType type) {
        this.type = type;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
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

    // Validation methods
    public boolean isValidEmail() {
        if (type != ContactType.EMAIL) {
            return false;
        }
        return value != null && value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public boolean isValidPhone() {
        if (type != ContactType.PHONE) {
            return false;
        }
        // Basic phone validation - can be enhanced based on requirements
        return value != null && value.matches("^[+]?[0-9\\s\\-\\(\\)]{7,20}$");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContactInfo that = (ContactInfo) o;
        return Objects.equals(id, that.id) ||
               (Objects.equals(value, that.value) && type == that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, type);
    }

    @Override
    public String toString() {
        return "ContactInfo{" +
                "id='" + id + '\'' +
                ", value='" + value + '\'' +
                ", type=" + type +
                ", label='" + label + '\'' +
                ", primary=" + primary +
                ", verified=" + verified +
                '}';
    }
}
