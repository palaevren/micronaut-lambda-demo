package com.pala.micronaut_lambda_demo.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Person entity representing all kinds of persons in the system.
 * This includes clients, caregivers, and other person types that may be added in the future.
 */
@Introspected
@Serdeable
public class Person {
    
    private String id;
    
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 50, message = "First name must be between 1 and 50 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters")
    private String lastName;
    
    @Size(max = 50, message = "Middle name must not exceed 50 characters")
    private String middleName;
    
    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;
    
    private Instant dateOfBirth;
    
    @Valid
    private List<ContactInfo> emails = new ArrayList<>();
    
    @Valid
    private List<ContactInfo> phoneNumbers = new ArrayList<>();
    
    private Instant createdAt;
    private Instant updatedAt;

    // Default constructor
    public Person() {
    }

    // Constructor with required fields
    public Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Instant getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Instant dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public List<ContactInfo> getEmails() {
        return emails;
    }

    public void setEmails(List<ContactInfo> emails) {
        this.emails = emails != null ? emails : new ArrayList<>();
    }

    public List<ContactInfo> getPhoneNumbers() {
        return phoneNumbers;
    }

    public void setPhoneNumbers(List<ContactInfo> phoneNumbers) {
        this.phoneNumbers = phoneNumbers != null ? phoneNumbers : new ArrayList<>();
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
    public String getFullName() {
        StringBuilder fullName = new StringBuilder(firstName);
        if (middleName != null && !middleName.trim().isEmpty()) {
            fullName.append(" ").append(middleName);
        }
        fullName.append(" ").append(lastName);
        return fullName.toString();
    }

    public void addEmail(ContactInfo email) {
        if (emails == null) {
            emails = new ArrayList<>();
        }
        emails.add(email);
    }

    public void addPhoneNumber(ContactInfo phoneNumber) {
        if (phoneNumbers == null) {
            phoneNumbers = new ArrayList<>();
        }
        phoneNumbers.add(phoneNumber);
    }

    public ContactInfo getPrimaryEmail() {
        return emails.stream()
                .filter(ContactInfo::isPrimary)
                .findFirst()
                .orElse(emails.isEmpty() ? null : emails.get(0));
    }

    public ContactInfo getPrimaryPhoneNumber() {
        return phoneNumbers.stream()
                .filter(ContactInfo::isPrimary)
                .findFirst()
                .orElse(phoneNumbers.isEmpty() ? null : phoneNumbers.get(0));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Person{" +
                "id='" + id + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", middleName='" + middleName + '\'' +
                ", emailCount=" + (emails != null ? emails.size() : 0) +
                ", phoneCount=" + (phoneNumbers != null ? phoneNumbers.size() : 0) +
                '}';
    }
}
